package com.mycompany.config;

import redis.clients.jedis.Jedis;

public class RedisConfig {

    public static Jedis getConnection() {
        return new Jedis("redis", 6379);
    }
}
