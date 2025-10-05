package com.zrent.authentication.Configuration;
import java.io.IOException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.zrent.authentication.Model.User;
import com.zrent.authentication.Principle.UserPrinciple;
import com.zrent.authentication.Services.JWTService;
import com.zrent.authentication.repository.UserRepository;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JWTAuthenticationFilter extends OncePerRequestFilter {

    private final JWTService jwtService;
    private final UserRepository userDetailsService;

    public JWTAuthenticationFilter(JWTService jwtService, UserRepository userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
        HttpServletResponse response,
        FilterChain filterChain) throws CustomError, ServletException, IOException {
        String jwt = request.getHeader("Authentication");
        
        if (jwt == null || jwt.isEmpty()) {
            filterChain.doFilter(request, response);
            return;
        }
        if (jwt.startsWith("Bearer ")) {
            jwt = jwt.substring(7);
        }
        final String username = (String)jwtService.decodeJWT(jwt).get("email");
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            User userDetails = this.userDetailsService.findByEmail(username);
            UserPrinciple userPrinciple = new UserPrinciple(userDetails);
            if (jwtService.verifyToken(jwt)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userPrinciple.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }

        filterChain.doFilter(request, response);
    }
}
