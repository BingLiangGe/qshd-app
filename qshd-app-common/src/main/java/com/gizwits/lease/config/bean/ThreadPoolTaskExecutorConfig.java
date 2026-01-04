package com.gizwits.lease.config.bean;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

/**
 * @BelongsProject: gizwits-lease
 * @BelongsPackage: com.gizwits.lease.config.bean
 * @Author: Micheal.chen
 * @CreateTime: 2019-01-19 15:14
 * @Description: ${Description}
 */
@Configuration
public class ThreadPoolTaskExecutorConfig {

    @Bean(name = "threadPoolTaskExecutor")
    public Executor initExecutor() {
        ThreadPoolTaskExecutor executors = new ThreadPoolTaskExecutor();
        executors.setCorePoolSize(300);
        executors.setMaxPoolSize(600);
        executors.setQueueCapacity(3000);
        executors.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executors.setThreadNamePrefix("batterDevReport");
        executors.setKeepAliveSeconds(60);
        executors.setWaitForTasksToCompleteOnShutdown(true);
        executors.initialize();
        return executors;
    }
}
