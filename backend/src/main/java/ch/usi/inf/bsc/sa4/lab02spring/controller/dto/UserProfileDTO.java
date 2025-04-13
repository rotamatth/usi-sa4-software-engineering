package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;
/**
 * DTO representing a user's profile summary,
 * including progress and activity stats.
 *
 * @param Name            the name of the user
 * @param Email           the user's email address
 * @param completedTopics the number of topics the user has completed
 * @param totalAttempts   the total number of attempts the user has made
 */
public record UserProfileDTO(String Name, String Email, int completedTopics, int totalAttempts) {}
