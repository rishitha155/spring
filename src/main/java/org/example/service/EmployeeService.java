package org.example.service;

import lombok.RequiredArgsConstructor;
import org.example.dto.EmployeePatchRequest;
import org.example.dto.EmployeeRequest;
import org.example.dto.EmployeeResponse;
import org.example.entity.Employee;
import org.example.exception.ResourceNotFoundException;
import org.example.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployeeService {

    private final EmployeeRepository employeeRepository;

    // GET all employees
    public Page<EmployeeResponse> getAllEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable)
                .map(this::toResponse);
    }

    // GET employee by ID
    public EmployeeResponse getEmployeeById(Long id) {
        return toResponse(findEmployee(id));
    }

    // POST - Add employee
    @Transactional
    public EmployeeResponse addEmployee(EmployeeRequest request) {

        Employee employee = new Employee();
        employee.setName(request.name());
        employee.setDepartment(request.department());
        employee.setSalary(request.salary());

        return toResponse(employeeRepository.save(employee));
    }

    // PUT - Replace employee details
    @Transactional
    public EmployeeResponse updateEmployee(
            Long id, EmployeeRequest request) {

        Employee employee = findEmployee(id);

        employee.setName(request.name());
        employee.setDepartment(request.department());
        employee.setSalary(request.salary());

        return toResponse(employeeRepository.save(employee));
    }

    // PATCH - Update selected fields
    @Transactional
    public EmployeeResponse patchEmployee(
            Long id, EmployeePatchRequest request) {

        Employee employee = findEmployee(id);

        if (request.getName() != null) {
            employee.setName(request.getName());
        }

        if (request.getDepartment() != null) {
            employee.setDepartment(request.getDepartment());
        }

        if (request.getSalary() != null) {
            employee.setSalary(request.getSalary());
        }

        return toResponse(employeeRepository.save(employee));
    }

    // DELETE employee
    @Transactional
    public void deleteEmployee(Long id) {
        Employee employee = findEmployee(id);
        employeeRepository.delete(employee);
    }

    // Reusable employee lookup
    private Employee findEmployee(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Employee not found with ID: " + id
                        )
                );
    }

    // Entity to DTO conversion
    private EmployeeResponse toResponse(Employee employee) {
        return new EmployeeResponse(
                employee.getId(),
                employee.getName(),
                employee.getDepartment(),
                employee.getSalary()
        );
    }
}
