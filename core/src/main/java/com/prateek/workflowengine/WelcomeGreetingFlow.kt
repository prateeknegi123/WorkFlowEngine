package com.prateek.workflowengine

import com.prateek.workflowengine.library.WorkflowRegistryBuilder

internal fun WorkflowRegistryBuilder.registerWelcomeGreetingFlow() {
    flow("welcome-greeting") {
        subFlow(nodeId = "greeting-message", flowId = "welcome-greeting-message")
    }
}
