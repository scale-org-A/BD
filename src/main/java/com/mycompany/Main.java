package com.mycompany;

import com.mycompany.repository.FeedRepository;
import com.mycompany.repository.RankingRepository;
import com.mycompany.service.BolaoService;
import com.mycompany.config.HibernateUtil;
import com.mycompany.config.MongoConfig;
import com.mycompany.model.Partida;
import com.mycompany.model.Usuario;
import java.time.LocalDateTime;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;
import org.bson.Document;
import org.hibernate.Session;
import org.hibernate.Transaction;
import redis.clients.jedis.resps.Tuple;

public class Main {

    public static void main(String[] args) {
        silenciarLogsDeBibliotecas();

        BolaoService bolaoService = new BolaoService();
        RankingRepository rankingRepository = new RankingRepository();
        FeedRepository feedRepository = new FeedRepository();

        try {
            System.out.println("Iniciando simulacao do bolao da copa 2026...");
            System.out.println();

            limparDadosRelacionais();
            rankingRepository.limparRanking();
            feedRepository.limparFeed();

            Usuario carlos = bolaoService.criarUsuario("Carlos", "carlos@email.com");
            Usuario ana = bolaoService.criarUsuario("Ana", "ana@email.com");
            Partida partida = bolaoService.criarPartida(
                    "Brasil",
                    "Croacia",
                    LocalDateTime.now().plusHours(2));

            System.out.println("[ORM] Usuarios e jogos inseridos com sucesso.");

            bolaoService.registrarPalpite(carlos.getId(), partida.getId(), 1, 0);
            System.out.println("[MongoDB] Evento registrado: Carlos fez um palpite no jogo Brasil x Croacia");

            bolaoService.registrarPalpite(ana.getId(), partida.getId(), 2, 0);
            System.out.println("[MongoDB] Evento registrado: Ana fez um palpite no jogo Brasil x Croacia");
            System.out.println();

            System.out.println("[Sistema] Jogo encerrado! Resultado oficial: Brasil 2 x 0 Croacia.");
            System.out.println();
            System.out.println("[Redis] Atualizando pontuacoes no ranking...");

            bolaoService.encerrarPartida(partida.getId(), 2, 0);

            imprimirRanking(rankingRepository);
            imprimirFeed(feedRepository);

            System.out.println();
            System.out.println("Simulacao concluida com sucesso.");
        } finally {
            HibernateUtil.fechar();
            MongoConfig.fechar();
        }
    }

    private static void silenciarLogsDeBibliotecas() {
        LogManager.getLogManager().reset();
        Logger.getLogger("org.hibernate").setLevel(Level.SEVERE);
        Logger.getLogger("org.jboss").setLevel(Level.SEVERE);
        Logger.getLogger("org.mongodb.driver").setLevel(Level.SEVERE);
    }

    private static void limparDadosRelacionais() {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.createMutationQuery("delete from Palpite").executeUpdate();
            session.createMutationQuery("delete from Partida").executeUpdate();
            session.createMutationQuery("delete from Usuario").executeUpdate();
            session.createMutationQuery("delete from Selecao").executeUpdate();
            transaction.commit();
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    private static void imprimirRanking(RankingRepository rankingRepository) {
        List<Tuple> ranking = rankingRepository.buscarTopRanking();

        System.out.println();
        System.out.println("[REDIS] --- TOP RANKING GLOBAL ---");

        int posicao = 1;
        for (Tuple item : ranking) {
            System.out.println(posicao + "o Lugar: " + item.getElement()
                    + " - " + (int) item.getScore() + " pontos");
            posicao++;
        }
    }

    private static void imprimirFeed(FeedRepository feedRepository) {
        List<Document> eventos = feedRepository.buscarUltimosEventos(10);

        System.out.println();
        System.out.println("[MONGO] --- ULTIMAS ATIVIDADES DO FEED ---");

        int exibidos = 0;
        for (Document evento : eventos) {
            String tipo = evento.getString("tipo");
            if (!"CONQUISTA".equals(tipo) && !"PALPITE".equals(tipo)) {
                continue;
            }

            System.out.println("- " + evento.getString("mensagem"));
            exibidos++;

            if (exibidos == 3) {
                break;
            }
        }
    }
}
