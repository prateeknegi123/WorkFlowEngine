package com.prateek.workflowengine.library

sealed interface WorkflowRoute {
    data object Continue : WorkflowRoute
    data class GoTo(val nodeId: String) : WorkflowRoute
    data class Finish(val result: FlowResult) : WorkflowRoute

    /** Return the task or subflow outcome as the enclosing flow's result. */
    data object Propagate : WorkflowRoute
}
