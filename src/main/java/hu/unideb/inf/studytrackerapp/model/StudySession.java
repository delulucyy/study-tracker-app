package hu.unideb.inf.studytrackerapp.model;

import java.time.LocalDate;

/**
 * Egy tanulmányi időszak (session) adatait tartalmazza.
 * Tárolja a tantárgy nevét, a tanulási perceket és a dátumot.
 */
public class StudySession {
    private String subject;
    private int minutes;
    private LocalDate date;

    //teljesen üres konstruktor, a JSON betöltéséhez szükséges.
    public StudySession() {
    }

    /**
     * Konstruktor összes paraméterrel.
     */
    public StudySession(String subject, int minutes, LocalDate date) {
        this.subject = subject;
        this.minutes = minutes;
        this.date = date;
    }

    public String getSubject() {
        return subject;
    }

    public void setSubject(String subject) {
        this.subject = subject;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    @Override
    public String toString() {
        return subject + " - " + minutes + " perc, " + date;
    }
}
