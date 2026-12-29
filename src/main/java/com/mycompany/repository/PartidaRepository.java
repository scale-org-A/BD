package com.mycompany.repository;

import com.mycompany.config.HibernateUtil;
import com.mycompany.model.Partida;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class PartidaRepository {

    public Partida salvar(Partida partida) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(partida);
            transaction.commit();
            return partida;
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public Partida atualizar(Partida partida) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            Partida atualizada = session.merge(partida);
            transaction.commit();
            return atualizada;
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public Partida buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "select p from Partida p "
                            + "join fetch p.selecaoCasa "
                            + "join fetch p.selecaoVisitante "
                            + "where p.id = :id",
                    Partida.class)
                    .setParameter("id", id)
                    .uniqueResult();
        }
    }
}
