package com.prateek.workflowengine.library

data class ContextKey<T : Any>(val name: String)

/** The single shared data store passed to every task and subflow in a run. */
class WorkflowContext internal constructor(initialValues: Map<String, Any?> = emptyMap()) {
    private val values = initialValues.toMutableMap()

    @Synchronized
    fun put(name: String, value: Any?) {
        values[name] = value
    }

    @Synchronized
    fun putAll(newValues: Map<String, Any?>) {
        values.putAll(newValues)
    }

    @Synchronized
    fun get(name: String): Any? = values[name]

    @Suppress("UNCHECKED_CAST")
    @Synchronized
    fun <T : Any> get(key: ContextKey<T>): T? = values[key.name] as? T

    @Synchronized
    fun snapshot(): Map<String, Any?> = values.toMap()
}