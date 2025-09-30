package com.example.bankcards.controller;


import com.example.bankcards.config.SecurityConfig;
import com.example.bankcards.dto.user.UserResponse;
import com.example.bankcards.security.JwtFilter;
import com.example.bankcards.service.UserService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.util.List;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = UserController.class,
        excludeFilters = {
                @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = JwtFilter.class),
                @Filter(type = FilterType.ASSIGNABLE_TYPE, classes = SecurityConfig.class)
        }
)
@AutoConfigureMockMvc(addFilters = false)
class UserControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    UserService userService;

    @Test
    void getAllUsers_returnsOk() throws Exception {
        var page = new PageImpl<>(
                List.of(new UserResponse(1L, "John", "Bird", "johnbird", true, "USER"))
        );

        Mockito.when(userService.getAllUsers(0, 30, null, null, null)).thenReturn(page);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/users")
                        .param("page", "0")
                        .param("size", "30")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1L))
                .andExpect(jsonPath("$.content[0].name").value("John"))
                .andExpect(jsonPath("$.content[0].surname").value("Bird"));
    }

    @Test
    void getUser_returnsOk() throws Exception {
        UserResponse userResponse = new UserResponse(1L, "John", "Bird", "johnbird", true, "USER");

        Mockito.when(userService.getUserById(1L)).thenReturn(userResponse);

        mockMvc.perform(MockMvcRequestBuilders.get("/api/users/{id}", 1L)
                        .param("userId", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1L))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.surname").value("Bird"));
    }

    @Test
    void updateUser_returnsOk() throws Exception {
        long userId = 1L;
        String requestJson = """
        {
          "name": "John",
          "surname": "Bird",
          "username": "johnbird",
          "active": true,
          "role": "USER"
        }
        """;

        UserResponse updatedUser = new UserResponse(userId, "John", "Bird", "johnbird", true, "USER");

        Mockito.when(userService.updateUser(Mockito.eq(userId), Mockito.any()))
                .thenReturn(updatedUser);

        mockMvc.perform(MockMvcRequestBuilders.put("/api/users/{id}", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestJson)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.surname").value("Bird"));
    }

    @Test
    void blockUser_returnsOk() throws Exception {
        long userId = 1L;
        UserResponse blocked = new UserResponse(userId, "John", "Bird", "johnbird", false, "USER");

        Mockito.when(userService.blockUserById(userId)).thenReturn(blocked);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/users/block/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.active").value(false))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.surname").value("Bird"));

    }

    @Test
    void activateUser_returnsOk() throws Exception {
        long userId = 1L;
        UserResponse activated = new UserResponse(userId, "John", "Bird", "johnbird", true, "USER");

        Mockito.when(userService.activateUserById(userId)).thenReturn(activated);

        mockMvc.perform(MockMvcRequestBuilders.post("/api/users/activate/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId))
                .andExpect(jsonPath("$.active").value(true))
                .andExpect(jsonPath("$.name").value("John"))
                .andExpect(jsonPath("$.surname").value("Bird"));

    }

    @Test
    void deleteUser_returnsNoContent() throws Exception {
        long userId = 1L;

        Mockito.doNothing().when(userService).deleteUserById(userId);

        mockMvc.perform(MockMvcRequestBuilders.delete("/api/users/delete/{userId}", userId)
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isNoContent());
    }

}