package com.xius.librarybuilder.model;

import java.util.List;

public class ValidationResult {

    private boolean valid;

    private boolean requiresInput;

    private List<String> missingFields;

    private String message;

    private String nextQuestion;

    public boolean isValid() {
        return valid;
    }

    public void setValid(boolean valid) {
        this.valid = valid;
    }

    public boolean isRequiresInput() {
        return requiresInput;
    }

    public void setRequiresInput(boolean requiresInput) {
        this.requiresInput = requiresInput;
    }

    public List<String> getMissingFields() {
        return missingFields;
    }

    public void setMissingFields(List<String> missingFields) {
        this.missingFields = missingFields;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getNextQuestion() {
        return nextQuestion;
    }

    public void setNextQuestion(String nextQuestion) {
        this.nextQuestion = nextQuestion;
    }

    public static ValidationResult failure(List<String> fields) {

        ValidationResult result = new ValidationResult();

        result.valid = false;

        result.requiresInput = true;

        result.missingFields = fields;

        result.message =
                "Please provide: " +
                String.join(", ", fields);

        result.nextQuestion =
                "Please provide " +
                fields.get(0);

        return result;
    }

    public static ValidationResult success() {

        ValidationResult result = new ValidationResult();

        result.valid = true;

        result.requiresInput = false;

        return result;
    }
}