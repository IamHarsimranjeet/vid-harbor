package io.github.iamharsimranjeet.video_service.api.util;

import org.springframework.validation.Errors;

public interface Validatable {
    void validate(Errors errors);
}
