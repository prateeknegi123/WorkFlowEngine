package com.prateek.workflowengine.library

import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** Executes registered flows and exposes state for a Compose host or a custom UI. */
class WorkflowEngine(
    private val registry: FlowRegistry,
    dispatcher: CoroutineDispatcher = Dispatchers.Default
) : AutoCloseable {
    private val lock = Any()
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val mutableState = MutableStateFlow<WorkflowEngineState>(WorkflowEngineState.Idle)
    private var executionJob: Job? = null
    private var pendingUiResult: CompletableDeferred<TaskResult>? = null
    private var nextRequestId = 0L

    val state: StateFlow<WorkflowEngineState> = mutableState.asStateFlow()

    fun start(flowId: String, initialValues: Map<String, Any?> = emptyMap()) {
        synchronized(lock) {
            executionJob?.cancel()
            pendingUiResult?.cancel()
            pendingUiResult = null

            val context = WorkflowContext(initialValues)
            val validationError = registry.validate(flowId)
            if (validationError != null) {
                mutableState.value = WorkflowEngineState.Finished(
                    flowId,
                    FlowResult.Failure(validationError),
                    context
                )
                executionJob = null
                return
            }

            mutableState.value = WorkflowEngineState.Running(flowId, context)
            executionJob = scope.launch {
                val result = executeFlow(flowId, context, emptySet())
                mutableState.value = WorkflowEngineState.Finished(flowId, result, context)
            }
        }
    }

    /** Completes the UI task currently displayed by [WorkflowHost]. */
    fun completeUiTask(requestId: Long, result: TaskResult): Boolean = synchronized(lock) {
        val awaiting = mutableState.value as? WorkflowEngineState.AwaitingUserInput
        if (awaiting?.requestId != requestId) return@synchronized false
        pendingUiResult?.complete(result) ?: false
    }

    override fun close() {
        synchronized(lock) {
            pendingUiResult?.cancel()
            pendingUiResult = null
            executionJob?.cancel()
            executionJob = null
            scope.cancel()
        }
    }

    private suspend fun executeFlow(
        flowId: String,
        context: WorkflowContext,
        ancestors: Set<String>
    ): FlowResult {
        Log.i("WorkflowEngine", "Flow started: $flowId")
        if (flowId in ancestors) return FlowResult.Failure("Subflow cycle detected at '$flowId'.")
        val flow = registry.flow(flowId)
            ?: return FlowResult.Failure("Flow '$flowId' is not registered.")
        val nextAncestors = ancestors + flowId
        val nodeIndices = flow.nodes.mapIndexed { index, node -> node.nodeId to index }.toMap()
        var index = 0

        while (index < flow.nodes.size) {
            val node = flow.nodes[index]
            synchronized(lock) {
                mutableState.value = WorkflowEngineState.Running(flowId, context)
            }

            val outcome: Any = when (node) {
                is WorkflowNode.Task -> {
                    Log.i("WorkflowEngine", "Task started: ${node.taskId} in flow '$flowId'")
                    val taskResult = if (registry.isSkipped(node.taskId)) {
                        TaskResult.Skipped()
                    } else {
                        val task = registry.task(node.taskId)
                        if (task == null) {
                            TaskResult.Failure("Task '${node.taskId}' is not registered.")
                        } else {
                            try {
                                if (task is UiWorkflowTask) awaitUiTask(flowId, task, context)
                                else task.execute(context)
                            } catch (cancelled: CancellationException) {
                                throw cancelled
                            } catch (error: Exception) {
                                TaskResult.Failure(
                                    error.message ?: "Task '${node.taskId}' failed unexpectedly."
                                )
                            }
                        }
                    }
                    Log.i("WorkflowEngine", "Task ended: ${node.taskId} with result: $taskResult")
                    when (taskResult) {
                        is TaskResult.Success -> context.putAll(taskResult.values)
                        is TaskResult.Skipped -> context.putAll(taskResult.values)
                        is TaskResult.Failure -> Unit
                    }
                    taskResult
                }

                is WorkflowNode.SubFlow -> executeFlow(node.flowId, context, nextAncestors)
            }

            val route = when (node) {
                is WorkflowNode.Task -> when (val taskResult = outcome as TaskResult) {
                    is TaskResult.Success -> node.onSuccess
                    is TaskResult.Skipped -> node.onSkipped
                    is TaskResult.Failure -> node.onFailure
                }

                is WorkflowNode.SubFlow -> when (outcome as FlowResult) {
                    FlowResult.Success -> node.onSuccess
                    FlowResult.Skipped -> node.onSkipped
                    is FlowResult.Failure -> node.onFailure
                }
            }

            when (route) {
                WorkflowRoute.Continue -> index += 1
                is WorkflowRoute.GoTo -> {
                    index = nodeIndices[route.nodeId]
                        ?: return FlowResult.Failure("Unknown node '${route.nodeId}' in flow '$flowId'.")
                }

                is WorkflowRoute.Finish -> return route.result
                WorkflowRoute.Propagate -> return when (val value = outcome) {
                    is TaskResult.Success -> FlowResult.Success
                    is TaskResult.Skipped -> FlowResult.Skipped
                    is TaskResult.Failure -> FlowResult.Failure(value.reason)
                    is FlowResult -> value
                    else -> FlowResult.Failure("Unsupported workflow outcome.")
                }
            }
        }

        return FlowResult.Success
    }

    private suspend fun awaitUiTask(
        flowId: String,
        task: UiWorkflowTask,
        context: WorkflowContext
    ): TaskResult {
        val deferred = CompletableDeferred<TaskResult>()
        synchronized(lock) {
            pendingUiResult = deferred
            nextRequestId += 1
            mutableState.value = WorkflowEngineState.AwaitingUserInput(
                flowId,
                task.taskId,
                nextRequestId,
                task,
                context
            )
        }
        return try {
            deferred.await()
        } finally {
            synchronized(lock) {
                if (pendingUiResult === deferred) pendingUiResult = null
            }
        }
    }
}
