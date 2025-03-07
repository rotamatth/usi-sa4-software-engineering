package ch.usi.inf.bsc.sa4.lab02spring.model;

import ch.usi.inf.bsc.sa4.lab02spring.utils.PasswordHashingUtils;
import ch.usi.inf.bsc.sa4.lab02spring.utils.userType;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.PersistenceConstructor;
import org.springframework.data.annotation.PersistenceCreator;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public class User {
  @Id
  private String id;
  private final String name;
  private String passwordHash;
  private final userType userType;

  @PersistenceConstructor
  public User(String id, String name, String passwordHash, userType userType) {
    this.id = id;
    this.name = name;
    this.passwordHash = passwordHash;
    this.userType = userType;
  }

  public User(String name, String password, userType userType) {
    this.name = name;
    // sanity checks e.g. empty, regex, ...
    this.passwordHash = PasswordHashingUtils.hashPassword(password);
    this.userType = userType;
  }

  public String getId() {
    return id;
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

    public userType getUserType() {
        return userType;
    }
}
