package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

/**
 * Data Transfer Object for file AI prompting. Contains the file ID, the text selected by a user in
 * that file, and the prompt the user has for the AI.
 */
public record FileAIPromptDTO(
    String ownerUserId, String fileId, String selectedText, String prompt) {}
