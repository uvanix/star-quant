package com.starquant.core.model.form;

import java.lang.annotation.Retention;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;
import static java.lang.annotation.RetentionPolicy.RUNTIME;

@Retention(RUNTIME)
@Target(FIELD)
public @interface FormSetting {

    String label() default "";

    String placeholder() default "";

    FormFieldType type() default FormFieldType.TEXT;

    boolean required() default true;

    boolean fixed() default true;

    String[] options() default {};

    String[] optionsVal() default {};

    int order() default 0;

    String unit() default "";

    double max() default Double.NaN;

    double min() default Double.NaN;

    double step() default Double.NaN;
}
