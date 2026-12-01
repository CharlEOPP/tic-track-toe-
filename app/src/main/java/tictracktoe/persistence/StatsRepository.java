package tictracktoe.persistence;

public interface StatsRepository {
    GameStats load();
    void save(GameStats stats);
}