package com.ai.copywriting.controller;

import com.ai.copywriting.dto.LoginRequest;
import com.ai.copywriting.dto.Result;
import com.ai.copywriting.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService authService;

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Validated @RequestBody LoginRequest request) {
        Map<String, Object> result = authService.login(request.getCode(), request.getNickname(), request.getAvatar());
        return Result.success(result);
    }
}
