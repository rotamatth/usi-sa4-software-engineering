package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * DTO for requesting a password change.
 *
 * @param id           the ID of the user changing their password
 * @param oldPassword  the user's current password
 * @param newPassword  the new password the user wants to set
 */
public record ChangePasswordDTO(String id, String oldPassword, String newPassword) {}
