package com.grofers.customerapp.service.executor;

import com.google.android.gms.common.util.concurrent.NamedThreadFactory
import java.util.concurrent.BlockingQueue
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.ThreadFactory
import java.util.concurrent.ThreadPoolExecutor
import java.util.concurrent.LinkedBlockingQueue
import java.util.concurrent.TimeUnit

class BackgroundThreadExecutor : ThreadExecutor {

    private val INITIAL_POOL_SIZE = Runtime.getRuntime().availableProcessors()
    private val MAX_POOL_SIZE = Runtime.getRuntime().availableProcessors() * 2
    private val KEEP_ALIVE_TIME = 10L

    private val threadPoolExecutor: ThreadPoolExecutor
    private val singleThreadExecutors = mutableMapOf<String, ExecutorService>()

    init {
        val workQueue: BlockingQueue<Runnable> = LinkedBlockingQueue()
        val threadFactory = JobThreadFactory()
        this.threadPoolExecutor = ThreadPoolExecutor(
            INITIAL_POOL_SIZE, MAX_POOL_SIZE,
            KEEP_ALIVE_TIME, TimeUnit.SECONDS, workQueue, threadFactory
        )
    }

    override fun execute(command: Runnable?) {
        command ?: return
        this.threadPoolExecutor.execute(command)
    }

    private class JobThreadFactory : ThreadFactory {
        private var counter = 0
        private val THREAD_NAME = "g_android_%d"

        private fun getNextThreadName(): String = String.format(THREAD_NAME, counter++)

        override fun newThread(runnable: Runnable): Thread = Thread(runnable, getNextThreadName())
    }

    override fun getSingleThreadExecutor(name: String): ExecutorService {
        singleThreadExecutors[name]?.let {
            return it
        } ?: run {
            val executor = Executors.newSingleThreadExecutor(NamedThreadFactory(name))
            singleThreadExecutors[name] = executor
            return executor
        }
    }

    override fun executeOnSingleThreadExecutor(threadName: String, runnable: Runnable) {
        getSingleThreadExecutor(threadName).execute(runnable)
    }

    override fun shutDownSingleThreadExecutor(threadName: String) {
        val executorService = singleThreadExecutors.remove(threadName);
        executorService?.shutdown()
    }

}
