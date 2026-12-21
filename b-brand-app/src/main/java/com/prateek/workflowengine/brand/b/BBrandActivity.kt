package com.prateek.workflowengine.brand.b

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.remember
import com.prateek.workflowengine.CoreWorkFlowFactory
import com.prateek.workflowengine.WorkflowDemo
import com.prateek.workflowengine.library.FlowRegistry

class BBrandActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val registry = remember { createBBrandRegistry() }
            WorkflowDemo(registry = registry, brandName = "B Brand")
        }
    }
}
