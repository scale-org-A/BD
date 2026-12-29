package com.mycompany.repository;

import com.mycompany.config.HibernateUtil;
import com.mycompany.model.Usuario;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class UsuarioRepository {

    public Usuario salvar(Usuario usuario) {
        Transaction transaction = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            transaction = session.beginTransaction();
            session.persist(usuario);
            transaction.commit();
            return usuario;
        } catch (RuntimeException e) {
            if (transaction != null) {
                transaction.rollback();
            }
            throw e;
        }
    }

    public Usuario buscarPorId(Long id) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.find(Usuario.class, id);
        }
    }
}
