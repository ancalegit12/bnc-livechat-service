package com.bnc.livechat.server.common;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class TaskThreadPoolFactory {

    private static final org.slf4j.Logger LOGGER = org.slf4j.LoggerFactory.getLogger(TaskThreadPoolFactory.class);

    private final ThreadPoolExecutor pool;

    private static final TaskThreadPoolFactory FACTORY = new TaskThreadPoolFactory();

    private final AtomicInteger count = new AtomicInteger(0);

    private TaskThreadPoolFactory() {
        pool = new ThreadPoolExecutor(
                1,
                100,
                3,
                TimeUnit.MINUTES,
                new SynchronousQueue<>(true),
                new CustomThreadFactory(),
                new CustomRejectedExecutionHandler());
    }


    public static TaskThreadPoolFactory getInstance() {
        return FACTORY;
    }

    public ExecutorService getThreadPoolExecutor() {
        return this.pool;
    }

    private class CustomThreadFactory implements ThreadFactory {

        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r);
            String threadName = TaskThreadPoolFactory.class.getSimpleName() + "-" + count.addAndGet(1);
            t.setName(threadName);
            return t;
        }
    }

    private static class CustomRejectedExecutionHandler implements RejectedExecutionHandler {
        @Override
        public void rejectedExecution(Runnable r, ThreadPoolExecutor executor) {
            try {
                executor.getQueue().put(r);
            } catch (Exception e) {
                LOGGER.error(e.getMessage(), e);
            }
        }
    }
}
