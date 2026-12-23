package org.example.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
public class EmployeePatchRequest {

    @Pattern(regexp = ".*\\S.*", message = "Name cannot be blank")
    @Size(max = 100)
    private String name;

    @Pattern(regexp = ".*\\S.*", message = "Department cannot be blank")
    @Size(max = 100)
    private String department;

    @DecimalMin(value = "0.0", inclusive = false,
            message = "Salary must be greater than zero")
    private BigDecimal salary;
}
