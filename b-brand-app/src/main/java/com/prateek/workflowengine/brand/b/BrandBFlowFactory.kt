package com.prateek.workflowengine.brand.b

import com.prateek.workflowengine.CoreWorkFlowFactory
import com.prateek.workflowengine.library.FlowRegistry

fun createBBrandRegistry(): FlowRegistry =
    CoreWorkFlowFactory.createRegistry()
        .overrideBBrandWelcomeGreetingFlow()
        .overrideTask(BBrandGreetingTask())
        .registerTask(BBrandTask())