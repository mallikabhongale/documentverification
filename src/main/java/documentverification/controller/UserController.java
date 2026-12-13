
package documentverification.controller;

import documentverification.model.User;
import documentverification.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

@Controller
public class UserController {

    private final UserRepository userRepository;

    private final BCryptPasswordEncoder passwordEncoder =
            new BCryptPasswordEncoder();

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String fullName,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String password) {

        if (userRepository.existsByEmail(email)) {
            return "redirect:/register.html?error=email";
        }

        User user = new User();
        user.setFullName(fullName);
        user.setEmail(email);
        user.setPhone(phone);
        user.setPasswordHash(passwordEncoder.encode(password));

        userRepository.save(user);

        return "redirect:/login.html?registered=true";
    }

    @PostMapping("/login")
    public String login(
            @RequestParam String email,
            @RequestParam String password,
            HttpSession session) {

        User user = userRepository.findByEmail(email).orElse(null);

        if (user != null &&
                passwordEncoder.matches(password, user.getPasswordHash())) {

            session.setAttribute("userId", user.getUserId());
            session.setAttribute("userName", user.getFullName());

            return "redirect:/dashboard.html";
        }

        return "redirect:/login.html?error=invalid";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login.html";
    }

    @PostMapping("/change-password")
    public String changePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session) {

        Integer userId = (Integer) session.getAttribute("userId");

        if (userId == null) {
            return "redirect:/login.html";
        }

        User user = userRepository.findById(userId).orElse(null);

        if (user == null ||
                !passwordEncoder.matches(
                        currentPassword, user.getPasswordHash())) {
            return "redirect:/change-password.html?error=current";
        }

        if (newPassword.length() < 8) {
            return "redirect:/change-password.html?error=length";
        }

        if (!newPassword.equals(confirmPassword)) {
            return "redirect:/change-password.html?error=match";
        }

        user.setPasswordHash(passwordEncoder.encode(newPassword));
        userRepository.save(user);

        return "redirect:/dashboard.html?passwordChanged=true";
    }
}
