package hu.unideb.inf.studytrackerapp;

import hu.unideb.inf.studytrackerapp.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class StudyTrackerAppTest {
    private StudyTrackerModel model;
    private static final String TEST_JSON_FILE = "study_sessions.json";

    @BeforeEach
    void setUp() {
        model = new StudyTrackerModel();
        // Meglévő teszt fájl törlése
        File file = new File(TEST_JSON_FILE);
        if (file.exists()) {
            file.delete();
        }
    }

    /**
     * Teszteli, hogy hozzáadható-e egy érvényes munkamenet.
     */
    @Test
    void testAddValidSession() throws NegativeTimeException {
        StudySession session = new StudySession("Matematika", 60, LocalDate.now());
        model.addSession(session);

        assertEquals(1, model.getSessions().size());
        assertEquals("Matematika", model.getSessions().get(0).getSubject());
        assertEquals(60, model.getSessions().get(0).getMinutes());
    }

    /**
     * Teszteli, hogy hozzáadható-e egy múltbeli tanulási session.
     */
    @Test
    void testAddPastDateSession() throws NegativeTimeException {
        StudySession session = new StudySession("Fizika", 45, LocalDate.now().minusDays(5));
        model.addSession(session);

        assertEquals(1, model.getSessions().size());
        assertEquals("Fizika", model.getSessions().get(0).getSubject());
        assertEquals(45, model.getSessions().get(0).getMinutes());
    }

    /**
     * Teszteli, hogy kivételt dob-e, ha negatív a perc
     */
    @Test
    void testNegativeMinutesThrowsException() {
        StudySession session = new StudySession("Matematika", -30, LocalDate.now());

        assertThrows(NegativeTimeException.class, () -> {
            model.addSession(session);
        });

        assertEquals(0, model.getSessions().size());
    }

    /**
     * Teszteli, hogy helyesen számolja-e ki az összes percet több sessionből.
     */
    @Test
    void testCalculateTotalMinutes() throws NegativeTimeException {
        model.addSession(new StudySession("Matematika", 60, LocalDate.now()));
        model.addSession(new StudySession("Fizika", 45, LocalDate.now()));
        model.addSession(new StudySession("Kémia", 30, LocalDate.now()));

        assertEquals(135, model.getTotalMinutes());
    }

    /**
     * Teszteli, hogy megtalálható-e a legtöbbet tanult tárgy.
     */
    @Test
    void testMostStudiedSubject() throws NegativeTimeException {
        model.addSession(new StudySession("Matematika", 60, LocalDate.now()));
        model.addSession(new StudySession("Fizika", 45, LocalDate.now()));
        model.addSession(new StudySession("Matematika", 30, LocalDate.now()));

        String mostStudied = model.getMostStudiedSubject();
        assertEquals("Matematika", mostStudied);
    }

    /**
     * Tesztli, hogy betölthetőek, illetve menthetőek-e az adatok JSON-ból.
     */
    @Test
    void testSaveAndLoadJson() throws NegativeTimeException, IOException {
        model.addSession(new StudySession("Matematika", 60, LocalDate.now()));
        model.addSession(new StudySession("Fizika", 45, LocalDate.now()));
        model.addSession(new StudySession("Kémia", 30, LocalDate.now()));

        //Mentés
        model.saveToJson();

        //Új, üres modell, majd betöltés a mentett fájlból
        StudyTrackerModel newModel = new StudyTrackerModel();
        newModel.loadFromJson();

        assertEquals(model.getSessions().size(), newModel.getSessions().size());
        assertEquals(model.getTotalMinutes(), newModel.getTotalMinutes());
        assertEquals(model.getMostStudiedSubject(), newModel.getMostStudiedSubject());
    }

    /**
     * Teszteli, hogy helyes-e a tárgyak eloszlása
     */
    @Test
    void testSubjectDistribution() throws NegativeTimeException {
        model.addSession(new StudySession("Matematika", 30, LocalDate.now()));
        model.addSession(new StudySession("Matematika", 20, LocalDate.now()));
        model.addSession(new StudySession("Fizika", 45, LocalDate.now()));

        Map<String, Integer> distribution = model.getSubjectDistribution();

        assertEquals(50, distribution.get("Matematika"));
        assertEquals(45, distribution.get("Fizika"));
    }

    /**
     * Teszteli, hogy működik-e a session eltávolítása
     */
    @Test
    void testDeleteSession() throws NegativeTimeException {
        StudySession session1 = new StudySession("Matematika", 30, LocalDate.now());
        StudySession session2 = new StudySession("Fizika", 45, LocalDate.now());

        model.addSession(session1);
        model.addSession(session2);
        assertEquals(2, model.getSessions().size());

        model.removeSession(session1);
        assertEquals(1, model.getSessions().size());
        assertEquals("Fizika", model.getSessions().get(0).getSubject());
    }

    /**
     * Teszteli, hogy egy üres model osztály nullát ad-e vissza
     */
    @Test
    void testEmptyModelTotalMinutes() {
        assertEquals(0, model.getTotalMinutes());
    }

    /**
     * Teszteli, hogy egy üres modell null-t ad vissza a legtöbbet tanulthoz.
     */
    @Test
    void testEmptyModelMostStudied() {
        assertNull(model.getMostStudiedSubject());
    }

    /**
     * Teszteli, hogy a negatív perc kivételt dob-e
     */
    @Test
    void testNegativeTimeException() {
        StudySession session = new StudySession("Matematika", -1, LocalDate.now());

        assertThrows(NegativeTimeException.class, () -> {
            model.addSession(session);
        });
    }
}
