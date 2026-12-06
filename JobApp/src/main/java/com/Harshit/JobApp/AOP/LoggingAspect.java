package com.Harshit.JobApp.AOP;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Component
@Aspect
public class LoggingAspect {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoggingAspect.class);

    @Before("execution(* com.Harshit.JobApp.Service.JobService.get*(..))")
    public void logGetMethodCall() {
        LOGGER.info("GET operation called");
    }

    @Before("execution(* com.Harshit.JobApp.Service.JobService.addJob(..))")
    public void logPostMethodCall() {
        LOGGER.info("POST operation called");
    }

    @Before("execution(* com.Harshit.JobApp.Service.JobService.updateJob(..))")
    public void logUpdateMethodCall() {
        LOGGER.info("UPDATE operation called");
    }

    @Before("execution(* com.Harshit.JobApp.Service.JobService.deleteJob(..))")
    public void logDeleteMethodCall() {
        LOGGER.info("DELETE operation called");
    }
}
