package org.example.junit;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class EmployeeParameterizedTest {

    @ParameterizedTest
    @ValueSource(doubles = {10000, 25000, 50000, 75000})
    void salaryShouldBeGreaterThanZero(double salary) {

        assertTrue(salary > 0);
    }
}