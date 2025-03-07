package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

public record UserDTO(String id, String name, UserType userType) {

  public UserDTO(User user) {
    this(user.getId(), user.getName(), user.getUserType());
  }

}
