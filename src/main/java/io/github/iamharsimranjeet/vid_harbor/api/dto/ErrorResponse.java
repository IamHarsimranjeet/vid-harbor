package io.github.iamharsimranjeet.vid_harbor.api.dto;

import java.util.List;

public record ErrorResponse(
        String message,
        Iterable<ErrorDetail> errors
) {
    public ErrorResponse {
        message = (message == null) ? "" : message;
        errors = (errors == null) ? List.of() : errors;
    }

    public record ErrorDetail(String detail) {}
}
