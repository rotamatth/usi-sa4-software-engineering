package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Statistics;
import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

public record UserDTO(String id, String name, String email, UserType userType, Statistics stats) {

  public UserDTO(User user) {
    this(user.getId(), user.getName(), user.getEmail(), user.getUserType(), user.getStats());
  }

}
