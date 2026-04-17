package org.s21.tictactoe.datasource.repository;

import org.s21.tictactoe.datasource.model.GameEntity;
import org.s21.tictactoe.datasource.model.WinEntity;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;
import java.util.UUID;

public interface GameRepository extends CrudRepository<GameEntity, UUID> {
    @Query(value = "SELECT * FROM games WHERE (state='Draw' OR state LIKE 'Win by the player with the UUID %')" +
            "AND (x_id=?1 OR o_id=?1)", nativeQuery = true)
    List<GameEntity> getCompleted(UUID userId);

    @Query(value = "SELECT player, round(wins.cnt / nullif(count(*), 0), 2) ratio FROM games g" +
            " JOIN (SELECT substring(state, 33) player, count(*)::NUMERIC cnt FROM games" +
            " WHERE state LIKE 'Win by the player with the UUID %' GROUP BY 1) wins" +
            " ON (g.x_id::TEXT=player OR g.o_id::TEXT=player) AND (g.state='Draw' OR" +
            " (g.state LIKE 'Win by the player with the UUID %' AND g.state<>'Win by the player with the UUID ' || player))" +
            " GROUP BY 1, wins.cnt ORDER BY 2 DESC LIMIT ?1", nativeQuery = true)
    List<WinEntity> getNBestPlayers(int n);
}