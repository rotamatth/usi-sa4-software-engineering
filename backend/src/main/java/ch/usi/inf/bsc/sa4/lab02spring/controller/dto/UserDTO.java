package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Stats;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

import java.util.Optional;

public record UserDTO(String id, String name, String email, UserType userType, Stats stats) {

  public UserDTO(User user) {
    this(user.getId(), user.getName(), user.getEmail(), user.getUserType(), user.getStats());
  }

}
