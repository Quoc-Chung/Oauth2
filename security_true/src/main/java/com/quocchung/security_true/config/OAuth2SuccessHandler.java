package com.quocchung.security_true.config;

import com.quocchung.security_true.entity.User;
import com.quocchung.security_true.repository.UserRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler implements AuthenticationSuccessHandler {

  private final JwtProvider jwtProvider;
  private final UserRepository userRepository;

  /**
   * Tạo JWT token.
   * Gửi redirect về frontend kèm token như: http://localhost:5173/oauth2/success?token=....
   * @param request
   * @param response
   * @param authentication
   * @throws IOException
   * @throws ServletException
   */
  @Override
  public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response,
      Authentication authentication) throws IOException, ServletException {
    OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();
    log.info("THONG TIN LAY TU GITHUB VE: {}", oAuth2User);
    String email = oAuth2User.getAttribute("email");

    if (email == null) {
      Object emailObj = oAuth2User.getAttributes().get("email");
      email = emailObj != null ? emailObj.toString() : "testemail@gmail.com";
    }

    if (email == null) {
      throw new RuntimeException("Không thể lấy email từ OAuth2 provider!");
    }

    User user = userRepository.findByEmail(email)
        .orElseThrow(() -> new RuntimeException("User not found"));

    String token = jwtProvider.generateToken(user);
    log.info("token gui ve client: {}", token);
    response.sendRedirect("http://localhost:5173/oauth2-success?token=" + token);
  }
}


