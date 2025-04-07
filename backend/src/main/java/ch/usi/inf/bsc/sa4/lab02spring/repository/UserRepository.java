package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.User;
import java.util.List;
import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends MongoRepository<User, String> {
  List<User> findByNameContaining(String name);

  Optional<User> findByName(String name);

  Boolean existsByName(String name);

  Boolean existsByEmail(String email);

  Optional<User> findByEmail(String email);
}
