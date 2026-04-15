package com.hospital.rbac.util;

import org.springframework.context.ApplicationContext;

/**
 * SpringContext — static bridge between the JavaFX lifecycle and Spring IoC container.
 *
 * JavaFX creates its own controller instances via FXMLLoader; this utility allows
 * FXMLLoader to use Spring's ApplicationContext as the controller factory, enabling
 * full dependency injection in JavaFX controllers.
 *
 * Usage in FXMLLoader:
 *   loader.setControllerFactory(SpringContext.getContext()::getBean);
 */
public class SpringContext {

    private static ApplicationContext context;

    public static void setContext(ApplicationContext applicationContext) {
        context = applicationContext;
    }

    public static ApplicationContext getContext() {
        return context;
    }

    public static <T> T getBean(Class<T> beanClass) {
        return context.getBean(beanClass);
    }
}
