package com.novabank.novabank.audit.aspect;

import com.novabank.novabank.shared.audit.AuditContext;
import com.novabank.novabank.shared.audit.AuditEvent;
import com.novabank.novabank.shared.audit.Audited;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.aop.support.AopUtils;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.expression.ExpressionParser;
import org.springframework.expression.spel.standard.SpelExpressionParser;
import org.springframework.expression.spel.support.StandardEvaluationContext;
import org.springframework.stereotype.Component;

import java.lang.reflect.Method;
import java.time.LocalDateTime;

@Aspect
@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuditAspect {
    private static final Logger log = LoggerFactory.getLogger(AuditAspect.class);

    private final ApplicationEventPublisher events;
    private final ExpressionParser parser = new SpelExpressionParser();

    public AuditAspect(ApplicationEventPublisher events) {
        this.events = events;
    }

    @Around("@annotation(com.novabank.novabank.shared.audit.Audited)")
    public Object audit(ProceedingJoinPoint joinPoint) throws Throwable {
        Audited audited = auditedAnnotation(joinPoint);
        Object result;
        try {
            result = joinPoint.proceed();
        } catch (Throwable failure) {
            publish(joinPoint, audited, null, failure);
            throw failure;
        }
        publish(joinPoint, audited, result, null);
        return result;
    }

    private static Audited auditedAnnotation(ProceedingJoinPoint joinPoint) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = AopUtils.getMostSpecificMethod(signature.getMethod(), joinPoint.getTarget().getClass());
        Audited audited = AnnotatedElementUtils.findMergedAnnotation(method, Audited.class);
        if (audited == null) {
            throw new IllegalStateException("Annotation @Audited introuvable sur " + method);
        }
        return audited;
    }

    private void publish(ProceedingJoinPoint joinPoint, Audited audited, Object result, Throwable failure) {
        try {
            StandardEvaluationContext context = buildContext(joinPoint, result);
            boolean failed = failure != null;

            String actor = evaluate(audited.actor(), context, failed);
            if (actor == null) {
                actor = AuditContext.currentActor();
            }

            events.publishEvent(new AuditEvent(
                    audited.action(),
                    actor,
                    evaluate(audited.target(), context, failed),
                    evaluate(audited.details(), context, failed),
                    !failed,
                    failed ? failure.getClass().getSimpleName() : null,
                    failed ? failure.getMessage() : null,
                    AuditContext.currentIp(),
                    LocalDateTime.now()));
        } catch (Exception e) {
            log.error("Impossible de produire l'audit de l'action {}", audited.action(), e);
        }
    }

    private StandardEvaluationContext buildContext(ProceedingJoinPoint joinPoint, Object result) {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        String[] names = signature.getParameterNames();
        Object[] args = joinPoint.getArgs();

        StandardEvaluationContext context = new StandardEvaluationContext();
        for (int i = 0; i < args.length; i++) {
            context.setVariable("p" + i, args[i]);          // #p0, #p1...
            if (names != null) {
                context.setVariable(names[i], args[i]);     // #nomDuParametre
            }
        }
        context.setVariable("result", result);
        return context;
    }

    private String evaluate(String expression, StandardEvaluationContext context, boolean failed) {
        if (expression == null || expression.isBlank()) {
            return null;
        }
        try {
            Object value = parser.parseExpression(expression).getValue(context);
            return value == null ? null : String.valueOf(value);
        } catch (Exception e) {
            // Normal quand l'expression utilise #result et que la méthode a échoué
            if (failed) {
                log.debug("Expression d'audit non évaluable après échec : {}", expression);
            } else {
                log.warn("Expression d'audit invalide : {}", expression, e);
            }
            return null;
        }
    }
}
