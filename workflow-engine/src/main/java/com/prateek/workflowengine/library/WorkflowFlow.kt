package com.prateek.workflowengine.library

data class WorkflowFlow(val flowId: String, val nodes: List<WorkflowNode>) {
    init {
        require(flowId.isNotBlank()) { "Flow id cannot be blank." }
        require(nodes.map { it.nodeId }.toSet().size == nodes.size) {
            "Node ids must be unique within flow '$flowId'."
        }
        require(nodes.all { it.nodeId.isNotBlank() }) { "Node ids cannot be blank." }
    }
}