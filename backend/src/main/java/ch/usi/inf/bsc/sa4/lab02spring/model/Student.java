package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Users")
public class Student extends User {

    private String stats; // Example: Tracking student progress

    public Student(String name, String password, UserType userType) {
        super(name,password,userType); // ThiS ensures compatibility with Spring Data MongoDB
    }

    public String getStats() {
        return stats;
    }

    public void setStats(String stats) {
        this.stats = stats;
    }
}