package com.gurpreet.starter.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * Common request shape for paginated list/search endpoints.
 * Extend and add filter fields per module (e.g. LeadSearchRequest extends PageableRequest).
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class PageableRequest extends BaseRequest {

    @Min(value = 0, message = "page must be >= 0")
    private int page = 0;

    @Min(value = 1, message = "size must be >= 1")
    @Max(value = 100, message = "size must be <= 100")
    private int size = 10;

    @NotBlank
    @Pattern(regexp = "[A-Za-z_][A-Za-z0-9_]*(\\.[A-Za-z_][A-Za-z0-9_]*)*", message = "invalid sort property")
    private String sortBy = "id";

    @NotBlank
    @Pattern(regexp = "(?i)ASC|DESC", message = "sortDirection must be ASC or DESC")
    private String sortDirection = "DESC"; // ASC | DESC
}
