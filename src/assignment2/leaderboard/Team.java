package assignment2.leaderboard;

import java.util.Objects;

/**
 * Domain entity representing a sports team participating in the tournament.
 */
public class Team {
    final String name;
    final int points;
    final int goalDiff;

    public Team(String name, int points, int goalDiff) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Team name cannot be null or blank");
        }
        this.name = name.trim();
        this.points = points;
        this.goalDiff = goalDiff;
    }

    public String getName() {
        return name;
    }

    public int getPoints() {
        return points;
    }

    public int getGoalDiff() {
        return goalDiff;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Team)) return false;
        Team team = (Team) o;
        return points == team.points && goalDiff == team.goalDiff && name.equals(team.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(name, points, goalDiff);
    }

    @Override
    public String toString() {
        return name + "(" + points + "," + goalDiff + ")";
    }
}
