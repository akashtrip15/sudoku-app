package com.gic.sudoku.validator;

import lombok.Getter;

@Getter
public class ValidationResult {

    private final boolean isValid;
    private final String failureMessage;

    private ValidationResult(boolean isValid, String failureMessage) {
        this.isValid = isValid;
        this.failureMessage = failureMessage;
    }

    public static ValidationResult valid() {
        return new ValidationResult(true, "No rule violations detected.");
    }

    public static ValidationResult invalid(String msg) {
        return new ValidationResult(false, msg);
    }

}
