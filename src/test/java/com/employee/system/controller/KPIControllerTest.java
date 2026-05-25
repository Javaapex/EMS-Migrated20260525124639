package com.employee.system.controller;

import com.employee.system.dto.KPIDTO;
import com.employee.system.service.KPIService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class KPIControllerTest {

    @Mock
    private KPIService kpiService;

    @InjectMocks
    private KPIController kpiController;

    private KPIDTO sampleKPIDTO;

    @BeforeEach
    void setUp() {
        sampleKPIDTO = new KPIDTO();
        sampleKPIDTO.setId(1L);
        sampleKPIDTO.setName("Sales Target");
        sampleKPIDTO.setTargetValue(new BigDecimal("100.00"));
        sampleKPIDTO.setCurrentValue(new BigDecimal("50.00"));
        sampleKPIDTO.setFrequency("MONTHLY");
        sampleKPIDTO.setActive(true);
    }

    // ===================== createKPI Tests =====================

    @Test
    void createKPI_shouldReturnCreatedStatusAndBody() {
        when(kpiService.createKPI(any(KPIDTO.class))).thenReturn(sampleKPIDTO);

        ResponseEntity<KPIDTO> response = kpiController.createKPI(sampleKPIDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Sales Target", response.getBody().getName());
        verify(kpiService, times(1)).createKPI(sampleKPIDTO);
    }

    @Test
    void createKPI_shouldPassDTOToServiceAndReturnResult() {
        KPIDTO inputDTO = new KPIDTO();
        inputDTO.setName("New KPI");
        inputDTO.setTargetValue(new BigDecimal("200.00"));

        KPIDTO returnedDTO = new KPIDTO();
        returnedDTO.setId(2L);
        returnedDTO.setName("New KPI");
        returnedDTO.setTargetValue(new BigDecimal("200.00"));

        when(kpiService.createKPI(inputDTO)).thenReturn(returnedDTO);

        ResponseEntity<KPIDTO> response = kpiController.createKPI(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals(2L, response.getBody().getId());
        assertEquals("New KPI", response.getBody().getName());
        assertEquals(new BigDecimal("200.00"), response.getBody().getTargetValue());
    }

    @Test
    void createKPI_whenServiceReturnsMinimalDTO_shouldStillReturnCreated() {
        KPIDTO minimalDTO = new KPIDTO();
        when(kpiService.createKPI(any(KPIDTO.class))).thenReturn(minimalDTO);

        ResponseEntity<KPIDTO> response = kpiController.createKPI(minimalDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
    }

    // ===================== getKPIById Tests =====================

    @Test
    void getKPIById_shouldReturnOkStatusAndKPI() {
        when(kpiService.getKPIById(1L)).thenReturn(sampleKPIDTO);

        ResponseEntity<KPIDTO> response = kpiController.getKPIById(1L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("Sales Target", response.getBody().getName());
        verify(kpiService, times(1)).getKPIById(1L);
    }

    @Test
    void getKPIById_shouldCallServiceWithCorrectId() {
        KPIDTO anotherKPI = new KPIDTO();
        anotherKPI.setId(99L);
        anotherKPI.setName("Another KPI");

        when(kpiService.getKPIById(99L)).thenReturn(anotherKPI);

        ResponseEntity<KPIDTO> response = kpiController.getKPIById(99L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(99L, response.getBody().getId());
        assertEquals("Another KPI", response.getBody().getName());
        verify(kpiService, times(1)).getKPIById(99L);
    }

    @Test
    void getKPIById_whenServiceThrowsException_shouldPropagateException() {
        when(kpiService.getKPIById(999L)).thenThrow(new RuntimeException("KPI not found"));

        assertThrows(RuntimeException.class, () -> kpiController.getKPIById(999L));
        verify(kpiService, times(1)).getKPIById(999L);
    }

    // ===================== getKPIsByEmployee Tests =====================

    @Test
    void getKPIsByEmployee_shouldReturnOkStatusAndList() {
        List