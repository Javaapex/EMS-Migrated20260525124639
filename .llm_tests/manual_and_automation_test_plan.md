# Test Plan: Employee System — Java Migration

---

## 1. Unit Test Inventory

### 1.1 `SystemApplication`

| Class | Method | Assertions |
|---|---|---|
| `SystemApplication` | `main()` | Spring context loads without exceptions; all beans are initialized |

```java
@SpringBootTest
class SystemApplicationTest {
    @Test
    void contextLoads() { }
}
```

---

### 1.2 `AttendanceController`

| Method | Scenario | Assert |
|---|---|---|
| `markAttendance()` | Valid DTO | HTTP 201, returned DTO matches input |
| `markAttendance()` | Null body | HTTP 400 Bad Request |
| `markAttendance()` | Duplicate entry | HTTP 409 or service exception propagated |
| `getAttendanceById()` | Valid ID | HTTP 200, correct DTO returned |
| `getAttendanceById()` | Non-existent ID | HTTP 404 |
| `getAttendanceByEmployeeAndDate()` | Valid employee + date | HTTP 200, correct record |
| `getAttendanceByEmployeeAndDate()` | Invalid date format | HTTP 400 |
| `getAttendanceByEmployeeAndDate()` | No record found | HTTP 404 |

```java
@WebMvcTest(AttendanceController.class)
class AttendanceControllerTest {

    @MockBean
    AttendanceService attendanceService;

    @Autowired
    MockMvc mockMvc;

    @Test
    void markAttendance_validInput_returns201() throws Exception {
        AttendanceDTO dto = buildSampleDTO();
        when(attendanceService.markAttendance(any())).thenReturn(dto);

        mockMvc.perform(post("/api/attendance")
                .contentType(MediaType.APPLICATION_JSON)
                .content(asJson(dto)))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.employeeId").value(dto.getEmployeeId()));
    }

    @Test
    void getAttendanceById_notFound_returns404() throws Exception {
        when(attendanceService.getAttendanceById(99L))
            .thenThrow(new ResourceNotFoundException("Not found"));

        mockMvc.perform(get("/api/attendance/99"))
            .andExpect(status().isNotFound());
    }
}
```

---

### 1.3 `DocumentController`

| Method | Scenario | Assert |
|---|---|---|
| `upload()` | Valid file + params | HTTP 201, DocumentDTO returned with correct metadata |
| `upload()` | Empty file | HTTP 400 |
| `upload()` | Unsupported file type | HTTP 415 or custom error |
| `upload()` | Missing `employeeId` | HTTP 400 |
| `listByEmployee()` | Valid employee | HTTP 200, non-null list |
| `listByEmployee()` | Employee with no docs | HTTP 200, empty list |
| `download()` | Valid document ID | HTTP 200, correct `Content-Disposition` header |
| `download()` | Non-existent ID | HTTP 404 |
| `download()` | File missing on disk | HTTP 500 or custom error |

```java
@WebMvcTest(DocumentController.class)
class DocumentControllerTest {

    @MockBean
    DocumentService documentService;

    @Autowired
    MockMvc mockMvc;

    @Test
    void upload_validFile_returns201() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
            "file", "resume.pdf",
            MediaType.APPLICATION_PDF_VALUE, "content".getBytes());

        DocumentDTO dto = new DocumentDTO(1L, 10L, "RESUME", "resume.pdf");
        when(documentService.uploadDocument(any(), eq(10L), eq("RESUME"))).thenReturn(dto);

        mockMvc.perform(multipart("/api/documents/upload")
                .file(file)
                .param("employeeId", "10")
                .param("docType", "RESUME"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.docType").value("RESUME"));
    }
}
```

---

### 1.4 `AttendanceService` (Unit)

| Method | Scenario | Assert |
|---|---|---|
| `markAttendance()` | New record | Saved entity returned, repository `save()` called once |
| `markAttendance()` | Duplicate date/employee | Exception thrown |
| `getAttendanceById()` | Found | Correct DTO mapping |
| `getAttendanceById()` | Not found | `ResourceNotFoundException` thrown |
| `getAttendanceSummary()` | Valid range | Correct totals for present/absent/leave |

---

### 1.5 `DocumentService` (Unit)

| Method | Scenario | Assert |
|---|---|---|
| `uploadDocument()` | Valid file | File saved to disk, DB record created |
| `uploadDocument()` | IO failure | `IOException` propagated or wrapped |
| `listByEmployee()` | Records exist | List size matches repository result |
| `downloadDocument()` | File exists | `Resource` is readable |
| `downloadDocument()` | File missing | `MalformedURLException` or `FileNotFoundException` |

---

## 2. Automated Test Plan

### 2.1 Integration Tests

> Use `@SpringBootTest(webEnvironment = RANDOM_PORT)` + H2 in-memory DB or Testcontainers (PostgreSQL).

| Test Suite | Scope | Tools |
|---|---|---|
| `AttendanceIntegrationTest` | Full HTTP → DB round-trip | Spring Boot Test, RestAssured |
| `DocumentIntegrationTest` | Upload → store → download cycle | Spring Boot Test, MockMvc |
| `EmployeeIntegrationTest` | CRUD employee + cascade effects | Spring Boot Test |
| `DatabaseMigrationTest` | Schema integrity post-migration | Flyway/Liqu