package com.filemanager.pro.web;

import com.filemanager.pro.Result;
import com.filemanager.pro.security.UserContext;
import com.filemanager.pro.service.AuthService;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotBlank;
import java.util.Map;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody LoginRequest request) {
        return Result.ok(authService.login(request.username(), request.password()));
    }

    @GetMapping("/me")
    public Result<Map<String, Object>> me(HttpServletRequest request) {
        return Result.ok(authService.profile(UserContext.get(request).id()));
    }

    public static class LoginRequest {
        @NotBlank
        private String username;
        @NotBlank
        private String password;
        private String captcha;
        private Boolean remember;

        public String username() {
            return username;
        }

        public String password() {
            return password;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getCaptcha() {
            return captcha;
        }

        public void setCaptcha(String captcha) {
            this.captcha = captcha;
        }

        public Boolean getRemember() {
            return remember;
        }

        public void setRemember(Boolean remember) {
            this.remember = remember;
        }
    }
}
