package com.prateek.workflowengine

import com.prateek.workflowengine.library.FlowRegistry
import com.prateek.workflowengine.library.workflowRegistry

/** Provides a new registry so each brand can safely apply its own overrides. */
object CoreWorkFlowFactory {
    fun createRegistry(): FlowRegistry = workflowRegistry {
        registerWelcomeFlow()
        registerWelcomeGreetingFlow()
        registerWelcomeGreetingMessageFlow()
    }
}





