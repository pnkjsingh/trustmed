//package com.trustmed.authService.util;
//
//import org.aspectj.lang.JoinPoint;
//import org.aspectj.lang.annotation.*;
//import org.aspectj.lang.reflect.MethodSignature;
//import org.slf4j.*;
//import org.springframework.stereotype.Component;
//
//@Aspect
//@Component
//public class LoggingAspect {
//
//	private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);
//	
//	// Log all methods in your project package
//	@Pointcut("execution(* com.trustMed..*(..))")
//	public void applicationPackagePointcut() {}
//	
//	// Log method entry
//	@Before("applicationPackagePointcut()")
//	public void logMethodEntry(JoinPoint joinPoint) {
//		MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
//		logger.info("➡️ Entering: {}.{}() with arguments = {}",
//			methodSignature.getDeclaringType().getSimpleName(),
//			methodSignature.getName(),
//			joinPoint.getArgs());
//	}
//
//	// Log method exit
//	@AfterReturning(pointcut = "applicationPackagePointcut()", returning = "result")
//	public void logMethodExit(JoinPoint joinPoint, Object result) {
//		MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
//		logger.info("⬅️ Exiting: {}.{}() with result = {}",
//				methodSignature.getDeclaringType().getSimpleName(),
//				methodSignature.getName(),
//				result);
//	}
//
//	// Log exceptions
//	@AfterThrowing(pointcut = "applicationPackagePointcut()", throwing = "exception")
//	public void logMethodException(JoinPoint joinPoint, Throwable exception) {
//		MethodSignature methodSignature = (MethodSignature) joinPoint.getSignature();
//		logger.error("❌ Exception in: {}.{}() with message = {}",
//				methodSignature.getDeclaringType().getSimpleName(),
//				methodSignature.getName(),
//				exception.getMessage(), exception);
//	}
//}
