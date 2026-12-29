package com.mycompany.config;

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConfig {

    private static final MongoClient client =
        MongoClients.create("mongodb://mongodb:27017");

    public static MongoDatabase getDatabase() {
        return client.getDatabase("bolaocopa");
    }

    public static void fechar() {
        client.close();
    }
}
