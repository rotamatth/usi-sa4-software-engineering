package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {
  @Id
  private String id;
  private final String name;
  private final String email;
  private String passwordHash;
  private final UserType UserType;

  @PersistenceConstructor
  public User(String id, String name, String email, String passwordHash, UserType UserType) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.passwordHash = passwordHash;
    this.UserType = UserType;
  }

  public User(String name, String email,String password, UserType UserType) {
    this.name = name;
    this.email = email;
    // sanity checks e.g. empty, regex, ...
    this.passwordHash = PasswordHashingUtils.hashPassword(password);
    this.UserType = UserType;
  }

  public String getId() {
    return id;
  }

  public String getEmail() {
    return email;
  }

  public String getName() {
    return name;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public User changePassword(String oldPassword, String newPassword) {
    boolean isMatching = PasswordHashingUtils.passwordMatches(oldPassword, this.getPasswordHash());
    if (!isMatching) {
      throw new WrongPasswordException("password doesn't match");
    }
    this.passwordHash = PasswordHashingUtils.hashPassword(newPassword);
    return this;
  }

    public UserType getUserType() {
    return this.UserType;
    }
}
