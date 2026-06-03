package hu.unideb.inf.studytrackerapp.model;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.time.LocalDate;
import java.util.*;

/**
 * A tanulási idő nyomonkövetéséhez használt model.
 * Kezeli az összes session tárolását, szerkesztését és statisztikáját.
 */
public class StudyTrackerModel {
    private static final String JSON_FILE = "study_sessions.json";
    
    // Lista az összes sessionhöz
    private List<StudySession> sessions;
    
    // Gson objektum JSON szerializáláshoz/deszerializáláshoz
    private Gson gson;

    /**
     * A konstruktor, ami inicializálja a modellt
     */
    public StudyTrackerModel() {
        this.sessions = new ArrayList<>();
        
        // Gson beállítása LocalDate kezeléshez
        this.gson = new GsonBuilder()
                .registerTypeAdapter(LocalDate.class, new com.google.gson.JsonDeserializer<LocalDate>() {
                    @Override
                    public LocalDate deserialize(com.google.gson.JsonElement json,
                                                   java.lang.reflect.Type typeOfT,
                                                   com.google.gson.JsonDeserializationContext context)
                            throws com.google.gson.JsonParseException {
                        return LocalDate.parse(json.getAsString());
                    }
                })
                .registerTypeAdapter(LocalDate.class, new com.google.gson.JsonSerializer<LocalDate>() {
                    @Override
                    public com.google.gson.JsonElement serialize(LocalDate src,
                                                                  java.lang.reflect.Type typeOfSrc,
                                                                  com.google.gson.JsonSerializationContext context) {
                        return new com.google.gson.JsonPrimitive(src.toString());
                    }
                })
                .setPrettyPrinting()
                .create();
    }

    /**
     * Új tanulással töltött idő hozzáadása
     * Ellenőrzi, hogy a percek negatívak-e
     *
     * Használja a StudySession add() metódusát.
     * @throws NegativeTimeException, ha a megadott perc negatív
     */
    public void addSession(StudySession session) throws NegativeTimeException {
        if (session.getMinutes() < 0) {
            throw new NegativeTimeException("A perc nem lehet negatív, megadott: " + session.getMinutes());
        }

        sessions.add(session);
    }

    /**
     * Tanulási bejegyzés eltávolítása a listából.
     * Használja a StudySession remove() metódusát.
     */
    public void removeSession(StudySession session) {
        sessions.remove(session);
    }


    /**
     * az összes session lekérdezése
     * @return List<StudySession>
     */
    public List<StudySession> getSessions() {
        return new ArrayList<>(sessions);
    }

    /**
     * A tanulással töltött percek összegzése.
     * @return int
     */
    public int getTotalMinutes() {
        int total = 0;
        for (StudySession session : sessions) {
            total = total + session.getMinutes();
        }
        return total;
    }

    /**
     * A legtöbbet tanult tárgy megkeresése
     * @return String
     */
    public String getMostStudiedSubject() {
        if (sessions.isEmpty()) {
            return null;
        }
        
        // Percek számlálása tantárgyonként
        Map<String, Integer> subjectMinutes = new HashMap<>();
        
        for (StudySession session : sessions) {
            String subject = session.getSubject();
            int currentMinutes = subjectMinutes.getOrDefault(subject, 0);
            subjectMinutes.put(subject, currentMinutes + session.getMinutes());
        }
        
        // A legtöbb perccel rendelkező tantárgy megkeresése
        String mostStudied = null;
        int maxMinutes = 0;
        
        for (Map.Entry<String, Integer> entry : subjectMinutes.entrySet()) {
            if (entry.getValue() > maxMinutes) {
                maxMinutes = entry.getValue();
                mostStudied = entry.getKey();
            }
        }
        
        return mostStudied;
    }

    /**
     * Egy statisztikához szükséges lekérdező metódus, ami a tárgyak eloszlását adja vissza.
     *
     * @return Map<String, Integer>
     */
    public Map<String, Integer> getSubjectDistribution() {
        Map<String, Integer> distribution = new HashMap<>();
        
        for (StudySession session : sessions) {
            String subject = session.getSubject();
            int minutes = session.getMinutes();
            
            // Ha a tantárgy már tanulva volt, hozzáadjuk a perceket, máskülönben hozzáadjuk a tárgyat a map-hez
            if (distribution.containsKey(subject)) {
                distribution.put(subject, distribution.get(subject) + minutes);
            } else {
                distribution.put(subject, minutes);
            }
        }
        
        return distribution;
    }

    /**
     * A logok JSON fájlba mentése.
     *
     * @throws IOException ha a fájl írása sikertelen
     */
    public void saveToJson() throws IOException {
        File file = new File(JSON_FILE);

        try (FileWriter writer = new FileWriter(file)) {
            gson.toJson(sessions, writer);
        }
    }

    /**
     * Logok betöltése JSON fájlból
     *
     * @throws IOException ha a fájl olvasása sikertelen
     */
    public void loadFromJson() throws IOException {
        File file = new File(JSON_FILE);

        if (!file.exists()) {
            sessions.clear();
            return;
        }
        

        try (FileReader reader = new FileReader(file)) {
            Type listType = new TypeToken<List<StudySession>>() {}.getType();
            List<StudySession> loadedSessions = gson.fromJson(reader, listType);
            
            // Az előző munkamenetek törlése és az új betöltése
            sessions.clear();
            if (loadedSessions != null) {
                sessions.addAll(loadedSessions);
            }
        }
    }
}
