package com.employee.system.controller;

import com.employee.system.dto.SelfAssessmentDTO;
import com.employee.system.service.SelfAssessmentService;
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
public class SelfAssessmentControllerTest {

    @Mock
    private SelfAssessmentService assessmentService;

    @InjectMocks
    private SelfAssessmentController selfAssessmentController;

    private SelfAssessmentDTO sampleDTO;

    @BeforeEach
    void setUp() {
        sampleDTO = new SelfAssessmentDTO();
        sampleDTO.setId(1L);
    }

    // ---- createAssessment ----

    @Test
    void createAssessment_returnsCreatedStatus() {
        SelfAssessmentDTO inputDTO = new SelfAssessmentDTO();
        SelfAssessmentDTO createdDTO = new SelfAssessmentDTO();
        createdDTO.setId(10L);

        when(assessmentService.createAssessment(inputDTO)).thenReturn(createdDTO);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.createAssessment(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        verify(assessmentService, times(1)).createAssessment(inputDTO);
    }

    @Test
    void createAssessment_returnsBodyFromService() {
        SelfAssessmentDTO inputDTO = new SelfAssessmentDTO();
        SelfAssessmentDTO createdDTO = new SelfAssessmentDTO();
        createdDTO.setId(99L);

        when(assessmentService.createAssessment(any(SelfAssessmentDTO.class))).thenReturn(createdDTO);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.createAssessment(inputDTO);

        assertSame(createdDTO, response.getBody());
    }

    @Test
    void createAssessment_serviceThrowsException_propagates() {
        SelfAssessmentDTO inputDTO = new SelfAssessmentDTO();
        when(assessmentService.createAssessment(any())).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> selfAssessmentController.createAssessment(inputDTO));
    }

    // ---- getAssessmentById ----

    @Test
    void getAssessmentById_returnsOkWithBody() {
        when(assessmentService.getAssessmentById(1L)).thenReturn(sampleDTO);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.getAssessmentById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(assessmentService, times(1)).getAssessmentById(1L);
    }

    @Test
    void getAssessmentById_differentId_callsServiceWithCorrectId() {
        SelfAssessmentDTO dto = new SelfAssessmentDTO();
        dto.setId(42L);
        when(assessmentService.getAssessmentById(42L)).thenReturn(dto);

        ResponseEntity<SelfAssessmentDTO> response = selfAssessmentController.getAssessmentById(42L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(42L, response.getBody().getId());
        verify(assessmentService).getAssessmentById(42L);
    }

    @Test
    void getAssessmentById_serviceThrowsException_propagates() {
        when(assessmentService.getAssessmentById(anyLong())).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> selfAssessmentController.getAssessmentById(999L));
    }

    // ---- getAssessmentsByEmployee ----

    @Test
    void getAssessmentsByEmployee_returnsOkWithList() {
        SelfAssessmentDTO dto1 = new SelfAssessmentDTO();
        dto1.setId(1L);
        SelfAssessmentDTO dto2 = new SelfAssessmentDTO();
        dto2.setId(2L);
        List<SelfAssessmentDTO> list = Arrays.asList(dto1, dto2);

        when(assessmentService.getAssessmentsByEmployee(5L)).thenReturn(list);

        ResponseEntity<List<SelfAssessmentDTO>> response = selfAssessmentController.getAssessmentsByEmployee(5L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
        assertEquals(2L, response.getBody().get(1).getId());
        verify(assessmentService, times(1)).getAssessmentsByEmployee(5L);
    }

    @Test
    void getAssessmentsByEmployee_emptyList_returnsOkWithEmptyList() {
        when(assessmentService.getAssessmentsByEmployee(anyLong())).thenReturn(Collections.emptyList());