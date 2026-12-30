package com.example.studentapp.controller;

import com.example.studentapp.dto.StudentResponse;
import com.example.studentapp.exception.StudentNotFoundException;
import com.example.studentapp.service.StudentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;   // Boot 3.4+. On Boot 3.3 or older use @MockBean
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Task 4 (web layer): only the controller and its advice are loaded; the service is a mock. */
@WebMvcTest(StudentController.class)
class StudentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private StudentService service;

    @Test
    void getById_existing_returns200AndJson() throws Exception {
        when(service.findById(1L)).thenReturn(new StudentResponse(1L, "Asha", 82, "A", true));

        mockMvc.perform(get("/api/students/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Asha"))
                .andExpect(jsonPath("$.grade").value("A"));
    }

    @Test
    void getById_missing_returns404WithErrorBody() throws Exception {
        when(service.findById(99L)).thenThrow(new StudentNotFoundException(99L));

        mockMvc.perform(get("/api/students/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("Student not found: 99"));
    }

    @Test
    void list_returnsArray() throws Exception {
        when(service.findAll()).thenReturn(List.of(
                new StudentResponse(1L, "Asha", 82, "A", true),
                new StudentResponse(2L, "Ravi", 40, "F", false)));

        mockMvc.perform(get("/api/students"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void create_valid_returns201() throws Exception {
        when(service.create(org.mockito.ArgumentMatchers.any()))
                .thenReturn(new StudentResponse(7L, "Meena", 75, "A", true));

        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"Meena","marks":75}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7));
    }

    @Test
    void create_invalid_returns400AndNeverCallsService() throws Exception {
        mockMvc.perform(post("/api/students")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"name":"  ","marks":150}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fields.name").exists())
                .andExpect(jsonPath("$.fields.marks").exists());

        verifyNoInteractions(service);
    }

    @Test
    void delete_existing_returns204() throws Exception {
        mockMvc.perform(delete("/api/students/1"))
                .andExpect(status().isNoContent());
    }
}
