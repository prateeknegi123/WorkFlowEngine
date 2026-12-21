package com.prateek.workflowengine

import android.util.Log
import com.prateek.workflowengine.library.TaskResult
import com.prateek.workflowengine.library.WorkflowContext
import com.prateek.workflowengine.library.WorkflowTask

class BTask : WorkflowTask {

    override val taskId: String
        get() = TASK_ID

    override suspend fun execute(context: WorkflowContext): TaskResult {
        Log.i(ATask.TASK_ID, "Task B executed")
        return TaskResult.Success()
    }

    companion object {
        const val TASK_ID = "BTask"
    }
}