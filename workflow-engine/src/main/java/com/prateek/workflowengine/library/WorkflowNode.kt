package com.prateek.workflowengine.library
sealed interface WorkflowNode {
    val nodeId: String

    data class Task(
        override val nodeId: String,
        val taskId: String,
        val onSuccess: WorkflowRoute = WorkflowRoute.Continue,
        val onSkipped: WorkflowRoute = WorkflowRoute.Continue,
        val onFailure: WorkflowRoute = WorkflowRoute.Propagate
    ) : WorkflowNode

    data class SubFlow(
        override val nodeId: String,
        val flowId: String,
        val onSuccess: WorkflowRoute = WorkflowRoute.Continue,
        val onSkipped: WorkflowRoute = WorkflowRoute.Continue,
        val onFailure: WorkflowRoute = WorkflowRoute.Propagate
    ) : WorkflowNode
}
