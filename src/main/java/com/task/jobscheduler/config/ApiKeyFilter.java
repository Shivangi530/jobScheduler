package com.task.jobscheduler.config;

import java.io.IOException;
import java.lang.foreign.Linker.Option;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.filter.OncePerRequestFilter;

import com.task.jobscheduler.dao.UserRepository;
import com.task.jobscheduler.pojo.UserPojo;
import com.task.jobscheduler.security.UserContext;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApiKeyFilter extends OncePerRequestFilter {

    @Autowired
    private UserRepository userRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String apiKey = request.getHeader("X-API-KEY");
        if (apiKey == null || !userRepository.findByApiKey(apiKey).isPresent()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        Optional<UserPojo> userOpt = userRepository.findByApiKey(apiKey);
        if(userOpt.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }
        UserContext.set(userOpt.get().getId());
        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
    
}
