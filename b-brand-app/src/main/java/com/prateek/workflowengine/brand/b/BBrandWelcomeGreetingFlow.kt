package com.prateek.workflowengine.brand.b

import com.prateek.workflowengine.library.FlowRegistry
import com.prateek.workflowengine.library.WorkflowRoute
import com.prateek.workflowengine.library.workflow

internal fun FlowRegistry.overrideBBrandWelcomeGreetingFlow(): FlowRegistry =
    overrideFlow(
        workflow("welcome-greeting") {
            task(
                nodeId = BBrandGreetingTask.TASK_ID,
                taskId = BBrandGreetingTask.TASK_ID,
                onSuccess = WorkflowRoute.GoTo(BBrandTask.TASK_ID)
            )
            task(
                nodeId = BBrandTask.TASK_ID,
                taskId = BBrandTask.TASK_ID,
            )
        }
    )
