package com.quocchung.security_true.config;

import com.quocchung.security_true.entity.User;
import com.quocchung.security_true.service.UserService;
import com.quocchung.security_true.utils.CustomUserDetails;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
public class AuthFilter extends OncePerRequestFilter {

  @Autowired
  private JwtProvider jwtProvider;

  @Autowired
  private UserService userService;

  @Override
  protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
      FilterChain filterChain) throws ServletException, IOException {

    /*- Lấy ra token dạng  "Bearer  token" -*/
    String authHeader = request.getHeader("Authorization");
    String token = null;

    if (authHeader != null && authHeader.startsWith("Bearer ")) {
      /*- Đọc ra token -*/
      token = authHeader.substring(7);
    }

    /*- Kiểm tra token có hợp lệ không  -*/
    if (token != null && jwtProvider.validateToken(token)) {

      /*-Nếu token hợp lệ thì ấy ra email và user -*/
      String email = jwtProvider.getEmailFromToken(token);
      User user = userService.findByEmail(email);

      if (user != null) {
        /*- Lưu dữ liệu vào security context -*/
        UserDetails userDetails = new CustomUserDetails(user);
        UsernamePasswordAuthenticationToken authentication =
            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
        SecurityContextHolder.getContext().setAuthentication(authentication);
      }
    }
   /*- Cho request vượt qua -*/
    filterChain.doFilter(request, response);
  }
}
