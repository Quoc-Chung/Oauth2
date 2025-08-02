package com.quocchung.security_true.config;


import com.quocchung.security_true.entity.User;
import com.quocchung.security_true.repository.UserRepository;
import com.quocchung.security_true.utils.CustomUserDetails;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;

import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class CustomOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

  private final UserRepository userRepository;

  @Override
  public OAuth2User loadUser(OAuth2UserRequest userRequest) throws OAuth2AuthenticationException {
    OAuth2UserService<OAuth2UserRequest, OAuth2User> delegate = new DefaultOAuth2UserService();
    OAuth2User oAuth2User = delegate.loadUser(userRequest);

    String provider = userRequest.getClientRegistration().getRegistrationId();
    Map<String, Object> attributes = oAuth2User.getAttributes();

    String email;
    String name;
    String picture;
    String providerId;

    if ("google".equals(provider)) {
      email = (String) attributes.get("email");
      name = (String) attributes.get("name");
      picture = (String) attributes.get("picture");
      providerId = (String) attributes.get("sub");
    } else if ("facebook".equals(provider)) {
      email = "testemail@gmail.com";
      name = (String) attributes.get("name");
      picture = ((Map<String, Object>) ((Map<String, Object>) attributes.get("picture")).get(
          "data")).get("url").toString();
      providerId = (String) attributes.get("id");

      log.info("THONG TIN FACEBOOK LA  : {}, {}, {}", email, name, picture);
    }
    else if ("github".equals(provider)) {
        providerId = attributes.get("id").toString();
        name = (String) attributes.get("name");
        email = (String) attributes.get("email");
        picture = (String) attributes.get("avatar_url");

        if (email == null) {
          email = providerId + "@github.com"; // fallback nếu không lấy được email
        }

        log.info("THONG TIN GITHUB: {}, {}, {}", email, name, picture);
    }
    else {
      throw new OAuth2AuthenticationException("Unsupported provider: " + provider);
    }
    String finalEmail = email;
    User user = userRepository.findByEmail(email).map(existingUser -> {
      existingUser.setName(name);
      existingUser.setPicture(picture);
      existingUser.setProvider(provider);
      existingUser.setProviderId(providerId);
      return userRepository.save(existingUser);
    }).orElseGet(() -> {
      User newUser = new User();
      newUser.setEmail(finalEmail);
      newUser.setName(name);
      newUser.setPicture(picture);
      newUser.setProvider(provider);
      newUser.setProviderId(providerId);
      return userRepository.save(newUser);
    });

    UserDetails userDetails = new CustomUserDetails(user);
    Authentication authentication = new UsernamePasswordAuthenticationToken(
        userDetails, null, userDetails.getAuthorities()
    );
    SecurityContextHolder.getContext().setAuthentication(authentication);

    Map<String, Object> safeAttributes = new HashMap<>(attributes);
    safeAttributes.putIfAbsent("email", email);

    return new DefaultOAuth2User(
        Collections.singleton(new SimpleGrantedAuthority("USER")),
        safeAttributes,
        "email"
    );
  }
}
