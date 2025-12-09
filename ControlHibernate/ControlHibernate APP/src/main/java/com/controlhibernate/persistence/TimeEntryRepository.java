package com.controlhibernate.persistence;

import com.controlhibernate.model.TimeEntry;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.hibernate.query.Query;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class TimeEntryRepository {

    public void save(TimeEntry entry) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            entry.recomputeDuration();
            session.persist(entry);
            tx.commit();
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Creates a new entry record (Entrada).
     */
    public TimeEntry recordEntry(String person, LocalDate date, LocalTime entryTime, String weather) {
        TimeEntry entry = new TimeEntry(person, "Entrada", date, entryTime, null, weather);
        entry.setExpectedEntryTime(LocalTime.of(6, 0));
        entry.setExpectedExitTime(LocalTime.of(14, 0));
        save(entry);
        return entry;
    }

    /**
     * Completes the last open entry with a Salida.
     */
    public TimeEntry recordExit(String person, LocalDate date, LocalTime exitTime) {
        Transaction tx = null;
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();
            Query<TimeEntry> query = session.createQuery(
                    "from TimeEntry where person = :person and date = :date and exitTime is null order by entryTime desc",
                    TimeEntry.class);
            query.setParameter("person", person);
            query.setParameter("date", date);
            query.setMaxResults(1);
            TimeEntry open = query.uniqueResult();
            if (open == null) {
                throw new IllegalStateException("No hay fichaje de entrada abierto para cerrar.");
            }
            open.setExitTime(exitTime);
            open.setType("Salida");
            open.setExpectedExitTime(LocalTime.of(14, 0));
            open.recomputeDuration();
            session.merge(open);
            tx.commit();
            return open;
        } catch (Exception ex) {
            if (tx != null) {
                tx.rollback();
            }
            throw ex;
        }
    }

    /**
     * Checks if there is an open entry (sin salida) for person/date.
     */
    public boolean hasOpenEntry(String person, LocalDate date) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<Long> query = session.createQuery(
                    "select count(t) from TimeEntry t where t.person = :person and t.date = :date and t.exitTime is null",
                    Long.class);
            query.setParameter("person", person);
            query.setParameter("date", date);
            Long count = query.uniqueResult();
            return count != null && count > 0;
        }
    }

    public List<TimeEntry> findAll() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<TimeEntry> query = session.createQuery("from TimeEntry order by date desc, entryTime desc", TimeEntry.class);
            return query.list();
        }
    }

    public Map<String, Long> totalMinutesPerPerson() {
        List<TimeEntry> entries = findAll();
        return entries.stream()
                .collect(Collectors.groupingBy(TimeEntry::getPerson, Collectors.summingLong(TimeEntry::getDurationMinutes)));
    }

    public List<TimeEntry> findByDateRange(LocalDate from, LocalDate to) {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            Query<TimeEntry> query = session.createQuery(
                    "from TimeEntry where date between :from and :to order by date asc, entryTime asc", TimeEntry.class);
            query.setParameter("from", from);
            query.setParameter("to", to);
            return query.list();
        }
    }

    public Map<LocalDate, Long> totalMinutesPerDay() {
        List<TimeEntry> entries = findAll();
        return entries.stream()
                .collect(Collectors.groupingBy(TimeEntry::getDate, Collectors.summingLong(TimeEntry::getDurationMinutes)));
    }
}
