package com.fruitsstore.validator;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.util.regex.Pattern;

public class BangladeshPhoneValidator implements ConstraintValidator<ValidBangladeshPhone, String> {
    private static final Pattern BD_PHONE = Pattern.compile("^(\\+8801|01|8801)[13-9]\\d{8}$");
    @Override public boolean isValid(String phone, ConstraintValidatorContext ctx) {
        if (phone == null || phone.isBlank()) return false;
        return BD_PHONE.matcher(phone.replaceAll("[\\s\\-]", "")).matches();
    }
}