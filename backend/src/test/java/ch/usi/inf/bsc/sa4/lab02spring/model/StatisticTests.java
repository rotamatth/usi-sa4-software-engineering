package ch.usi.inf.bsc.sa4.lab02spring.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Tests for Statistics entity")
class StatisticsTest {

    @Nested
    @DisplayName("Creating Statistics")
    class CreatingStatistics {

        @Test
        @DisplayName("should create statistics with positive values")
        void shouldCreateStatisticsSuccessfully() {
            Statistics stats = new Statistics(10, 7, 2, 1, 70.0);

            assertEquals(10, stats.total());
            assertEquals(7, stats.correct());
            assertEquals(2, stats.incorrect());
            assertEquals(1, stats.totalExercisesAssigned());
            assertEquals(70.0, stats.completionRate());
        }

        @Test
        @DisplayName("should create statistics with zero values")
        void shouldCreateStatisticsWithZeros() {
            Statistics stats = new Statistics(0, 0, 0, 0, 0.0);

            assertEquals(0, stats.total());
            assertEquals(0, stats.correct());
            assertEquals(0, stats.incorrect());
            assertEquals(0, stats.totalExercisesAssigned());
            assertEquals(0.0, stats.completionRate());
        }
    }

    @Nested
    @DisplayName("Edge Cases")
    class EdgeCases {

        @Test
        @DisplayName("should allow negative values if model permits it")
        void shouldAllowNegativeValues() {
            Statistics stats = new Statistics(-5, -3, -2, -1, -50.0);

            assertEquals(-5, stats.total());
            assertEquals(-3, stats.correct());
            assertEquals(-2, stats.incorrect());
            assertEquals(-1, stats.totalExercisesAssigned());
            assertEquals(-50.0, stats.completionRate());
        }
    }
}