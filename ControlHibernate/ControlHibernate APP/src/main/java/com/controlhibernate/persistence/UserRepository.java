package com.controlhibernate.persistence;

import com.controlhibernate.model.AppUser;
import org.hibernate.Session;
import org.hibernate.Transaction;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public class UserRepository {

    public Optional<AppUser> findByUsername(String username) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            AppUser user = session.createQuery(
                    "from AppUser where username = :u", AppUser.class)
                    .setParameter("u", username)
                    .uniqueResult();
            return Optional.ofNullable(user);
        }
    }

    public List<AppUser> listLatestFirst() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery("from AppUser order by createdAt desc", AppUser.class)
                    .list();
        }
    }

    public AppUser save(AppUser user) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            if (user.getId() == null) {
                session.persist(user);
            } else {
                user = session.merge(user);
            }
            tx.commit();
            return user;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw new RuntimeException("Error saving user", ex);
        }
    }

    public boolean deleteByUsername(String username) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            int deleted = session.createQuery("delete from AppUser where username = :u")
                    .setParameter("u", username)
                    .executeUpdate();
            tx.commit();
            return deleted > 0;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw new RuntimeException("Error deleting user", ex);
        }
    }

    public void seedDefaults() {
        ensureUser("admin", "ADMIN123", "ADMIN");
        for (int i = 1; i <= 40; i++) {
            String user = String.format("user%02d", i);
            String pass = String.format("Pass%03d", i);
            ensureUser(user, pass, "USER");
        }
    }

    private void ensureUser(String username, String password, String role) {
        if (findByUsername(username).isPresent()) {
            return;
        }
        save(new AppUser(null, username, password, role.toUpperCase(), LocalDateTime.now()));
    }
}
