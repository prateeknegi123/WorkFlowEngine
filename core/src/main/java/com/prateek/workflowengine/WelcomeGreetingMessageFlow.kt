package com.prateek.workflowengine

import com.prateek.workflowengine.library.WorkflowRegistryBuilder

internal fun WorkflowRegistryBuilder.registerWelcomeGreetingMessageFlow() {
    flow("welcome-greeting-message") {
        task(nodeId = "make-greeting", task = DefaultGreetingTask())
    }
}
