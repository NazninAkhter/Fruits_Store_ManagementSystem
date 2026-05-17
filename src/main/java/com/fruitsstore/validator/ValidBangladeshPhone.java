package com.fruitsstore.validator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = BangladeshPhoneValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidBangladeshPhone {
    String message() default "Phone must be a valid Bangladesh mobile number (e.g. 01712345678)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
