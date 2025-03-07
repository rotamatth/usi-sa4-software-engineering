package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.utils.userType;

public record CreateUserDTO(String name, String password, userType userType) {
}
