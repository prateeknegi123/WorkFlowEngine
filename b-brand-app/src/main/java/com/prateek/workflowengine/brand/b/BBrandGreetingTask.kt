package com.prateek.workflowengine.brand.b

import com.prateek.workflowengine.DefaultGreetingTask
import com.prateek.workflowengine.library.TaskResult
import com.prateek.workflowengine.library.WorkflowContext
import com.prateek.workflowengine.library.WorkflowTask

class BBrandGreetingTask : WorkflowTask {

    override val taskId = TASK_ID

    override suspend fun execute(context: WorkflowContext): TaskResult =
        TaskResult.Success(
            mapOf("greeting" to "B Brand says hello, ${context.get("name") ?: "friend"}!")
        )

    companion object {
        const val TASK_ID = DefaultGreetingTask.TASK_ID
    }
}