package ua.edu.catalog.web.aop;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Arrays;

/**
 * Лаба 10 (AOP): наскрізне логування CommentService.delete(..) без змін у самому сервісі.
 * Пише аргументи, час виконання і помилку, а виняток кидає далі - його обробляє GlobalApiExceptionHandler.
 */
@Aspect
@Component
public class CommentServiceLoggingAspect {

    private static final Logger log = LoggerFactory.getLogger(CommentServiceLoggingAspect.class);

    @Around("execution(* ua.edu.catalog.core.service.CommentService.delete(..))")
    public Object logDelete(ProceedingJoinPoint pjp) throws Throwable {
        String method = pjp.getSignature().getName();
        log.info("[AOP] -> CommentService.{} args={}", method, Arrays.toString(pjp.getArgs()));
        long start = System.nanoTime();
        try {
            Object result = pjp.proceed();
            log.info("[AOP] <- CommentService.{} OK in {} ms", method, (System.nanoTime() - start) / 1_000_000);
            return result;
        } catch (Throwable e) {
            log.warn("[AOP] x  CommentService.{} failed in {} ms: {}: {}", method,
                    (System.nanoTime() - start) / 1_000_000, e.getClass().getSimpleName(), e.getMessage());
            throw e;
        }
    }
}
