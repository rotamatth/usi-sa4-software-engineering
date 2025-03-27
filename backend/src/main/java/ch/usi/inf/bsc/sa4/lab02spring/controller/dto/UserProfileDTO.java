package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;


    public record UserProfileDTO(
            String Name,
            String Email,
            int completedTopics,
            int totalAttempts
    ) {}
