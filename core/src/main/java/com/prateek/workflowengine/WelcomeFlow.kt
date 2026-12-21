package com.prateek.workflowengine

import com.prateek.workflowengine.library.WorkflowRegistryBuilder
import com.prateek.workflowengine.library.WorkflowRoute

internal fun WorkflowRegistryBuilder.registerWelcomeFlow() {
    flow("welcome") {
        task(
            nodeId = "enter-name",
            task = NameEntryTask(),
            onSuccess = WorkflowRoute.GoTo("taskA")
        )
        task(
            nodeId = "taskA",
            task = ATask(),
            onSuccess = WorkflowRoute.GoTo("taskB")
        )
        task(
            nodeId = "taskB",
            task = BTask(),
            onSuccess = WorkflowRoute.GoTo("taskC")
        )
        task(
            nodeId = "taskC",
            task = CTask(),
            onSuccess = WorkflowRoute.GoTo("greeting")
        )
        subFlow(nodeId = "greeting", flowId = "welcome-greeting")
    }
}
