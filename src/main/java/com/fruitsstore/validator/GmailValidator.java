package com.fruitsstore.validator;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class GmailValidator implements ConstraintValidator<ValidGmail, String> {

    private static final Pattern EMAIL = Pattern.compile(
        "^[a-zA-Z0-9._%+\\-]+@[a-zA-Z0-9.\\-]+\\.[a-zA-Z]{2,}$",
        Pattern.CASE_INSENSITIVE
    );
    @Override public boolean isValid(String email, ConstraintValidatorContext ctx) {
        return email != null && !email.isBlank() && EMAIL.matcher(email).matches();
    }
}
