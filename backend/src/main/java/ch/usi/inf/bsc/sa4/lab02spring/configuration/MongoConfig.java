package ch.usi.inf.bsc.sa4.lab02spring.configuration;

import com.mongodb.client.MongoClient;
import com.mongodb.client.gridfs.GridFSBucket;
import com.mongodb.client.gridfs.GridFSBuckets;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for MongoDB needed for file handling.
 */
@Configuration
public class MongoConfig {

  /**
   * MongoClient
   */
  private final MongoClient mongoClient;

  /**
   * Setter for mongoClient
   * @param mongoClient
   */
  public MongoConfig(MongoClient mongoClient) {
    this.mongoClient = mongoClient;
  }

  /**
   * Bean for gridFSBucket needed for file handling
   * @return
   */
  @Bean
  public GridFSBucket gridFSBucket() {
    return GridFSBuckets.create(mongoClient.getDatabase("seworld"));
  }
}
