package tn.esprit.autoloc.aspect;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.*;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@Order(1)
public class ServiceLoggingAspect {
    // Les methodes publiques des services sont interceptees, pas les controllers.
    @Pointcut("execution(public * tn.esprit.autoloc.service..*.*(..))")
    public void serviceMethods() {}

    @Before("serviceMethods()")
    public void before(JoinPoint jp) {
        log.info("[AOP @Before] Entree : {}", jp.getSignature().toShortString());
    }

    @Around("serviceMethods()")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        long debut = System.nanoTime();
        try {
            return pjp.proceed(); // appelle la vraie methode une seule fois
        } finally {
            log.info("[AOP @Around] {} - duree {} ms", pjp.getSignature().toShortString(),
                    (System.nanoTime() - debut) / 1_000_000);
        }
    }

    @AfterReturning(pointcut = "serviceMethods()", returning = "resultat")
    public void afterReturning(JoinPoint jp, Object resultat) {
        log.info("[AOP @AfterReturning] Succes : {} (type={})", jp.getSignature().toShortString(),
                resultat == null ? "void/null" : resultat.getClass().getSimpleName());
    }

    @AfterThrowing(pointcut = "serviceMethods()", throwing = "erreur")
    public void afterThrowing(JoinPoint jp, Throwable erreur) {
        log.warn("[AOP @AfterThrowing] Echec : {} ({})", jp.getSignature().toShortString(),
                erreur.getClass().getSimpleName());
    }

    @After("serviceMethods()")
    public void after(JoinPoint jp) {
        log.info("[AOP @After] Sortie : {}", jp.getSignature().toShortString());
    }
}
