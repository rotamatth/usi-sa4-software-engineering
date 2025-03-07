package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

public record CreateUserDTO(String name, String password, UserType userType) {
}
