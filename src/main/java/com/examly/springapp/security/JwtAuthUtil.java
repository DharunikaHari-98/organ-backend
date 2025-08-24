package com.examly.springapp.security;

import com.examly.springapp.config.JwtService;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;

@Component
public class JwtAuthUtil {

    private final JwtService jwt;

    public JwtAuthUtil(JwtService jwt) {
        this.jwt = jwt;
    }

    public static final String ROLE_ADMIN    = "ADMIN";
    public static final String ROLE_HOSPITAL = "HOSPITAL";

    public String getRole(HttpServletRequest req) {
        Claims c = claims(req);
        return c == null ? null : String.valueOf(c.get("role"));
    }

    public Long getHospitalId(HttpServletRequest req) {
        Claims c = claims(req);
        if (c == null) return null;
        Object v = c.get("hospitalId");
        if (v == null) return null;
        if (v instanceof Number n) return n.longValue();
        try { return Long.valueOf(String.valueOf(v)); } catch (Exception e) { return null; }
    }

    public boolean isAdmin(HttpServletRequest req) {
        return ROLE_ADMIN.equals(getRole(req));
    }

    public boolean isHospital(HttpServletRequest req) {
        return ROLE_HOSPITAL.equals(getRole(req));
    }

    private Claims claims(HttpServletRequest req) {
        try {
            String h = req.getHeader("Authorization");
            if (h == null || !h.startsWith("Bearer ")) return null;
            String token = h.substring(7);
            Jws<Claims> jws = jwt.parseToken(token);
            return jws.getBody();
        } catch (Exception e) {
            return null;
        }
    }
}
