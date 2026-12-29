package com.mycompany.repository;

import com.mycompany.config.HibernateUtil;
import com.mycompany.model.Palpite;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PalpiteRepository {

    public Palpite salvar(Palpite palpite) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(palpite);
            transaction.commit();
            return palpite;
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public Palpite atualizar(Palpite palpite) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Palpite atualizado = session.merge(palpite);
            transaction.commit();
            return atualizado;
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public List<Palpite> buscarPorPartida(Long partidaId) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Palpite p "
                            + "join fetch p.usuario "
                            + "join fetch p.partida "
                            + "where p.partida.id = :partidaId",
                    Palpite.class)
                    .setParameter("partidaId", partidaId)
                    .getResultList();
        }
    }
}
