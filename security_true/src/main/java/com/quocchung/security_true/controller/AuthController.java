package com.quocchung.security_true.controller;

import com.quocchung.security_true.config.JwtProvider;
import com.quocchung.security_true.dto.DataResponse;
import com.quocchung.security_true.repository.UserRepository;
import com.quocchung.security_true.entity.User;
import com.quocchung.security_true.utils.CustomUserDetails;
import java.util.Map;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

  private final UserRepository userRepository;
  private final JwtProvider jwtProvider;
  private final PasswordEncoder passwordEncoder;



  @GetMapping("/me")
  public ResponseEntity<?> getUserInfo(Authentication authentication) {
    if (authentication == null || !(authentication.getPrincipal() instanceof CustomUserDetails)) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Không xác thực");
    }
    CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
    return ResponseEntity.ok(userDetails.getUser());
  }



  @PostMapping("/register")
  public DataResponse register(@RequestBody User user) {
    Optional<User> existingUser = userRepository.findByEmail(user.getEmail());
    if (existingUser.isPresent()) {
      DataResponse dataResponse = new DataResponse(null, "Email đã tồn tại ", 500);
      return dataResponse;
    }


    user.setPassword(passwordEncoder.encode(user.getPassword()));
    userRepository.save(user);
    return new DataResponse(user, "Email đã tồn tại ", 500);
  }


  @PostMapping("/login")
  public ResponseEntity<?> login(@RequestBody Map<String, String> loginData) {
    String email = loginData.get("email");
    String rawPassword = loginData.get("password");

    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new UsernameNotFoundException("Không tìm thấy user"));


    if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
      return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai mật khẩu");
    }


    String token = jwtProvider.generateToken(user);

    return ResponseEntity.ok(Map.of(
        "token", token,
        "message", "Đăng nhập thành công",
        "user", user
    ));

  }
}