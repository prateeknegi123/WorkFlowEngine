package com.prateek.workflowengine.library

sealed interface WorkflowEngineState {
    data object Idle : WorkflowEngineState
    data class Running(val flowId: String, val context: WorkflowContext) : WorkflowEngineState
    data class AwaitingUserInput(
        val flowId: String,
        val taskId: String,
        val requestId: Long,
        val task: UiWorkflowTask,
        val context: WorkflowContext
    ) : WorkflowEngineState
    data class Finished(
        val flowId: String,
        val result: FlowResult,
        val context: WorkflowContext
    ) : WorkflowEngineState
}