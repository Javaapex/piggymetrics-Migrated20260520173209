package com.piggymetrics.account.service.security;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.client.OAuth2ClientContext;
import org.springframework.security.oauth2.client.OAuth2RestOperations;
import org.springframework.security.oauth2.common.DefaultOAuth2AccessToken;
import org.springframework.security.oauth2.common.OAuth2AccessToken;
import org.springframework.security.oauth2.common.exceptions.InvalidTokenException;
import org.springframework.security.oauth2.provider.OAuth2Authentication;
import org.springframework.security.oauth2.provider.OAuth2Request;
import org.springframework.boot.autoconfigure.security.oauth2.resource.AuthoritiesExtractor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class CustomUserInfoTokenServicesTest {

    private static final String USER_INFO_URL = "http://auth-service/uaa/user";
    private static final String CLIENT_ID = "test-client";

    @Mock
    private OAuth2RestOperations restTemplate;

    @Mock
    private OAuth2ClientContext oAuth2ClientContext;

    @Mock
    private AuthoritiesExtractor authoritiesExtractor;

    private CustomUserInfoTokenServices tokenServices;

    @BeforeEach
    void setUp() {
        tokenServices = new CustomUserInfoTokenServices(USER_INFO_URL, CLIENT_ID);
        tokenServices.setRestTemplate(restTemplate);
    }

    private Map<String, Object> buildValidUserMap(String username) {
        Map<String, Object> map = new HashMap<>();
        map.put("username", username);
        Map<String, Object> oauth2Request = new HashMap<>();
        oauth2Request.put("clientId", CLIENT_ID);
        oauth2Request.put("scope", Arrays.asList("read", "write"));
        map.put("oauth2Request", oauth2Request);
        return map;
    }

    private Map<String, Object> buildValidUserMapWithScope(String username, Collection<String> scope) {
        Map<String, Object> map = new HashMap<>();
        map.put("username", username);
        Map<String, Object> oauth2Request = new HashMap<>();
        oauth2Request.put("clientId", CLIENT_ID);
        if (scope != null) {
            oauth2Request.put("scope", scope);
        }
        map.put("oauth2Request", oauth2Request);
        return map;
    }

    // ---- loadAuthentication tests ----

    @Test
    void loadAuthentication_validToken_returnsOAuth2Authentication() {
        String accessToken = "valid-token";
        Map<String, Object> userMap = buildValidUserMap("john");

        when(restTemplate.getOAuth2ClientContext()).thenReturn(oAuth2ClientContext);
        when(oAuth2ClientContext.getAccessToken()).thenReturn(null);
        when(restTemplate.getForEntity(eq(USER_INFO_URL), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(userMap));
        when(authoritiesExtractor.extractAuthorities(any())).thenReturn(Collections.emptyList());

        tokenServices.setAuthoritiesExtractor(authoritiesExtractor);

        OAuth2Authentication auth = tokenServices.loadAuthentication(accessToken);

        assertNotNull(auth);
        assertNotNull(auth.getUserAuthentication());
        assertEquals("john", auth.getUserAuthentication().getPrincipal());
    }

    @Test
    void loadAuthentication_errorInMap_throwsInvalidTokenException() {
        String accessToken = "bad-token";
        Map<String, Object> errorMap = new HashMap<>();
        errorMap.put("error", "invalid_token");

        when(restTemplate.getOAuth2ClientContext()).thenReturn(oAuth2ClientContext);
        when(oAuth2ClientContext.getAccessToken()).thenReturn(null);
        when(restTemplate.getForEntity(eq(USER_INFO_URL), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(errorMap));

        assertThrows(InvalidTokenException.class, () -> tokenServices.loadAuthentication(accessToken));
    }

    @Test
    void loadAuthentication_restTemplateThrowsException_throwsInvalidTokenException() {
        String accessToken = "exception-token";

        when(restTemplate.getOAuth2ClientContext()).thenReturn(oAuth2ClientContext);
        when(oAuth2ClientContext.getAccessToken()).thenReturn(null);
        when(restTemplate.getForEntity(eq(USER_INFO_URL), eq(Map.class)))
                .thenThrow(new RuntimeException("Connection refused"));

        assertThrows(InvalidTokenException.class, () -> tokenServices.loadAuthentication(accessToken));
    }

    @Test
    void loadAuthentication_existingTokenMatchesAccessToken_doesNotReplaceToken() {
        String accessToken = "existing-token";
        DefaultOAuth2AccessToken existingToken = new DefaultOAuth2AccessToken(accessToken);
        Map<String, Object> userMap = buildValidUserMap("alice");

        when(restTemplate.getOAuth2ClientContext()).thenReturn(oAuth2ClientContext);
        when(oAuth2ClientContext.getAccessToken()).thenReturn(existingToken);
        when(restTemplate.getForEntity(eq(USER_INFO_URL), eq(Map.class)))
                .thenReturn(ResponseEntity.ok(userMap));
        when(authoritiesExtractor.extractAuthorities(any())).thenReturn(Collections.emptyList());