
package com.example.config;

import com.example.exception.DonneesException;

import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class FabriqueConnexion {

    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream input =
                     FabriqueConnexion.class.getClassLoader()
                             .getResourceAsStream("db.properties")) {

            if (input == null) {
                throw new IllegalStateException(
                        "Fichier db.properties introuvable"
                );
            }

            PROPERTIES.load(input);

        } catch (Exception e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    public static Connection obtenirConnexion() {

        try {
            return DriverManager.getConnection(
                    PROPERTIES.getProperty("db.url"),
                    PROPERTIES.getProperty("db.user"),
                    PROPERTIES.getProperty("db.password")
            );

        } catch (SQLException e) {
            throw new DonneesException(
                    "Impossible de se connecter à la base MySQL.", e
            );
        }
    }
}
