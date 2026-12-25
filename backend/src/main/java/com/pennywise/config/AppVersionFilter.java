package com.pennywise.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class AppVersionFilter extends OncePerRequestFilter {

    private final String minVersion;

    public AppVersionFilter(@Value("${pennywise.min-app-version:0.1.0}") String minVersion) {
        this.minVersion = minVersion;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String clientVersion = request.getHeader("X-App-Version");
        if (clientVersion != null && !clientVersion.isBlank() && compareSemver(clientVersion, minVersion) < 0) {
            response.setStatus(HttpStatus.UPGRADE_REQUIRED.value());
            response.setContentType("application/problem+json");
            response.getWriter().write("{\"title\":\"Update Required\",\"status\":426,\"detail\":\"Please update PennyWise to version " + minVersion + " or newer.\"}");
            return;
        }
        filterChain.doFilter(request, response);
    }

    private int compareSemver(String a, String b) {
        String[] pa = a.split("\\.");
        String[] pb = b.split("\\.");
        for (int i = 0; i < Math.max(pa.length, pb.length); i++) {
            int va = i < pa.length ? parseIntSafe(pa[i]) : 0;
            int vb = i < pb.length ? parseIntSafe(pb[i]) : 0;
            if (va != vb) return Integer.compare(va, vb);
        }
        return 0;
    }

    private int parseIntSafe(String s) {
        try {
            return Integer.parseInt(s.replaceAll("[^0-9]", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
