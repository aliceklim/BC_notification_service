package faang.school.notificationservice.controller;

import faang.school.notificationservice.config.SecurityConfig;
import faang.school.notificationservice.service.NotificationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(NotificationController.class)
@Import(SecurityConfig.class)
class NotificationSecurityTest {
    private static final UUID ALICE = new UUID(0L, 1L);
    private static final UUID BOB = new UUID(0L, 2L);
    private static final String ADDRESS = "/api/v1/notifications";

    @Autowired
    private MockMvc mvc;
    @MockBean
    private NotificationService service;
    @MockBean
    private JwtDecoder decoder;

    @Test
    void refusesRequestsWithoutToken() throws Exception {
        mvc.perform(get(ADDRESS).header("x-user-id", ALICE)).andExpect(status().isUnauthorized());
        mvc.perform(put(ADDRESS + "/read?lastSeenId=1")).andExpect(status().isUnauthorized());
        verifyNoInteractions(service);
    }

    @Test
    void takesUserFromToken() throws Exception {
        when(service.countUnread(ALICE)).thenReturn(3L);

        mvc.perform(get(ADDRESS + "/unread-count").header(HttpHeaders.AUTHORIZATION, token("default"))
                        .header("x-user-id", BOB).param("userId", BOB.toString()))
                .andExpect(status().isOk()).andExpect(content().json("{\"count\":3}"));
        mvc.perform(put(ADDRESS + "/read?lastSeenId=9").header(HttpHeaders.AUTHORIZATION, token("default")))
                .andExpect(status().isNoContent());

        verify(service).markRead(ALICE, 9);
    }

    @Test
    void refusesOtherServicesAndOtherAddresses() throws Exception {
        mvc.perform(get(ADDRESS).header(HttpHeaders.AUTHORIZATION, token("service")))
                .andExpect(status().isForbidden());
        mvc.perform(get(ADDRESS + "/1").header(HttpHeaders.AUTHORIZATION, token("default")))
                .andExpect(status().isForbidden());
        verifyNoInteractions(service);
    }

    private String token(String role) {
        when(decoder.decode("good")).thenReturn(Jwt.withTokenValue("good").header("alg", "RS256")
                .subject(ALICE.toString()).claim("realm_access", Map.of("roles", List.of(role))).build());
        return "Bearer good";
    }
}
