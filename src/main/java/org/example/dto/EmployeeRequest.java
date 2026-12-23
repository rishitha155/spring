package org.example.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record EmployeeRequest(

        @NotBlank(message = "Name is required")
        @Size(max = 100)
        String name,

        @NotBlank(message = "Department is required")
        @Size(max = 100)
        String department,

        @NotNull(message = "Salary is required")
        @DecimalMin(value = "0.0", inclusive = false,
                message = "Salary must be greater than zero")
        BigDecimal salary

) {}
