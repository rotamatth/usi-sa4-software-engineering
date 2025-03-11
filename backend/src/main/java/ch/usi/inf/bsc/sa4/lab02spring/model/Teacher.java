package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;

public class Teacher extends User {

    public Teacher(String name, String password, String email, UserType UserType) {
        super(name,password, email, UserType);
    }

}
