
package org.example.service;

import org.example.dto.EmployeePatchRequest;
import org.example.dto.EmployeeRequest;
import org.example.dto.EmployeeResponse;
import org.example.entity.Employee;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.EmployeeRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    @InjectMocks
    private EmployeeService employeeService;

    private Employee employee;

    @BeforeEach
    void setUp() {
        employee = new Employee();
        employee.setId(1L);
        employee.setName("John");
        employee.setDepartment("IT");
        employee.setSalary(new BigDecimal("50000"));
    }

    @Test
    void getEmployeeById_shouldReturnEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        EmployeeResponse response =
                employeeService.getEmployeeById(1L);

        assertNotNull(response);
        assertEquals(1L, response.id());
        assertEquals("John", response.name());
        assertEquals("IT", response.department());

        verify(employeeRepository).findById(1L);
    }

    @Test
    void getEmployeeById_shouldThrowExceptionWhenNotFound() {

        when(employeeRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.getEmployeeById(100L)
        );

        verify(employeeRepository).findById(100L);
    }

    @Test
    void addEmployee_shouldSaveEmployee() {

        EmployeeRequest request = new EmployeeRequest(
                "Alice",
                "HR",
                new BigDecimal("45000")
        );

        when(employeeRepository.save(any(Employee.class)))
                .thenAnswer(invocation -> {
                    Employee saved = invocation.getArgument(0);
                    saved.setId(2L);
                    return saved;
                });

        EmployeeResponse response =
                employeeService.addEmployee(request);

        assertNotNull(response);
        assertEquals(2L, response.id());
        assertEquals("Alice", response.name());
        assertEquals("HR", response.department());

        verify(employeeRepository).save(any(Employee.class));
    }

    @Test
    void updateEmployee_shouldUpdateExistingEmployee() {

        EmployeeRequest request = new EmployeeRequest(
                "John Updated",
                "Finance",
                new BigDecimal("60000")
        );

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);

        EmployeeResponse response =
                employeeService.updateEmployee(1L, request);

        assertEquals("John Updated", response.name());
        assertEquals("Finance", response.department());
        assertEquals(
                new BigDecimal("60000"),
                response.salary()
        );

        verify(employeeRepository).save(employee);
    }

    @Test
    void patchEmployee_shouldUpdateOnlyProvidedFields() {

        EmployeePatchRequest request = new EmployeePatchRequest();
        request.setName("John Updated");

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        when(employeeRepository.save(any(Employee.class)))
                .thenReturn(employee);

        EmployeeResponse response =
                employeeService.patchEmployee(1L, request);

        assertEquals("John Updated", response.name());
        assertEquals("IT", response.department());
        assertEquals(
                new BigDecimal("50000"),
                response.salary()
        );
    }

    @Test
    void deleteEmployee_shouldDeleteExistingEmployee() {

        when(employeeRepository.findById(1L))
                .thenReturn(Optional.of(employee));

        employeeService.deleteEmployee(1L);

        verify(employeeRepository).delete(employee);
    }

    @Test
    void deleteEmployee_shouldThrowExceptionWhenNotFound() {

        when(employeeRepository.findById(100L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> employeeService.deleteEmployee(100L)
        );

        verify(employeeRepository, never()).delete(any());
    }
}
