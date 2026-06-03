module hu.unideb.inf.studytrackerapp {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires com.google.gson;

    opens hu.unideb.inf.studytrackerapp to javafx.fxml;
    opens hu.unideb.inf.studytrackerapp.controller to javafx.fxml;
    opens hu.unideb.inf.studytrackerapp.model to com.google.gson;
    
    exports hu.unideb.inf.studytrackerapp;
    exports hu.unideb.inf.studytrackerapp.model;
    exports hu.unideb.inf.studytrackerapp.controller;
}