package com.sky.annotation;

import com.sky.enumeration.OperationType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.Target;

/**
 * @author xvhaiyang
 * @version 1.0
 * {@code @description:}
 * @since 2026-01-13
 */
@Target( ElementType.METHOD)
@Retention( java.lang.annotation.RetentionPolicy.RUNTIME)
public @interface AutoFill {
    /**
     * 填充类型 枚举类型
     */
    OperationType value();


}
