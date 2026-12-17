package validation;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public abstract class Validation<T> {
    protected ErrorReporter errorReporter = new ErrorReporter();

    public abstract void validate(T t);

    public void validateSize(String[] parts, String line, int expectedLength){
        if (parts.length != expectedLength){
            errorReporter.reportError(
                String.format("Invalid line format: expected %d columns but found %d. Line: %s",
                expectedLength, parts.length, line));
        }
    }

    protected boolean validateNotEmpty(String value, String fieldName, String recordId){
        if(value == null || value.trim().isEmpty()){
            errorReporter.reportError(String.format("Field '%s' cannot be empty in record '%s'", fieldName, recordId));
            return false;
        }
        return true;
    }

    protected void validatePositiveNumber(int value, String fieldName, String recordId){
        if(value <= 0){
            errorReporter.reportError(String.format("Field '%s' must be positive in record '%s', found: %d",
            fieldName, recordId, value));
        }
    }

    protected LocalDate validateDate(String dateStr, String fieldName, String recordId){
        try {
            return LocalDate.parse(dateStr);
        } catch (DateTimeParseException e){
            errorReporter.reportError(String.format("Invalid date format for field '%s' in record '%s': %s",
            fieldName, recordId, dateStr));
            return null;
        }
    }

    protected LocalDateTime validateDateTime(String dateTimeStr, String fieldName, String recordId) {
        if (dateTimeStr == null || dateTimeStr.trim().isEmpty()) {
            errorReporter.reportError(String.format("Field '%s' cannot be empty in record '%s'", fieldName, recordId));
            return null;
        }

        try {
            return LocalDateTime.parse(dateTimeStr);
        } catch (DateTimeParseException e) {
            errorReporter.reportError(String.format("Invalid date format for field '%s' in record '%s': %s",
                    fieldName, recordId, dateTimeStr));
            return null;
        }
    }

    protected boolean validatePositiveDouble(double value, String fieldName, String recordId) {
        if (value <= 0) {
            errorReporter.reportError(String.format("Field '%s' must be positive in record '%s', found: %.2f",
                    fieldName, recordId, value));
            return false;
        }
        return true;
    }

    protected boolean validateNotNull(Object value, String fieldName, String recordId) {
        if (value == null) {
            errorReporter.reportError(String.format("Field '%s' cannot be null in record '%s'", fieldName, recordId));
            return false;
        }
        return true;
    }



    public ErrorReporter getErrorReporter(){
        return errorReporter;
    }

    public void setErrorReporter(ErrorReporter errorReporter) {
        this.errorReporter = errorReporter;
    }
}
