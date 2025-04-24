package ch.usi.inf.bsc.sa4.lab02spring.controller;

import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.ChangePasswordDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.CreateUserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.controller.dto.UserDTO;
import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.model.WrongPasswordException;
import ch.usi.inf.bsc.sa4.lab02spring.service.UserService;
import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@AutoConfigureMockMvc(addFilters = false)
@DisplayName("The User controller")
class UserControllerTest {

    @MockBean
    private UserService userService;

    @MockBean
    private ch.usi.inf.bsc.sa4.lab02spring.service.StatisticService statisticService;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private static User user1, user2;

    @BeforeAll
    static void data() {
        user1 = new User("userid1", "Alan Turing", "alan@history.test", "hash1",
                UserType.STUDENT, new Statistics(0,0,0,0,0));
        user2 = new User("userid2", "Grace Hopper", "grace@history.test", "hash2",
                UserType.TEACHER, new Statistics(0,0,0,0,0));
    }

    @Test @DisplayName("returns 200 and the list of users for GET /users/all")
    void getUsers() throws Exception {
        given(userService.getAllUsers()).willReturn(List.of(user1, user2));

        mockMvc.perform(get("/users/all"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value("userid1"))
                .andExpect(jsonPath("$[1].id").value("userid2"));
    }

    @Test @DisplayName("returns 200 and an empty array when no users exist")
    void getUsersEmpty() throws Exception {
        given(userService.getAllUsers()).willReturn(List.of());

        mockMvc.perform(get("/users/all"))
                .andExpect(status().isOk())
                .andExpect(content().json("[]"));
    }

    private static Stream<Arguments> existingUsersProvider() {
        return Stream.of(
                Arguments.arguments("userid1", user1),
                Arguments.arguments("userid2", user2)
        );
    }

    @ParameterizedTest(name = "returns 200 for existing user id {0}")
    @MethodSource("existingUsersProvider")
    void getByIdReturns200(String id, User expected) throws Exception {
        given(userService.getById(id)).willReturn(Optional.of(expected));

        mockMvc.perform(get("/users/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(expected.getId()))
                .andExpect(jsonPath("$.name").value(expected.getName()));
    }

    @Test @DisplayName("returns 404 when the user does not exist")
    void getByIdReturns404() throws Exception {
        given(userService.getById("does-not-exist")).willReturn(Optional.empty());

        mockMvc.perform(get("/users/does-not-exist"))
                .andExpect(status().isNotFound());
    }

    @Nested @DisplayName("after creating a new user")
    class AfterCreatingANewUser {

        private User created;
        private UserDTO response;

        @BeforeEach
        void create() throws Exception {
            CreateUserDTO request = new CreateUserDTO(
                    "Charles Babbage", "charles@history.test", "babbage-pw",
                    UserType.STUDENT, new Statistics(0,0,0,0,0)
            );
            created = new User(
                    "userid3", request.name(), request.email(),
                    PasswordHashingUtils.hashPassword(request.password()),
                    request.UserType(), request.stats()
            );

            given(userService.createUser(any(CreateUserDTO.class)))
                    .willReturn(created);

            MvcResult res = mockMvc.perform(post("/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(request)))
                    .andExpect(status().isOk())
                    .andReturn();

            response = objectMapper.readValue(
                    res.getResponse().getContentAsString(), UserDTO.class);
        }

        @Test @DisplayName("delegates to the service layer")
        void serviceLayerIsCalled() {
            verify(userService).createUser(any(CreateUserDTO.class));
        }

        @Test @DisplayName("payload matches the newly created user")
        void payloadIsCorrect() {
            assertAll(
                    () -> assertEquals(created.getId(),   response.id()),
                    () -> assertEquals(created.getName(), response.name()),
                    () -> assertEquals(created.getEmail(),response.email())
            );
        }

        @Test @DisplayName("GET /users/{id} returns the newly created user")
        void getNewUserById() throws Exception {
            given(userService.getById(created.getId())).willReturn(Optional.of(created));

            mockMvc.perform(get("/users/" + created.getId()))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(created.getId()))
                    .andExpect(jsonPath("$.name").value(created.getName()));
        }
    }

    @Test @DisplayName("POST /users/changePassword returns 200 on success")
    void changePasswordSuccess() throws Exception {
        ChangePasswordDTO cp = new ChangePasswordDTO("userid1","old","new");
        User updated = new User("userid1","Name","email","hash",UserType.STUDENT,new Statistics(0,0,0,0,0));
        given(userService.changePassword("userid1","old","new")).willReturn(Optional.of(updated));

        mockMvc.perform(post("/users/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cp)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("userid1"));
    }

    @Test @DisplayName("POST /users/changePassword returns 404 when user not found")
    void changePasswordNotFound() throws Exception {
        ChangePasswordDTO cp = new ChangePasswordDTO("no","old","new");
        given(userService.changePassword(any(),any(),any())).willReturn(Optional.empty());

        mockMvc.perform(post("/users/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cp)))
                .andExpect(status().isNotFound());
    }

    @Test @DisplayName("POST /users/changePassword returns 500 on wrong old password")
    void changePasswordWrongOld() throws Exception {
        ChangePasswordDTO cp = new ChangePasswordDTO("userid1","wrong","new");
        given(userService.changePassword(any(),any(),any()))
                .willThrow(new WrongPasswordException("bad"));

        mockMvc.perform(post("/users/changePassword")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(cp)))
                .andExpect(status().isUnauthorized());
    }

    @Test @DisplayName("GET /users/search returns matching users")
    void searchUsersEndpoint() throws Exception {
        given(userService.searchUsers("Alan")).willReturn(List.of(user1));

        mockMvc.perform(get("/users/search").param("query","Alan"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value("userid1"));
    }
}