package com.mycompany.repository;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.model.Sorts;
import com.mycompany.config.MongoConfig;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.bson.Document;

public class FeedRepository {

    private static final String COLLECTION_NAME = "feed_atividades";

    public void registrarEvento(String tipo, String usuario, String mensagem) {
        Document evento = new Document()
                .append("tipo", tipo)
                .append("usuario", usuario)
                .append("mensagem", mensagem)
                .append("data", LocalDateTime.now().toString());

        getCollection().insertOne(evento);
    }

    public List<Document> buscarUltimosEventos(int limite) {
        return getCollection()
                .find()
                .sort(Sorts.descending("data"))
                .limit(limite)
                .into(new ArrayList<>());
    }

    public void limparFeed() {
        getCollection().deleteMany(new Document());
    }

    private MongoCollection<Document> getCollection() {
        return MongoConfig.getDatabase().getCollection(COLLECTION_NAME);
    }
}
