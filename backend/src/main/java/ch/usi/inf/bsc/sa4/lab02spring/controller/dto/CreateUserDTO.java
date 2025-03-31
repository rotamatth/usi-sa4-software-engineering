package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

import ch.usi.inf.bsc.sa4.lab02spring.model.Stats;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

import java.util.Optional;

public record CreateUserDTO(String name, String email, String password, UserType UserType, Stats stats) {
}
