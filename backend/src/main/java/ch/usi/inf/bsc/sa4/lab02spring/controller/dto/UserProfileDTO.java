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

    public String getName() {
        return Name;
    }

    public void setName(String Name) {
        this.Name = Name;
    }

    public String getSurname() {
        return Surname;
    }

    public void setSurname(String Surname) {
        this.Surname = Surname;
    }

    public String getEmail() {
        return Email;
    }

    public void setEmail(String Email) {
        this.Email = Email;
    }

    public int getCompletedTopics() {
        return completedTopics;
    }

    public void setCompletedTopics(int completedTopics) {
        this.completedTopics = completedTopics;
    }

    public int getTotalAttempts() {
        return totalAttempts;
    }

    public void setTotalAttempts(int totalAttempts) {
        this.totalAttempts = totalAttempts;
    }
}