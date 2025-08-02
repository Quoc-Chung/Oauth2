package com.quocchung.security_true.service;

import com.quocchung.security_true.entity.User;
import com.quocchung.security_true.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

  @Autowired
  private UserRepository userRepository;

  public User findByEmail(String email) {
    return userRepository.findByEmail(email)
        .orElse(null);
  }
}
