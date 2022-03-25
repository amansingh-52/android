package com.grofers.customerapp.service.executor

import java.util.concurrent.Executor
import java.util.concurrent.ExecutorService

interface ThreadExecutor : Executor {
    fun getSingleThreadExecutor(name: String): ExecutorService
    fun executeOnSingleThreadExecutor(threadName: String, runnable: Runnable)
    fun shutDownSingleThreadExecutor(threadName: String)
}
