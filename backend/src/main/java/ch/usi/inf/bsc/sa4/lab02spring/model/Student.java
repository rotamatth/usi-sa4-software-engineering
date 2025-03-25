package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "Users")
public class Student extends User {

    // TODO: CHANGE STATS TO APPROPRIATE DATA TYPE WHEN WE START IMPLEMENTING IT
    private String stats; // Example: Tracking student progress
    // TODO: ADD THE LIST OF ATTEMPTS TO USER ( TO BE DONE AFTER ATTEMPT CLASS HAS BEEN IMPLEMENTED )

    @PersistenceConstructor
    public Student(String name, String email, String password, UserType UserType) {
        super(name,email,password,UserType); // ThiS ensures compatibility with Spring Data MongoDB
    }

    public String getStats() {
        return this.stats;
    }

    public void setStats(String stats) {
        this.stats = stats;
    }



}