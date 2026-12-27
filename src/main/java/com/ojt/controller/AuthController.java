package com.ojt.controller;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.ojt.dto.RegisterRequest;
import com.ojt.exception.EmailAlreadyExistsException;
import com.ojt.model.User;
import com.ojt.services.AuthService;
import com.ojt.services.PasswordResetService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {
	private final AuthService authService;
	private final AuthenticationManager authenticationManager;
	private final SecurityContextRepository securityContextRepository;
	private final PasswordResetService passwordResetService;

	@Value("${app.base-url:http://localhost:8080}")
	private String baseUrl;

	@GetMapping("/login")
	public String login(HttpServletRequest request, Model model) {
		var session = request.getSession(false);
		if (session != null) {
			Object restrictedMsg = session.getAttribute("LOGIN_ERROR_MESSAGE");
			if (restrictedMsg != null) {
				model.addAttribute("loginError", restrictedMsg.toString());
				session.removeAttribute("LOGIN_ERROR_MESSAGE");
			}
		}
		return "auth/login";
	}

	@GetMapping("/forgot-password")
	public String forgotPassword() {
		return "auth/forgot-password";
	}

	@PostMapping("/forgot-password")
	public String sendPasswordReset(@RequestParam String email, Model model) {
		passwordResetService.requestReset(email, baseUrl);
		model.addAttribute("message",
				"If an account exists for that email, we’ve sent a password reset link. Check your inbox.");
		return "auth/forgot-password";
	}

	@GetMapping("/reset-password")
	public String resetPasswordForm(@RequestParam(required = false) String token, Model model) {
		model.addAttribute("token", token == null ? "" : token);
		model.addAttribute("tokenValid", passwordResetService.isTokenValid(token));
		return "auth/reset-password";
	}

	@PostMapping("/reset-password")
	public String resetPassword(@RequestParam String token,
			@RequestParam String password,
			@RequestParam String confirmPassword,
			Model model,
			RedirectAttributes redirectAttributes) {
		model.addAttribute("token", token);
		model.addAttribute("tokenValid", passwordResetService.isTokenValid(token));
		if (!password.equals(confirmPassword)) {
			model.addAttribute("error", "Passwords do not match.");
			return "auth/reset-password";
		}
		if (password.length() < 8) {
			model.addAttribute("error", "Use at least 8 characters for your password.");
			return "auth/reset-password";
		}
		if (!passwordResetService.resetPassword(token, password)) {
			model.addAttribute("tokenValid", false);
			model.addAttribute("error", "This reset link is invalid or has expired. Request a new one.");
			return "auth/reset-password";
		}
		redirectAttributes.addFlashAttribute("passwordReset", true);
		return "redirect:/auth/login?reset";
	}

	@GetMapping("/register")
	public String register(Model model) {
		if (!model.containsAttribute("registerRequest")) {
			RegisterRequest req = new RegisterRequest();
			req.setRole(com.ojt.enums.UserRole.BUYER);
			model.addAttribute("registerRequest", req);
		}
		return "auth/register";
	}

	@PostMapping("/register")
	public String createAccount(@Valid @ModelAttribute RegisterRequest registerRequest, BindingResult result,
			HttpServletRequest request, HttpServletResponse response) {
		if (result.hasErrors())
			return "auth/register";
		try {
			User user = authService.register(registerRequest);
			Authentication authentication = authenticationManager.authenticate(UsernamePasswordAuthenticationToken
					.unauthenticated(user.getEmail(), registerRequest.getPassword()));
			SecurityContext context = SecurityContextHolder.createEmptyContext();
			context.setAuthentication(authentication);
			SecurityContextHolder.setContext(context);
			securityContextRepository.saveContext(context, request, response);
			if (user.getRole() == com.ojt.enums.UserRole.SELLER) {
				return "redirect:/seller/dashboard";
			}
			return "redirect:/buyer";
		} catch (EmailAlreadyExistsException ex) {
			result.rejectValue("email", "email.exists", ex.getMessage());
			return "auth/register";
		}
	}
}
