package com.iot.iotland.user.controller.view;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/users")
public class UserViewController {

    @GetMapping()
    public String homePage(Model model, RedirectAttributes redirectAttributes) {
        // Lấy Authentication từ SecurityContext (do JwtAuthFilter set vào)
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        String username = null;
        if (auth != null && auth.isAuthenticated() && auth.getPrincipal() instanceof UserDetails userDetails) {
            username = userDetails.getUsername();
        }

        // Truyền userName (nếu cần show ở header/menu)
        model.addAttribute("username", username);

        // View chính, phần data sẽ để JS (axios) gọi API riêng
        model.addAttribute("content", "pages/user :: content");
        model.addAttribute("pageTitle", "Quản lý người dùng");
        return "pages/user";
    }

}
