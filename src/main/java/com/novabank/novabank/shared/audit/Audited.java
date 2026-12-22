package com.novabank.novabank.shared.audit;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Audited {

    String action();
    String actor() default "";
    String target() default "";
    String details() default "";
}
