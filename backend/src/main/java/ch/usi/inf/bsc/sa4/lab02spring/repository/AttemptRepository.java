package ch.usi.inf.bsc.sa4.lab02spring.repository;

import ch.usi.inf.bsc.sa4.lab02spring.model.Attempt;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AttemptRepository extends MongoRepository<Attempt, String> {
  List<Attempt> findByUseridContaining(String userid);

  List<Attempt> findByUseridAndExerciseid(String userid, String exerciseid);

  List<Attempt> findByExerciseidContaining(String exerciseid);
}
