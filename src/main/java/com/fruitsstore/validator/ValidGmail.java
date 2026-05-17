package com.fruitsstore.validator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;


@Documented
@Constraint(validatedBy = GmailValidator.class)
@Target({ElementType.FIELD, ElementType.PARAMETER})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidGmail {
    String message() default "Invalid email address (e.g. user@example.com)";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
