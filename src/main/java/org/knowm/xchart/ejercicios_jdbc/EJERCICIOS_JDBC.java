package org.knowm.xchart.ejercicios_jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class EJERCICIOS_JDBC {

    public static void main(String[] args) {
        String url = "jdbc:mysql://relational.fel.cvut.cz:3306/Biodegradability"
                + "?useSSL=false&serverTimezone=UTC";
        String user = "guest";
        String password = "ctu-relational";

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            System.out.println(" Conexión exitosa a la BD Biodegradability");

            // Explora las tablas 
            Statement s = conn.createStatement();
            ResultSet tablas = s.executeQuery("SHOW TABLES;");
            System.out.println("\n Tablas encontradas ");

            while (tablas.next()) {
                String tabla = tablas.getString(1);
                System.out.println("\n Tabla: " + tabla);

                try (Statement s2 = conn.createStatement(); ResultSet columnas = s2.executeQuery("DESC `" + tabla + "`;")) {
                    System.out.println("   Columnas:");
                    while (columnas.next()) {
                        String nombreColumna = columnas.getString("Field");
                        String tipoColumna = columnas.getString("Type");
                        System.out.println("     - " + nombreColumna + " (" + tipoColumna + ")");
                    }
                }
            }
            // Consulta 1: filtro por texto
            System.out.println("\nConsulta 1: moléculas con actividad > 0.5 ");
            String sqlTexto = "SELECT molecule_id, activity FROM molecule WHERE activity > ? LIMIT 10;";
            try (PreparedStatement ps = conn.prepareStatement(sqlTexto)) {
                ps.setFloat(1, 0.5f);
                try (ResultSet r1 = ps.executeQuery()) {
                    while (r1.next()) {
                        System.out.println("MolID: " + r1.getString("molecule_id")
                                + ", Actividad: " + r1.getFloat("activity"));
                    }
                }
            }

            // Consulta 2: filtro numérico
            System.out.println("\n Consulta 2: moléculas con peso molecular > 300 ");
            String sqlPeso = "SELECT molecule_id, mweight FROM molecule WHERE mweight > ? LIMIT 10;";
            try (PreparedStatement ps = conn.prepareStatement(sqlPeso)) {
                ps.setFloat(1, 300f);
                try (ResultSet r2 = ps.executeQuery()) {
                    while (r2.next()) {
                        System.out.println("MolID: " + r2.getString("molecule_id")
                                + ", Peso: " + r2.getFloat("mweight"));
                    }
                }
            }

            // Consulta 3
            System.out.println("\nConsulta 3: moléculas con logP < 0 ");
            String sqlLogp = "SELECT molecule_id, logp FROM molecule WHERE logp < 0 LIMIT 10;";
            try (PreparedStatement ps = conn.prepareStatement(sqlLogp)) {
                try (ResultSet r3 = ps.executeQuery()) {
                    while (r3.next()) {
                        System.out.println("MolID: " + r3.getString("molecule_id")
                                + ", logP: " + r3.getFloat("logp"));
                    }
                }
            }

            // Consulta 4
            System.out.println("\n Consulta 4: moléculas con actividad > 0.5 y peso < 200 ");
            String sqlExtra = "SELECT molecule_id, activity, mweight FROM molecule WHERE activity > ? AND mweight < ? LIMIT 10;";
            try (PreparedStatement ps = conn.prepareStatement(sqlExtra)) {
                ps.setFloat(1, 0.5f);
                ps.setFloat(2, 200f);
                try (ResultSet r4 = ps.executeQuery()) {
                    while (r4.next()) {
                        System.out.println("MolID: " + r4.getString("molecule_id")
                                + ", Actividad: " + r4.getFloat("activity")
                                + ", Peso: " + r4.getFloat("mweight"));
                    }
                }
            }

        } catch (SQLException e) {
            System.err.println(" Error en la conexión o consulta: " + e.getMessage());
        }
    }
}
