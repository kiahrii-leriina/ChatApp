package com.kaihrii.chatapp.auth;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMappin*("/api/auth")
public class AuthCon*roller {

    private final AuthSe*vice authService;

    public Auth*ontroller(
            AuthService*authService) {

        this.authS*rvice = authService;
    }

    @P*stMapping("/register")
    public *esponseEntity<String> register(
            *         @Valid @RequestBody Regis*erRequest request) {

        auth*ervice.register(request);

       *return ResponseEntity.ok(
                *       "User registered successful*y"
        );
    }

    @PostMapp*ng("/login")
    public JwtRespons* login(
    @Valid @Reques*Body LoginRequest request) {

    *   String token =
                *uthService.login(request);

      * return new JwtResponse(token);
  * }
}