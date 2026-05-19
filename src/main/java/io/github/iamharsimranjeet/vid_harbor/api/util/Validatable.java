package io.github.iamharsimranjeet.vid_harbor.api.util;

import org.springframework.validation.Errors;

public interface Validatable {
    void validate(Errors errors);
}
