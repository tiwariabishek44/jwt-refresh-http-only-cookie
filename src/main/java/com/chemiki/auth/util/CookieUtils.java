package com.chemiki.auth.util;

import com.chemiki.auth.config.CookieConfig;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class CookieUtils {

    public void addRefreshTokenCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(CookieConfig.REFRESH_TOKEN_COOKIE, token)
                .httpOnly(CookieConfig.HTTP_ONLY)
                .secure(CookieConfig.SECURE)  // set false in local dev if no HTTPS
                .path(CookieConfig.PATH)
                .maxAge(Duration.ofDays(7))
                .sameSite(CookieConfig.SAME_SITE)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void addAccessTokenCookie(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from(CookieConfig.ACCESS_TOKEN_COOKIE, token)
                .httpOnly(false)  // access token in JS sometimes needed (or send in body)
                .secure(CookieConfig.SECURE)
                .path(CookieConfig.PATH)
                .maxAge(Duration.ofMinutes(15))
                .sameSite(CookieConfig.SAME_SITE)
                .build();

        response.addHeader("Set-Cookie", cookie.toString());
    }

    public void clearCookies(HttpServletResponse response) {
        ResponseCookie refresh = ResponseCookie.from(CookieConfig.REFRESH_TOKEN_COOKIE, "")
                .maxAge(0).path(CookieConfig.PATH).build();
        ResponseCookie access = ResponseCookie.from(CookieConfig.ACCESS_TOKEN_COOKIE, "")
                .maxAge(0).path(CookieConfig.PATH).build();

        response.addHeader("Set-Cookie", refresh.toString());
        response.addHeader("Set-Cookie", access.toString());
    }

    public Cookie[] getCookies(jakarta.servlet.http.HttpServletRequest request) {
        return request.getCookies();
    }
}