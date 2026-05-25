package com.employee.system.repository;

import com.employee.system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

public class EmployeeRepositoryTest {

    private EmployeeRepository employeeRepository;

    @BeforeEach
    void setUp() {
        // Clear static state before each test by using reflection to reset the map
        try {
            java.lang.reflect.Field employeesField = EmployeeRepository.class.getDeclaredField("employees");
            employeesField.setAccessible(true);
            java.util.Map<Long, Employee> map = (java.util.Map<Long, Employee>) employeesField.get(null);
            map.clear();

            java.lang.reflect.Field nextIdField = EmployeeRepository.class.getDeclaredField("nextId");
            nextIdField.setAccessible(true);
            nextIdField.set(null, 1L);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        employeeRepository = new EmployeeRepository();
    }

    // ===================== save() =====================

    @Test
    void save_newEmployee_assignsIdAndDates() {
        Employee emp = new Employee(null, "EMP010", "Alice", "Brown", "alice@company.com",
                "1234567890", "IT", "Developer", LocalDate.of(2022, 1, 1),
                "ACTIVE", "100 Test St", LocalDate.of(1993, 4, 10), "FEMALE",
                null, null);

        Employee saved = employeeRepository.save(emp);

        assertNotNull(saved.getId());
        assertNotNull(saved.getCreatedAt());
        assertNotNull(saved.getUpdatedAt());
        assertEquals(LocalDate.now(), saved.getCreatedAt());
        assertEquals(LocalDate.now(), saved.getUpdatedAt());
    }

    @Test
    void save_newEmployee_isRetrievableById() {
        Employee emp = new Employee(null, "EMP011", "Bob", "Green", "bob@company.com",
                "1234567891", "Finance", "Analyst", LocalDate.of(2021, 5, 1),
                "ACTIVE", "200 Test Ave", LocalDate.of(1991, 7, 20), "MALE",
                null, null);

        Employee saved = employeeRepository.save(emp);
        Optional<Employee> found = employeeRepository.findById(saved.getId());

        assertTrue(found.isPresent());
        assertEquals("Bob", found.get().getFirstName());
        assertEquals("EMP011", found.get().getEmployeeId());
    }

    @Test
    void save_existingEmployee_updatesWithoutChangingId() {
        Optional<Employee> existing = employeeRepository.findById(1L);
        assertTrue(existing.isPresent());

        Employee emp = existing.get();
        emp.setFirstName("UpdatedJohn");
        employeeRepository.save(emp);

        Optional<Employee> updated = employeeRepository.findById(1L);
        assertTrue(updated.isPresent());
        assertEquals("UpdatedJohn", updated.get().getFirstName());
        assertEquals(1L, updated.get().getId());
    }

    @Test
    void save_existingEmployee_updatesUpdatedAt() {
        Optional<Employee> existing = employeeRepository.findById(1L);
        assertTrue(existing.isPresent());

        Employee emp = existing.get();
        emp.setDesignation("Lead Developer");
        Employee saved = employeeRepository.save(emp);

        assertEquals(LocalDate.now(), saved.getUpdatedAt());
    }

    @Test
    void save_multipleNewEmployees_assignsIncrementalIds() {
        Employee emp1 = new Employee(null, "EMP020", "C1", "L1", "c1@company.com",
                "1111111111", "IT", "Dev", LocalDate.now(), "ACTIVE", "Addr1",
                LocalDate.of(1990, 1, 1), "MALE", null, null);
        Employee emp2 = new Employee(null, "EMP021", "C2", "L2", "c2@company.com",
                "2222222222", "IT", "Dev", LocalDate.now(), "ACTIVE", "Addr2",
                LocalDate.of(1991, 2, 2), "FEMALE", null, null);

        Employee saved1 = employeeRepository.save(emp1);
        Employee saved2 = employeeRepository.save(emp2);

        assertNotEquals(saved1.getId(), saved2.getId());
        assertTrue(saved2.getId() > saved1.getId());
    }

    // ===================== findById() =====================

    @Test
    void findById_existingId_returnsEmployee() {
        Optional<Employee> result = employeeRepository.findById(1L);

        assertTrue(result.isPresent());
        assertEquals(1L, result.get().getId());
        assertEquals("John", result.get().getFirstName());
        assertEquals("Doe", result.get().getLastName());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Employee> result = employeeRepository.findById(999L);

        assertFalse(result.isPresent());
    }

    @Test
    void findById_nullId_returnsEmpty() {
        Optional<Employee> result = employeeRepository.findById(null);

        assertFalse(result.isPresent());
    }

    // ===================== findByEmployeeId() =====================

    @Test
    void findByEmployeeId_existingEmployeeId_returnsEmployee() {
        Optional<Employee> result = employeeRepository.findByEmployeeId("EMP001");

        assertTrue(result.isPresent());
        assertEquals("EMP001", result.