package web.minda.project.security;

import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import web.minda.project.service.ApiErrorResponse;
import web.minda.project.service.DateTimeService;


@Component
public class JwtAuthenticationEntryPoint implements AuthenticationEntryPoint {

    @Autowired
    private DateTimeService dateTimeServiceObject;

    @Override
    public void commence(HttpServletRequest request,
                         HttpServletResponse response,
                         AuthenticationException ex) throws IOException {

        boolean isApiCall =
                "XMLHttpRequest".equalsIgnoreCase(request.getHeader("X-Requested-With"))
             || (request.getHeader("Accept") != null
                 && request.getHeader("Accept").contains("application/json"));


        ObjectMapper objectMapper = new ObjectMapper();

        if (isApiCall) {
            ApiErrorResponse error = new ApiErrorResponse();
            error.setTimestamp(dateTimeServiceObject.getCurrentDate());
            error.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            error.setError("UNAUTHORIZED");
            error.setMessage("Session expired. Please login again.");
            error.setPath(request.getRequestURI());

            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(objectMapper.writeValueAsString(error));
        } else {
            // ✅ Browser navigation
            response.sendRedirect("/WebApplication/unauthorizeaccess");
        }
    }
}

