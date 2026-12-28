package com.petportal.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.petportal.config.SecurityConfig;
import com.petportal.dto.PageResponse;
import com.petportal.dto.UserDtos.CreateUserRequest;
import com.petportal.dto.UserDtos.UserResponse;
import com.petportal.model.Role;
import com.petportal.security.JwtAuthenticationFilter;
import com.petportal.security.JwtService;
import com.petportal.security.WithAppUser;
import com.petportal.service.UserService;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(UserController.class)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class})
@ActiveProfiles("test")
class UserControllerWebMvcTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtService jwtService;

    @Test
    @WithAppUser(id = 2, role = Role.SHELTER_STAFF)
    void nonAdminListUsersReturns403() throws Exception {
        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isForbidden());
    }

    @Test
    @WithAppUser(id = 1, role = Role.ADMIN)
    void adminListAndCreateUsersSucceed() throws Exception {
        UserResponse user = new UserResponse(9L, "staff@petportal.local", "Staff User", Role.SHELTER_STAFF, null, 1L);
        when(userService.search(any(), any()))
                .thenReturn(new PageResponse<>(List.of(user), 0, 20, 1L, 1));
        when(userService.create(any(CreateUserRequest.class))).thenReturn(user);

        mockMvc.perform(get("/api/v1/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].email").value("staff@petportal.local"))
                .andExpect(jsonPath("$.page").value(0));

        mockMvc.perform(post("/api/v1/users")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"staff@petportal.local","fullName":"Staff User","role":"SHELTER_STAFF","shelterId":1}
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "/api/v1/users/9"));
    }
}
