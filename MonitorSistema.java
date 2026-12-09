package modulo1;

import java.util.Map;

public class MonitorSistema {

    public static void mostrarInformacion() {

        System.out.println("\nMODULO 1: INFORMACION DEL SISTEMA");

        // SISTEMA OPERATIVO

        String sistema = System.getProperty("os.name").toLowerCase();

        System.out.println("\nSISTEMA OPERATIVO");

        System.out.println("Nombre: " + System.getProperty("os.name"));
        System.out.println("Version: " + System.getProperty("os.version"));
        System.out.println("Arquitectura: " + System.getProperty("os.arch"));

        // INFORMACION DE JAVA

        System.out.println("\nINFORMACION DE JAVA");

        System.out.println("Version: " + System.getProperty("java.version"));
        System.out.println("Directorio de trabajo: " + System.getProperty("user.dir"));
        System.out.println("Directorio personal: " + System.getProperty("user.home"));
        System.out.println("Directorio temporal: " + System.getProperty("java.io.tmpdir"));

        // MEMORIA Y PROCESADORES

        Runtime runtime = Runtime.getRuntime();

        System.out.println("\nINFORMACION DE LA JVM");

        System.out.println("Procesadores disponibles: "
                + runtime.availableProcessors());

        System.out.println("Memoria total: "
                + runtime.totalMemory() / (1024 * 1024) + " MB");

        System.out.println("Memoria libre: "
                + runtime.freeMemory() / (1024 * 1024) + " MB");

        System.out.println("Memoria maxima: "
                + runtime.maxMemory() / (1024 * 1024) + " MB");

        System.out.println("Estas cantidades corresponden a la memoria gestionada por la JVM.");

        // VARIABLES DE ENTORNO

        Map<String, String> variables = new ProcessBuilder().environment();

        System.out.println("\nVARIABLES DE ENTORNO");

        System.out.println("PATH: " + variables.get("PATH"));
        System.out.println("JAVA_HOME: " + variables.get("JAVA_HOME"));

        if (sistema.contains("win")) {

            System.out.println("TEMP: " + variables.get("TEMP"));
            System.out.println("TMP: " + variables.get("TMP"));

        } else if (sistema.contains("linux")) {

            System.out.println("HOME: " + variables.get("HOME"));

        }

        // IDENTIFICACION MULTIPLATAFORMA

        System.out.println("\nIDENTIFICACION DEL SISTEMA");

        if (sistema.contains("win")) {

            System.out.println("Sistema detectado: Windows");

        } else if (sistema.contains("linux")) {

            System.out.println("Sistema detectado: Linux");

        } else {

            System.out.println("Sistema operativo no soportado para comandos especificos.");

        }
    }
}