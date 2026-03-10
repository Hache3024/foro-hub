package com.hache.demo.infra;

import java.util.List;

public record ApiValidationErrorResponse(String mensaje, List<ApiFieldError> errores) {
}

