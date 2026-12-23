package org.example.repository;

import org.example.entity.Employee;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
class EmployeeRepositoryTest {

    @Autowired
    private EmployeeRepository employeeRepository;

    private Employee createEmployee() {

        Employee employee = new Employee();

        employee.setName("John");
        employee.setDepartment("IT");
        employee.setSalary(new BigDecimal("50000"));

        return employee;
    }

    @Test
    void saveEmployee_shouldPersistEmployee() {

        Employee employee = createEmployee();

        Employee savedEmployee =
                employeeRepository.save(employee);

        assertNotNull(savedEmployee.getId());
        assertEquals("John", savedEmployee.getName());
        assertEquals("IT", savedEmployee.getDepartment());
    }

    @Test
    void findById_shouldReturnEmployee() {

        Employee employee =
                employeeRepository.save(createEmployee());

        Optional<Employee> result =
                employeeRepository.findById(employee.getId());

        assertTrue(result.isPresent());
        assertEquals("John", result.get().getName());
    }

    @Test
    void findAll_shouldReturnEmployees() {

        employeeRepository.save(createEmployee());

        Employee second = createEmployee();
        second.setName("Alice");

        employeeRepository.save(second);

        assertEquals(2, employeeRepository.findAll().size());
    }

    @Test
    void deleteById_shouldDeleteEmployee() {

        Employee employee =
                employeeRepository.save(createEmployee());

        Long id = employee.getId();

        employeeRepository.deleteById(id);

        assertFalse(employeeRepository.existsById(id));
    }

    @Test
    void count_shouldReturnEmployeeCount() {

        employeeRepository.save(createEmployee());

        assertEquals(1, employeeRepository.count());
    }
}
