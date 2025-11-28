package com.iot.iotland.auth.controller.view;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.iot.iotland.auth.dto.request.LoginRequestDto;
import com.iot.iotland.auth.dto.response.AuthResult;
import com.iot.iotland.auth.dto.response.LoginResponseDto;
import com.iot.iotland.auth.dto.response.UserAuthResponseDto;
import com.iot.iotland.auth.service.AuthService;
import com.iot.iotland.auth.service.UserAuthService;
import com.iot.iotland.common.enums.ErrorCode;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class AuthPageController {

    private final AuthService authService;
    private final UserAuthService userAuthService;

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @PostMapping("/login")
    public String handleLogin(@RequestParam String username,
                              @RequestParam String password,
                              HttpServletResponse response,
                              RedirectAttributes redirectAttributes,
                              Model model) {

        LoginRequestDto req = new LoginRequestDto();
        req.setUsername(username);
        req.setPassword(password);

        var loginResponse = authService.login(req);
        if (loginResponse.getStatusCode().is2xxSuccessful() && loginResponse.getBody() != null) {
            AuthResult body = (AuthResult) loginResponse.getBody();
            LoginResponseDto token = body.getToken();
            UserAuthResponseDto user = body.getUser();

            // Kiểm tra roleId an toàn với null
//            if (!Objects.equals(user.getRoleId(), 1)) {
//                redirectAttributes.addFlashAttribute("error", "Bạn không có quyền truy cập trang này");
//                return "redirect:/login";
//            }

            log.info("✅ Logged in user: {}", user);

            // Tạo cookie accessToken
            ResponseCookie accessCookie = ResponseCookie.from("accessToken", token.getAccessToken())
                    .httpOnly(true)
                    .path("/")
                    .maxAge(7 * 24 * 60 * 60)
                    .secure(false)
                    .sameSite("Lax")
                    .build();

            if (token.getRefreshToken() != null) {
                ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", token.getRefreshToken())
                        .httpOnly(true)
                        .path("/")
                        .maxAge(7 * 24 * 60 * 60)
                        .secure(false)
                        .sameSite("Lax")
                        .build();
                response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());
            }

            response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());

            redirectAttributes.addFlashAttribute("success", "Đăng nhập thành công, xin chào " + user.getUsername());
            redirectAttributes.addFlashAttribute("user", user);
            return "redirect:/home";

        } else {
            if (loginResponse.getStatusCode().equals(HttpStatus.LOCKED)) {
                model.addAttribute("error", ErrorCode.ACCOUNT_BANNED.getMessage());
                return "auth/login";
            }
            model.addAttribute("error", ErrorCode.INVALID_CREDENTIALS.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/")
    public String indexPage() {
        return "redirect:/home";
    }

    @GetMapping("/home")
    public String homePage(HttpServletRequest request,
                           Model model,
                           RedirectAttributes redirectAttributes) {
        // Get accessToken from Cookie
        String accessToken = null;
        if (request.getCookies() != null) {
            for (var c : request.getCookies()) {
                if ("accessToken".equals(c.getName())) {
                    accessToken = c.getValue();
                }
            }
        }

        if (accessToken == null) {
            redirectAttributes.addFlashAttribute("error", "Vui lòng đăng nhập để sử dụng");
            return "redirect:/login";
        }

        // Extract token to get Username
        String username = authService.getUsernameFromAccessToken(accessToken);
        var user = userAuthService.findUserByUserName(username);

        model.addAttribute("user", user);
        model.addAttribute("content", "pages/home :: content");
        return "pages/home";
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request,
                         HttpServletResponse response,
                         RedirectAttributes redirectAttributes) {

        try {
            // Delete accessToken
            ResponseCookie accessCookie = ResponseCookie.from("accessToken", "")
                    .httpOnly(true)
                    .path("/")
                    .maxAge(0)
                    .secure(false)
                    .sameSite("Lax")
                    .build();

            // Delete Refresh token
            ResponseCookie refreshCookie = ResponseCookie.from("refreshToken", "")
                    .httpOnly(true)
                    .path("/")
                    .maxAge(0)
                    .secure(false)
                    .sameSite("Lax")
                    .build();

            // return ""
            response.addHeader(HttpHeaders.SET_COOKIE, accessCookie.toString());
            response.addHeader(HttpHeaders.SET_COOKIE, refreshCookie.toString());

            // Invalidate session
            HttpSession session = request.getSession(false);
            if (session != null) {
                session.invalidate();
                log.info("✅ Session invalidated");
            }

            redirectAttributes.addFlashAttribute("success", ErrorCode.LOGOUT_SUCCESS.getMessage());

        } catch (Exception e) {
            log.error("❌ Logout error: {}", e.getMessage(), e);
            redirectAttributes.addFlashAttribute("error", ErrorCode.SERVER_ERROR.getMessage());
        }

        return "redirect:/login";
    }

    @GetMapping("/403")
    public String forbiddenPage() {
        return "auth/403";
    }

    @GetMapping("/only-desktop")
    public String onlyDesktop() {
        return "auth/only-desktop";
    }
}