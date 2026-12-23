package com.project.hospitalmanagementsystem.security;

import com.project.hospitalmanagementsystem.entity.User;
import com.project.hospitalmanagementsystem.entity.type.RoleType;
import com.project.hospitalmanagementsystem.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.servlet.HandlerExceptionResolver;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class JwtAuthFilterTest {

    private UserRepository userRepository;
    private AuthUtil authUtil;
    private HandlerExceptionResolver handlerExceptionResolver;
    private JwtAuthFilter filter;

    @BeforeEach
    void setUp() {
        userRepository = mock(UserRepository.class);
        authUtil = mock(AuthUtil.class);
        handlerExceptionResolver = mock(HandlerExceptionResolver.class);
        filter = new JwtAuthFilter(userRepository, authUtil, handlerExceptionResolver);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void continuesChainWithoutAuthHeader() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/public/doctors");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = spy(new MockFilterChain());

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void continuesChainOnMalformedBearerPrefix() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/patients/profile");
        request.addHeader("Authorization", "Bearer");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = spy(new MockFilterChain());

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertNull(SecurityContextHolder.getContext().getAuthentication());
    }

    @Test
    void setsAuthenticationAndContinuesChainForValidToken() throws Exception {
        User user = User.builder()
                .id(7L)
                .username("alice")
                .password("encoded")
                .roles(Set.of(RoleType.PATIENT))
                .build();

        when(authUtil.getUserNameFromToken("valid-token")).thenReturn("alice");
        when(userRepository.findByUsername("alice")).thenReturn(Optional.of(user));

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/patients/profile");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = spy(new MockFilterChain());

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
        assertNotNull(SecurityContextHolder.getContext().getAuthentication());
        assertEquals(user, SecurityContextHolder.getContext().getAuthentication().getPrincipal());
    }

    @Test
    void continuesChainWhenAlreadyAuthenticated() throws Exception {
        User user = User.builder()
                .id(7L)
                .username("alice")
                .password("encoded")
                .roles(Set.of(RoleType.PATIENT))
                .build();
        SecurityContextHolder.getContext().setAuthentication(
                new org.springframework.security.authentication.UsernamePasswordAuthenticationToken(
                        user, null, user.getAuthorities()
                )
        );
        when(authUtil.getUserNameFromToken("valid-token")).thenReturn("alice");

        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/patients/profile");
        request.addHeader("Authorization", "Bearer valid-token");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = spy(new MockFilterChain());

        filter.doFilter(request, response, chain);

        verify(chain).doFilter(request, response);
    }
}
