package com.chemiki.auth.auth;

import com.chemiki.auth.auth.dto.LoginRequest;
import com.chemiki.auth.auth.dto.LoginResponse;
import com.chemiki.auth.auth.dto.RefreshTokenRequest;
import com.chemiki.auth.config.JwtConfig;
import com.chemiki.auth.security.RefreshTokenService;
import com.chemiki.auth.security.jwt.JwtService;
import com.chemiki.auth.user.entity.User;
import com.chemiki.auth.user.repository.UserRepository;
import com.chemiki.auth.util.CookieUtils;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final RefreshTokenService refreshTokenService;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtConfig jwtConfig;
    private final CookieUtils cookieUtils;

    @PostMapping("/register")
    public ResponseEntity<LoginResponse> register(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        if (userRepository.existsByEmail(request.email())) {
            return ResponseEntity.badRequest().body(new LoginResponse("Email already exists", null, 0));
        }

        User user = User.builder()
                .fullname("New User") // later from request
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(null) // later: default USER role
                .build();

        userRepository.save(user);

        return generateTokensAndRespond(user, response);
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        User user = (User) authentication.getPrincipal();

        return generateTokensAndRespond(user, response);
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<LoginResponse> refreshToken(@Valid @RequestBody RefreshTokenRequest request,
                                                      HttpServletResponse response) {
        String refreshToken = request.refreshToken();
        String username = refreshTokenService.validateAndGetUsername(refreshToken);

        if (username == null) {
            return ResponseEntity.status(401).body(new LoginResponse("Invalid or expired refresh token", null, 0));
        }

        User user = userRepository.findByEmail(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Revoke old refresh token (single-use style)
        refreshTokenService.revokeToken(refreshToken);

        return generateTokensAndRespond(user, response);
    }

    @PostMapping("/logout")
    public ResponseEntity<String> logout() {
        // In stateless JWT: just clear cookies client-side
        // But we can add token revocation later
        return ResponseEntity.ok("Logout successful (clear cookies on client)");
    }
    // UPDATE this method signature
    private ResponseEntity<LoginResponse> generateTokensAndRespond(User user, HttpServletResponse response) {
        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = refreshTokenService.createRefreshToken(
                user.getEmail(),
                jwtConfig.getRefreshTokenExpiry()
        );

        cookieUtils.addAccessTokenCookie(response, accessToken);
        cookieUtils.addRefreshTokenCookie(response, refreshToken);

        return ResponseEntity.ok(new LoginResponse(
                "Login successful",
                accessToken,
                jwtConfig.getAccessTokenExpiry()
        ));}
}