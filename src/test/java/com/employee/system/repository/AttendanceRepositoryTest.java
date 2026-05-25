package com.employee.system.repository;

import com.employee.system.entity.Attendance;
import com.employee.system.entity.Employee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class AttendanceRepositoryTest {

    private AttendanceRepository attendanceRepository;

    private Employee emp1;
    private Employee emp2;

    @BeforeEach
    void setUp() {
        // Clear static state via reflection workaround: just create a new instance
        // Since the map is static, we need to handle state carefully.
        // We'll use the repository as-is and work with the pre-seeded data plus new entries.
        attendanceRepository = new AttendanceRepository();

        emp1 = new Employee(1L, "EMP001", "John", "Doe", "john.doe@company.com", "9876543210",
                "IT", "Senior Developer", LocalDate.of(2020, 1, 15),
                "ACTIVE", "123 Main St", LocalDate.of(1990, 5, 20), "MALE",
                LocalDate.now(), LocalDate.now());

        emp2 = new Employee(99L, "EMP099", "Jane", "Smith", "jane.smith@company.com", "1234567890",
                "HR", "Manager", LocalDate.of(2019, 3, 10),
                "ACTIVE", "456 Oak Ave", LocalDate.of(1985, 8, 15), "FEMALE",
                LocalDate.now(), LocalDate.now());
    }

    // -------------------------------------------------------------------------
    // save() tests
    // -------------------------------------------------------------------------

    @Test
    void save_newAttendance_assignsIdAndDates() {
        Attendance newAttendance = new Attendance(
                null, emp2, LocalDate.of(2024, 6, 1), "PRESENT",
                LocalTime.of(9, 0), LocalTime.of(17, 0), "Normal day",
                null, null
        );

        Attendance saved = attendanceRepository.save(newAttendance);

        assertNotNull(saved.getId(), "ID should be assigned after save");
        assertNotNull(saved.getCreatedAt(), "CreatedAt should be set for new record");
        assertNotNull(saved.getUpdatedAt(), "UpdatedAt should be set");
        assertEquals(LocalDate.now(), saved.getCreatedAt());
        assertEquals(LocalDate.now(), saved.getUpdatedAt());
    }

    @Test
    void save_newAttendance_canBeRetrievedById() {
        Attendance newAttendance = new Attendance(
                null, emp2, LocalDate.of(2024, 6, 2), "ABSENT",
                null, null, "Sick",
                null, null
        );

        Attendance saved = attendanceRepository.save(newAttendance);
        Long assignedId = saved.getId();

        Optional<Attendance> found = attendanceRepository.findById(assignedId);
        assertTrue(found.isPresent(), "Saved attendance should be retrievable by ID");
        assertEquals("ABSENT", found.get().getStatus());
        assertEquals(LocalDate.of(2024, 6, 2), found.get().getAttendanceDate());
    }

    @Test
    void save_existingAttendance_updatesRecord() {
        // First save a new record
        Attendance newAttendance = new Attendance(
                null, emp2, LocalDate.of(2024, 6, 3), "PRESENT",
                LocalTime.of(8, 0), LocalTime.of(16, 0), "Early shift",
                null, null
        );
        Attendance saved = attendanceRepository.save(newAttendance);
        Long id = saved.getId();

        // Now update it
        saved.setStatus("ABSENT");
        saved.setNotes("Updated to absent");
        Attendance updated = attendanceRepository.save(saved);

        assertEquals(id, updated.getId(), "ID should remain the same after update");
        assertEquals("ABSENT", updated.getStatus());
        assertEquals("Updated to absent", updated.getNotes());
        assertEquals(LocalDate.now(), updated.getUpdatedAt());
    }

    @Test
    void save_existingAttendance_doesNotChangeCreatedAt() {
        Attendance newAttendance = new Attendance(
                null, emp2, LocalDate.of(2024, 6, 4), "PRESENT",
                LocalTime.of(9, 0), LocalTime.of(17, 0), "Day",
                null, null
        );
        Attendance saved = attendanceRepository.save(newAttendance);
        LocalDate originalCreatedAt = saved.getCreatedAt();

        // Update the record
        saved.setStatus("HALF_DAY");
        attendanceRepository.save(saved);

        // CreatedAt should not be overwritten on update (id is not null)
        assertEquals(originalCreatedAt, saved.getCreatedAt());
    }

    // -------------------------------------------------------------------------
    // findById() tests
    // -------------------------------------------------------------------------

    @Test
    void findById_existingId_returnsAttendance() {
        Optional<Attendance> result = attendanceRepository.findById(1L);

        assertTrue(result.isPresent(), "Should find attendance with ID 1");
        assertEquals(1L, result.get().getId());
        assertEquals("PRESENT", result.get().getStatus());
        assertEquals(LocalDate.of(2024, 5, 20), result.get().getAttendanceDate());
    }

    @Test
    void findById_nonExistingId_returnsEmpty() {
        Optional<Attendance> result = attendanceRepository.findById(9999L);

        assertFalse(result.isPresent(), "Should return empty for non-existing ID");
    }

    @Test
    void findById_nullId_returnsEmpty() {