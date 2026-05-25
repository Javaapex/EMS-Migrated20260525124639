package com.employee.system.controller;

import com.employee.system.dto.LeaveBalanceDTO;
import com.employee.system.dto.LeaveDTO;
import com.employee.system.service.LeaveService;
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
public class LeaveControllerTest {

    @Mock
    private LeaveService leaveService;

    @InjectMocks
    private LeaveController leaveController;

    private LeaveDTO sampleLeaveDTO;
    private LeaveBalanceDTO sampleLeaveBalanceDTO;

    @BeforeEach
    void setUp() {
        sampleLeaveDTO = new LeaveDTO();
        sampleLeaveDTO.setId(1L);

        sampleLeaveBalanceDTO = new LeaveBalanceDTO();
    }

    // ===================== applyLeave =====================

    @Test
    void applyLeave_shouldReturnCreatedStatus_whenLeaveIsApplied() {
        LeaveDTO inputDTO = new LeaveDTO();
        LeaveDTO createdDTO = new LeaveDTO();
        createdDTO.setId(10L);

        when(leaveService.applyLeave(inputDTO)).thenReturn(createdDTO);

        ResponseEntity<LeaveDTO> response = leaveController.applyLeave(inputDTO);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(10L, response.getBody().getId());
        verify(leaveService, times(1)).applyLeave(inputDTO);
    }

    @Test
    void applyLeave_shouldReturnBodyFromService_whenServiceReturnsDTO() {
        LeaveDTO inputDTO = new LeaveDTO();
        inputDTO.setId(5L);
        LeaveDTO returnedDTO = new LeaveDTO();
        returnedDTO.setId(5L);

        when(leaveService.applyLeave(inputDTO)).thenReturn(returnedDTO);

        ResponseEntity<LeaveDTO> response = leaveController.applyLeave(inputDTO);

        assertNotNull(response.getBody());
        assertEquals(5L, response.getBody().getId());
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
    }

    @Test
    void applyLeave_shouldPropagateException_whenServiceThrows() {
        LeaveDTO inputDTO = new LeaveDTO();
        when(leaveService.applyLeave(any(LeaveDTO.class))).thenThrow(new RuntimeException("Service error"));

        assertThrows(RuntimeException.class, () -> leaveController.applyLeave(inputDTO));
        verify(leaveService, times(1)).applyLeave(inputDTO);
    }

    // ===================== approveLeave =====================

    @Test
    void approveLeave_shouldReturnOkStatus_whenApproveIsTrue() {
        LeaveDTO updatedDTO = new LeaveDTO();
        updatedDTO.setId(1L);

        when(leaveService.approveLeave(1L, true)).thenReturn(updatedDTO);

        ResponseEntity<LeaveDTO> response = leaveController.approveLeave(1L, true);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        verify(leaveService, times(1)).approveLeave(1L, true);
    }

    @Test
    void approveLeave_shouldReturnOkStatus_whenApproveIsFalse() {
        LeaveDTO updatedDTO = new LeaveDTO();
        updatedDTO.setId(2L);

        when(leaveService.approveLeave(2L, false)).thenReturn(updatedDTO);

        ResponseEntity<LeaveDTO> response = leaveController.approveLeave(2L, false);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getId());
        verify(leaveService, times(1)).approveLeave(2L, false);
    }

    @Test
    void approveLeave_shouldPropagateException_whenServiceThrows() {
        when(leaveService.approveLeave(anyLong(), anyBoolean())).thenThrow(new RuntimeException("Not found"));

        assertThrows(RuntimeException.class, () -> leaveController.approveLeave(99L, true));
        verify(leaveService, times(1)).approveLeave(99L, true);
    }

    // ===================== getLeavesByEmployee =====================

    @Test
    void getLeavesByEmployee_shouldReturnOkWithList_whenEmployeeHasLeaves() {
        LeaveDTO leave1 = new LeaveDTO();
        leave1.setId(1L);
        LeaveDTO leave2 = new LeaveDTO();
        leave2.setId(2L);
        List<LeaveDTO> leaves = Arrays.asList(leave1, leave2);

        when(leaveService.getLeavesByEmployee(100L)).thenReturn(leaves);

        ResponseEntity<List<LeaveDTO>> response = leaveController.getLeavesByEmployee(100L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody