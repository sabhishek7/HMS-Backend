package com.abhishek.hospitalManagement.auth;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import java.io.IOException;

@Component
@RequiredArgsConstructor
// OncePerRequestFilter = runs exactly once per request
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,   // incoming request
            @NonNull HttpServletResponse response, // outgoing response
            @NonNull FilterChain filterChain       // next filter in chain
    ) throws ServletException, IOException {

        // Step 1: Read Authorization header
        final String authHeader = request.getHeader("Authorization");
        // authHeader looks like: "Bearer eyJhbGci..."

        // Step 2: If no token → skip this filter
        // (login endpoint has no token — that's fine)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response); // pass to next filter
            return;
        }

        // Step 3: Extract token (remove "Bearer " prefix)
        final String jwt = authHeader.substring(7);

        // Step 4: Extract username from token
        final String username = jwtService.extractUsername(jwt);

        // Step 5: If username found AND no auth set yet
        if (username != null &&
            SecurityContextHolder.getContext().getAuthentication() == null) {

            // Load user from DB
            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(username);

            // Step 6: Validate token
            if (jwtService.isTokenValid(jwt, userDetails)) {

                // Step 7: Tell Spring "this user is authenticated"
                UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities() // ROLE_ADMIN etc
                    );
                authToken.setDetails(
                    new WebAuthenticationDetailsSource().buildDetails(request)
                );
                // Save authentication to current request context
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        // Step 8: Continue to next filter → eventually reaches controller
        filterChain.doFilter(request, response);
    }
}