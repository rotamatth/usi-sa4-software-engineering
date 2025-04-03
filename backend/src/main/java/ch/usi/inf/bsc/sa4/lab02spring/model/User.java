package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.UserType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {
  @Id
  private String id;
  private final String name;
  private final String email;
  private String password;
  private final UserType UserType;
  private Statistics stats;

  @PersistenceConstructor
  public User(String id, String name, String email, String password, UserType UserType, Statistics stats) {
    this.id = id;
    this.name = name;
    this.email = email;
    this.password = password;
    this.UserType = UserType;
    this.stats = new Statistics(0,0,0);
  }

  public User(String name, String email,String password, UserType UserType, Statistics stats) {
    this.name = name;
    this.email = email;
    this.password = PasswordHashingUtils.hashPassword(password);
    this.UserType = UserType;
    this.stats = new Statistics(0,0,0);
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
    return password;
  }

  public Statistics getStats() {
    return stats;
  }

  public User changePassword(String oldPassword, String newPassword) {
    boolean isMatching = PasswordHashingUtils.passwordMatches(oldPassword, this.getPasswordHash());
    if (!isMatching) {
      throw new WrongPasswordException("password doesn't match");
    }
    this.password = PasswordHashingUtils.hashPassword(newPassword);
    return this;
  }

  public void updateStats(Statistics stats) {
    this.stats = stats;
  }

    public UserType getUserType() {
    return this.UserType;
    }
}
