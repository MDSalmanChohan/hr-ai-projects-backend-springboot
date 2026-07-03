package com.peoplehum.hrai;

import com.peoplehum.hrai.dto.EmployeeRequest;
import com.peoplehum.hrai.dto.EmployeeResponse;
import com.peoplehum.hrai.entity.Employee;
import com.peoplehum.hrai.exception.DuplicateResourceException;
import com.peoplehum.hrai.exception.ResourceNotFoundException;
import com.peoplehum.hrai.repository.EmployeeRepository;
import com.peoplehum.hrai.service.EmployeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.time.LocalDate;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

class EmployeeServiceTest {

    @Mock
    private EmployeeRepository employeeRepository;

    private EmployeeService employeeService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        employeeService = new EmployeeService(employeeRepository);
    }

    @Test
    void createEmployee_shouldSucceed_whenEmailIsUnique() {
        EmployeeRequest request = new EmployeeRequest();
        request.setFullName("Jane Doe");
        request.setEmail("jane.doe@peoplehum.com");
        request.setDepartment("Engineering");
        request.setDesignation("Backend Developer");
        request.setDateOfJoining(LocalDate.now());
        request.setSalary(60000.0);

        Employee savedEntity = Employee.builder()
                .id(1L)
                .fullName(request.getFullName())
                .email(request.getEmail())
                .department(request.getDepartment())
                .designation(request.getDesignation())
                .dateOfJoining(request.getDateOfJoining())
                .salary(request.getSalary())
                .status(Employee.EmployeeStatus.ACTIVE)
                .build();

        when(employeeRepository.findByEmail(request.getEmail())).thenReturn(Optional.empty());
        when(employeeRepository.save(any(Employee.class))).thenReturn(savedEntity);

        EmployeeResponse response = employeeService.createEmployee(request);

        assertNotNull(response);
        assertEquals("Jane Doe", response.getFullName());
        assertEquals(Employee.EmployeeStatus.ACTIVE, response.getStatus());
    }

    @Test
    void createEmployee_shouldThrow_whenEmailAlreadyExists() {
        EmployeeRequest request = new EmployeeRequest();
        request.setEmail("duplicate@peoplehum.com");
        request.setFullName("John Smith");
        request.setDepartment("HR");
        request.setDesignation("Recruiter");
        request.setDateOfJoining(LocalDate.now());
        request.setSalary(45000.0);

        when(employeeRepository.findByEmail(request.getEmail()))
                .thenReturn(Optional.of(new Employee()));

        assertThrows(DuplicateResourceException.class, () -> employeeService.createEmployee(request));
    }

    @Test
    void getEmployeeById_shouldThrow_whenNotFound() {
        when(employeeRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> employeeService.getEmployeeById(99L));
    }
}
