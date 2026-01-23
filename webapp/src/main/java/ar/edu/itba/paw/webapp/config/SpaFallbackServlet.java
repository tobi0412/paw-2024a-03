package ar.edu.itba.paw.webapp.config;

import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintWriter;

public class SpaFallbackServlet extends HttpServlet {

    private static final String JSON_ERROR_ES = "{\"error\":\"El recurso solicitado no existe. Lamentamos los inconvenientes.\"}";
    private static final String JSON_ERROR_EN = "{\"error\":\"The requested resource does not exist. We apologize for the inconvenience.\"}";

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        if (req.getRequestURI().startsWith(req.getContextPath() + "/api/")) {
            sendJsonNotFound(req, resp);
            return;
        }
        resp.setContentType("text/html");
        try (InputStream in = this.getServletContext().getResourceAsStream("/app/index.html");
                OutputStream out = resp.getOutputStream()) {
            if (in == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            byte[] buffer = new byte[4096];
            int bytesRead;
            while ((bytesRead = in.read(buffer)) != -1) {
                out.write(buffer, 0, bytesRead);
            }
        }
    }

    /**
     * Sends a JSON 404 response for API routes with localized error message.
     */
    private void sendJsonNotFound(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
        resp.setContentType("application/json");
        resp.setCharacterEncoding("UTF-8");
        
        String jsonError = isSpanishPreferred(req) ? JSON_ERROR_ES : JSON_ERROR_EN;
        
        try (PrintWriter writer = resp.getWriter()) {
            writer.write(jsonError);
        }
    }

    /**
     * Checks if Spanish is the preferred language based on Accept-Language header.
     */
    private boolean isSpanishPreferred(HttpServletRequest req) {
        String acceptLanguage = req.getHeader("Accept-Language");
        if (acceptLanguage == null || acceptLanguage.isEmpty()) {
            return false;
        }
        
        // Parse Accept-Language header (e.g., "es-AR,es;q=0.9,en;q=0.8")
        String[] languages = acceptLanguage.split(",");
        for (String lang : languages) {
            String language = lang.trim().toLowerCase();
            // Remove quality value if present
            if (language.contains(";")) {
                language = language.split(";")[0].trim();
            }
            // Extract base language
            if (language.contains("-")) {
                language = language.split("-")[0];
            }
            
            if ("es".equals(language)) {
                return true;
            }
            if ("en".equals(language)) {
                return false;
            }
        }
        return false;
    }
}