package com.personal.ims.shared.exception;

import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import com.personal.ims.shared.dto.ValidationErrorDto;

@Component
public class ValidationErrorMapper {

    public List<ValidationErrorDto> toValidationErrors(MethodArgumentNotValidException e) {

        // Get all the validation errors from the exception and use the helper method to
        // form detail extension format
        return e.getBindingResult()
                .getAllErrors()
                .stream()
                .map(this::toValidationErrorDto)
                .toList();

    }

    // private helper that formats field or object errors into appropriate format to
    // be inserted as extension in the error response
    private ValidationErrorDto toValidationErrorDto(ObjectError error) {

        // get code from the ObjectError
        String errorCode = error.getCode();

        // if error is a field error, then get the specific field where the validation
        // error happened
        String field = error instanceof FieldError fieldError
                ? fieldError.getField()
                : null;

        // if code starts with NotNull or NotBlank, return appropriate
        if (errorCode != null && ((errorCode.startsWith("NotNull")) || (errorCode.startsWith("NotBlank")))) {
            return new ValidationErrorDto(field, "required", "This field is required.");

        }

        // if validation error is not field level, return general error
        return new ValidationErrorDto(field, "invalid", "Invalid value.");
    }
}
