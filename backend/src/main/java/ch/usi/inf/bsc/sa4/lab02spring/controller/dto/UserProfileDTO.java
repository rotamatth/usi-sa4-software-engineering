package ch.usi.inf.bsc.sa4.lab02spring.controller.dto;

public class UserProfileDTO {
    private String Name;
    private String Surname;
    private String Email;
    private int completedTopics;
    private int totalAttempts;

    public UserProfileDTO(String Name, String Surname, String Email, int completedTopics, int totalAttempts){
        this.Name = Name;
        this.Surname = Surname;
        this.Email = Email;
        this.completedTopics = completedTopics;
        this.totalAttempts = totalAttempts;
    }

   //TODO: Implement getters and setters for use
}