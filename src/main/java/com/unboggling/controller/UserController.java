package com.unboggling.controller;

import com.unboggling.dto.UserRequest;
import com.unboggling.model.User;
import com.unboggling.repositories.UserRepository;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {

  private final UserRepository userRepository;

  @Autowired
  public UserController(UserRepository userRepository) {
    this.userRepository = userRepository;
  }

  @GetMapping
  public List<User> getAll() {
    return userRepository.findAll();
  }

  @GetMapping("/{id}")
  public User getById(@PathVariable Long id) {
    return userRepository.findById(id).orElse(null);
  }

  @PostMapping
  public User create(@RequestBody UserRequest request) {
    User user = new User();
    user.setId(null);
    user.setName(request.getName());
    return userRepository.save(user);
  }

  @DeleteMapping("/{id}")
  public void delete(@PathVariable Long id) {
    userRepository.deleteById(id);
  }
}
