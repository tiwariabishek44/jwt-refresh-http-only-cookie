package com.chemiki.auth.config;

import org.springframework.context.annotation.Configuration;

@Configuration
public class CookieConfig {

    public static final String REFRESH_TOKEN_COOKIE = "refresh_token";
    public static final String ACCESS_TOKEN_COOKIE = "access_token";

    public static final int COOKIE_MAX_AGE_7_DAYS = 7 * 24 * 60 * 60;
    public static final boolean HTTP_ONLY = true;
    public static final boolean SECURE = true; // false only in local dev if HTTPS not set
    public static final String SAME_SITE = "Strict";
    public static final String PATH = "/";
}