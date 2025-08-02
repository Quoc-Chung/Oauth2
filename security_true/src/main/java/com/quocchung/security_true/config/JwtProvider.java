package com.quocchung.security_true.config;

import com.quocchung.security_true.entity.User;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import java.util.Date;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class JwtProvider {

  @Value("${jwt.secret}")
  private String jwtSecret;

  @Value("${jwt.expiration}")
  private long jwtExpirationMs;

  /**
   * TẠO RA TOKEN
   * @param user
   * @return
   */
  public String generateToken(User user) {
    return Jwts.builder()
        .setSubject(user.getEmail())
        .claim("name", user.getName())
        .claim("picture", user.getPicture())
        .claim("id", user.getId())
        .setIssuedAt(new Date())
        .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs))
        .signWith(SignatureAlgorithm.HS256, jwtSecret)
        .compact();
  }

  /**
   * LẤY RA EMAIL TỪ TOKEN
   * @param token
   * @return
   */
  public String getEmailFromToken(String token) {
    return Jwts.parser()
        .setSigningKey(jwtSecret)
        .parseClaimsJws(token)
        .getBody()
        .getSubject();
  }

  /**
   * KIỂM TRA XEM TOKEN CÓ HỢP LỆ KHÔNG
   * @param token
   * @return
   */
  public boolean validateToken(String token) {
    try {
      Jwts.parser().setSigningKey(jwtSecret).parseClaimsJws(token);
      return true;
    } catch (JwtException | IllegalArgumentException e) {
      return false;
    }
  }
}
