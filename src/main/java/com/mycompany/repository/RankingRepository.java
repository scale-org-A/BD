package com.mycompany.repository;

import com.mycompany.config.RedisConfig;
import java.util.List;
import redis.clients.jedis.Jedis;
import redis.clients.jedis.resps.Tuple;

public class RankingRepository {

    private static final String RANKING_KEY = "ranking_global";

    public void adicionarPontos(String nomeUsuario, int pontos) {
        try (Jedis jedis = RedisConfig.getConnection()) {
            jedis.zincrby(RANKING_KEY, pontos, nomeUsuario);
        }
    }

    public List<Tuple> buscarTopRanking() {
        try (Jedis jedis = RedisConfig.getConnection()) {
            return jedis.zrevrangeWithScores(RANKING_KEY, 0, 9);
        }
    }

    public void limparRanking() {
        try (Jedis jedis = RedisConfig.getConnection()) {
            jedis.del(RANKING_KEY);
        }
    }
}
