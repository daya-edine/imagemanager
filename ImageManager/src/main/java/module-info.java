module com.imagemanager {
    // Dépendances JavaFX
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.swing;   // Pour SwingFXUtils (sauvegarde image)

    // Jackson pour la sérialisation JSON
    requires com.fasterxml.jackson.databind;

    // java.desktop pour ImageIO (sauvegarde PNG)
    requires java.desktop;

    // Ouvre les packages au FXML loader (réflexion)
    opens com.imagemanager to javafx.fxml;
    opens com.imagemanager.controller to javafx.fxml;

    // Ouvre au Jackson (désérialisation JSON → objets)
    opens com.imagemanager.dao to com.fasterxml.jackson.databind;

    // Exports
    exports com.imagemanager;
    exports com.imagemanager.controller;
    exports com.imagemanager.model;
    exports com.imagemanager.filter;
    exports com.imagemanager.transform;
    exports com.imagemanager.service;
    exports com.imagemanager.dao;
}
