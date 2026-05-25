package com.employee.system.controller;

import com.employee.system.dto.PerformanceGoalDTO;
import com.employee.system.service.PerformanceGoalService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class PerformanceGoalControllerTest {

    @Mock
    private PerformanceGoalService goalService;

    @InjectMocks
    private PerformanceGoalController performanceGoalController;

    private PerformanceGoalDTO sampleGoalDTO;

    @BeforeEach
    void setUp() {
        sampleGoalDTO = new PerformanceGoalDTO();
        sampleGoalDTO.setId(1L);
        sampleGoalDTO.setTitle("Improve Performance");
        sampleGoalDTO.setDescription("Increase productivity by 20%");
        sampleGoalDTO.setStatus("IN_PROGRESS");
        sampleGoalDTO.setProgressPercentage(50);
    }

    // Tests for createGoal
    @Test
    void createGoal_ShouldReturnCreatedStatus_WhenGoalIsCreated() {
        when(goalService.createGoal(any(PerformanceGoalDTO.class))).thenReturn(sampleGoalDTO);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.createGoal(sampleGoalDTO);

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(sampleGoalDTO.getId(), response.getBody().getId());
        assertEquals(sampleGoalDTO.getTitle(), response.getBody().getTitle());
        verify(goalService, times(1)).createGoal(any(PerformanceGoalDTO.class));
    }

    @Test
    void createGoal_ShouldReturnCreatedGoalBody_WithCorrectData() {
        PerformanceGoalDTO newGoal = new PerformanceGoalDTO();
        newGoal.setTitle("New Goal");
        newGoal.setStatus("PENDING");

        PerformanceGoalDTO createdGoal = new PerformanceGoalDTO();
        createdGoal.setId(2L);
        createdGoal.setTitle("New Goal");
        createdGoal.setStatus("PENDING");

        when(goalService.createGoal(any(PerformanceGoalDTO.class))).thenReturn(createdGoal);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.createGoal(newGoal);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(2L, response.getBody().getId());
        assertEquals("New Goal", response.getBody().getTitle());
        assertEquals("PENDING", response.getBody().getStatus());
    }

    @Test
    void createGoal_ShouldDelegateToService_WithProvidedDTO() {
        PerformanceGoalDTO inputDTO = new PerformanceGoalDTO();
        inputDTO.setTitle("Test Goal");

        when(goalService.createGoal(inputDTO)).thenReturn(sampleGoalDTO);

        performanceGoalController.createGoal(inputDTO);

        verify(goalService).createGoal(inputDTO);
    }

    // Tests for getGoalById
    @Test
    void getGoalById_ShouldReturnOkStatus_WhenGoalExists() {
        when(goalService.getGoalById(1L)).thenReturn(sampleGoalDTO);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.getGoalById(1L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(goalService, times(1)).getGoalById(1L);
    }

    @Test
    void getGoalById_ShouldReturnCorrectGoal_ForGivenId() {
        PerformanceGoalDTO goal = new PerformanceGoalDTO();
        goal.setId(5L);
        goal.setTitle("Specific Goal");
        goal.setStatus("COMPLETED");

        when(goalService.getGoalById(5L)).thenReturn(goal);

        ResponseEntity<PerformanceGoalDTO> response = performanceGoalController.getGoalById(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(5L, response.getBody().getId());
        assertEquals("Specific Goal", response.getBody().getTitle());
        assertEquals("COMPLETED", response.getBody().getStatus());
    }

    @Test
    void getGoalById_ShouldPropagateException_WhenServiceThrowsException() {
        when(goalService.getGoalById(999L)).thenThrow(new RuntimeException("Goal not found"));

        assertThrows(RuntimeException.class, () -> performanceGoalController.getGoalById(999L));
        verify(goalService, times(1)).getGoalById(999L);
    }

    // Tests for getGoalsByEmployee
    @Test
    void getGoalsByEmployee_ShouldReturnOkStatus_WithListOfGoals() {
        List<PerformanceGoalDTO