package com.prateek.workflowengine.brand.b

import android.util.Log
import com.prateek.workflowengine.ATask
import com.prateek.workflowengine.library.TaskResult
import com.prateek.workflowengine.library.WorkflowContext
import com.prateek.workflowengine.library.WorkflowTask

class BBrandTask : WorkflowTask {

    override val taskId: String
        get() = TASK_ID

    override suspend fun execute(context: WorkflowContext): TaskResult {
        Log.i(ATask.TASK_ID, "Task BrandB executed")
        return TaskResult.Success()
    }

    companion object {
        const val TASK_ID = "BBrandTask"
    }
}