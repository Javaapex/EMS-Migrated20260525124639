package com.employee.system.controller;

import com.employee.system.dto.DocumentDTO;
import com.employee.system.service.DocumentService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DocumentControllerTest {

    @Mock
    private DocumentService documentService;

    @InjectMocks
    private DocumentController documentController;

    @Mock
    private MultipartFile multipartFile;

    @Mock
    private Resource resource;

    private DocumentDTO sampleDocumentDTO;

    @BeforeEach
    void setUp() {
        sampleDocumentDTO = new DocumentDTO();
        sampleDocumentDTO.setId(1L);
        sampleDocumentDTO.setDocType("PASSPORT");
        sampleDocumentDTO.setFileName("test-document.pdf");
        sampleDocumentDTO.setEmployeeId(100L);
    }

    // ===================== upload tests =====================

    @Test
    void upload_shouldReturn201WithDocumentDTO_whenValidInputProvided() throws IOException {
        when(documentService.uploadDocument(any(MultipartFile.class), eq(100L), eq("PASSPORT")))
                .thenReturn(sampleDocumentDTO);

        ResponseEntity<DocumentDTO> response = documentController.upload(multipartFile, 100L, "PASSPORT");

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(1L, response.getBody().getId());
        assertEquals("PASSPORT", response.getBody().getDocType());
        assertEquals("test-document.pdf", response.getBody().getFileName());
        assertEquals(100L, response.getBody().getEmployeeId());
        verify(documentService, times(1)).uploadDocument(multipartFile, 100L, "PASSPORT");
    }

    @Test
    void upload_shouldReturn201_whenDifferentDocTypeProvided() throws IOException {
        DocumentDTO contractDTO = new DocumentDTO();
        contractDTO.setId(2L);
        contractDTO.setDocType("CONTRACT");
        contractDTO.setFileName("contract.pdf");
        contractDTO.setEmployeeId(200L);

        when(documentService.uploadDocument(any(MultipartFile.class), eq(200L), eq("CONTRACT")))
                .thenReturn(contractDTO);

        ResponseEntity<DocumentDTO> response = documentController.upload(multipartFile, 200L, "CONTRACT");

        assertNotNull(response);
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2L, response.getBody().getId());
        assertEquals("CONTRACT", response.getBody().getDocType());
        assertEquals(200L, response.getBody().getEmployeeId());
    }

    @Test
    void upload_shouldPropagateIOException_whenServiceThrowsIOException() throws IOException {
        when(documentService.uploadDocument(any(MultipartFile.class), anyLong(), anyString()))
                .thenThrow(new IOException("File storage error"));

        assertThrows(IOException.class, () -> documentController.upload(multipartFile, 100L, "PASSPORT"));
        verify(documentService, times(1)).uploadDocument(multipartFile, 100L, "PASSPORT");
    }

    @Test
    void upload_shouldCallServiceWithCorrectParameters() throws IOException {
        when(documentService.uploadDocument(eq(multipartFile), eq(50L), eq("ID_CARD")))
                .thenReturn(sampleDocumentDTO);

        documentController.upload(multipartFile, 50L, "ID_CARD");

        verify(documentService).uploadDocument(multipartFile, 50L, "ID_CARD");
    }

    // ===================== listByEmployee tests =====================

    @Test
    void listByEmployee_shouldReturn200WithListOfDocuments_whenEmployeeHasDocuments() {
        DocumentDTO doc1 = new DocumentDTO();
        doc1.setId(1L);
        doc1.setEmployeeId(100L);
        doc1.setDocType("PASSPORT");

        DocumentDTO doc2 = new DocumentDTO();
        doc2.setId(2L);
        doc2.setEmployeeId(100L);
        doc2.setDocType("CONTRACT");

        List<DocumentDTO> documents = Arrays.asList(doc1, doc2);
        when(documentService.listByEmployee(100L)).thenReturn(documents);

        ResponseEntity<List<DocumentDTO>> response = documentController.listByEmployee(100L);

        assertNotNull(response);
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(2, response.getBody().size());
        assertEquals(1L, response.getBody().get(0).getId());
        assertEquals(2L, response.getBody().get(1).getId());
        verify(documentService, times(1)).listByEmployee(100L);
    }

    @Test
    void listByEmployee_shouldReturn200WithEmptyList_whenEmployeeHasNoDocuments() {
        when(documentService.listByEmployee(999L)).thenReturn(Collections.emptyList());

        ResponseEntity<List<DocumentDTO>> response