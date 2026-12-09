package modulo5;

import java.io.*;
import java.util.ArrayList;

public class Lanzador {

    public static void lanzar(String ruta) {

        File fichero = new File(ruta);

        if (!fichero.exists() || !fichero.isFile()) {
            System.out.println("El fichero no existe.");
            return;
        }

        String[] vocales = {"a", "e", "i", "o", "u"};

        String java = System.getProperty("java.home")
                + File.separator + "bin"
                + File.separator + "java";

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            java += ".exe";
        }

        String classpath = System.getProperty("java.class.path");

        ruta = fichero.getAbsolutePath();

        File carpeta = new File("resultados");
        File secuencial = new File(carpeta, "secuencial");
        File concurrente = new File(carpeta, "concurrente");

        secuencial.mkdirs();
        concurrente.mkdirs();

        System.out.println("\nANALISIS DEL FICHERO");
        System.out.println("Fichero: " + ruta);
        System.out.println("Procesos lanzados: 5");

        // EJECUCION SECUENCIAL

        System.out.println("\n--- EJECUCION SECUENCIAL ---");

        long inicio = System.nanoTime();

        boolean correctoSecuencial = true;

        for (String vocal : vocales) {

            int codigo = ejecutarProceso(
                    java, classpath, ruta, vocal, secuencial);

            System.out.println(vocal.toUpperCase()
                    + " -> Codigo de salida: " + codigo);

            if (codigo != 0) {
                correctoSecuencial = false;
            }
        }

        long tiempoSecuencial = System.nanoTime() - inicio;

        // EJECUCION CONCURRENTE

        System.out.println("\n--- EJECUCION CONCURRENTE ---");

        inicio = System.nanoTime();

        Process[] procesos = new Process[5];

        boolean correctoConcurrente = true;

        // Lanzamos los cinco procesos antes de esperar.
        for (int i = 0; i < vocales.length; i++) {

            procesos[i] = iniciarProceso(
                    java, classpath, ruta, vocales[i], concurrente);

            if (procesos[i] == null) {
                correctoConcurrente = false;
            }
        }

        // Ahora esperamos a que terminen.
        for (int i = 0; i < procesos.length; i++) {

            if (procesos[i] != null) {

                try {

                    int codigo = procesos[i].waitFor();

                    System.out.println(vocales[i].toUpperCase()
                            + " -> Codigo de salida: " + codigo);

                    if (codigo != 0) {
                        correctoConcurrente = false;
                    }

                } catch (InterruptedException e) {

                    System.out.println("Espera interrumpida.");
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }

        long tiempoConcurrente = System.nanoTime() - inicio;

        // COMPROBACION DE RESULTADOS

        System.out.println("\n--- RESULTADOS ---");

        boolean coinciden = true;

        for (String vocal : vocales) {

            int resultadoSecuencial = leerResultado(
                    secuencial, vocal);

            int resultadoConcurrente = leerResultado(
                    concurrente, vocal);

            System.out.println("\nVocal " + vocal.toUpperCase());

            System.out.println("Resultado secuencial: "
                    + resultadoSecuencial);

            System.out.println("Resultado concurrente: "
                    + resultadoConcurrente);

            if (resultadoSecuencial != resultadoConcurrente
                    || resultadoSecuencial == -1) {

                coinciden = false;
            }
        }

        // COMPARACION DE TIEMPOS

        System.out.println("\n--- COMPARACION DE TIEMPOS ---");

        System.out.println("Tiempo secuencial: "
                + tiempoSecuencial / 1000000 + " ms");

        System.out.println("Tiempo concurrente: "
                + tiempoConcurrente / 1000000 + " ms");

        System.out.println("\nEstado de la operacion: ");

        if (correctoSecuencial && correctoConcurrente && coinciden) {
            System.out.println("COMPLETADA");
            System.out.println("Los resultados coinciden.");
        } else {
            System.out.println("CON ERRORES");
            System.out.println("Revisa los ficheros de errores.");
        }

        System.out.println("\nLa ejecucion concurrente no siempre "
                + "es mas rapida. Depende del coste de crear procesos, "
                + "del tamaño del fichero y de los recursos disponibles.");
    }

    private static int ejecutarProceso(String java,
                                       String classpath,
                                       String ruta,
                                       String vocal,
                                       File carpeta) {

        Process proceso = iniciarProceso(
                java, classpath, ruta, vocal, carpeta);

        if (proceso == null) {
            return -1;
        }

        try {
            return proceso.waitFor();

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            return -1;
        }
    }

    private static Process iniciarProceso(String java,
                                          String classpath,
                                          String ruta,
                                          String vocal,
                                          File carpeta) {

        try {

            File resultado = new File(carpeta,
                    "Resultado_" + vocal.toUpperCase() + ".txt");

            File error = new File(carpeta,
                    "Errores_" + vocal.toUpperCase() + ".txt");

            // Evitamos utilizar resultados antiguos.
            resultado.delete();
            error.delete();

            ArrayList<String> comando = new ArrayList<>();

            comando.add(java);
            comando.add("-cp");
            comando.add(classpath);
            comando.add("modulo5.ProcesadorFicheros");
            comando.add(ruta);
            comando.add(vocal);
            comando.add(resultado.getAbsolutePath());

            ProcessBuilder pb = new ProcessBuilder(comando);

            pb.redirectError(error);

            return pb.start();

        } catch (IOException e) {

            System.out.println("Error al iniciar el proceso: "
                    + e.getMessage());

            return null;
        }
    }

    private static int leerResultado(File carpeta, String vocal) {

        File resultado = new File(carpeta,
                "Resultado_" + vocal.toUpperCase() + ".txt");

        if (!resultado.exists()) {
            return -1;
        }

        try (BufferedReader lector =
                     new BufferedReader(new FileReader(resultado))) {

            lector.readLine();

            String linea = lector.readLine();

            if (linea != null) {
                return Integer.parseInt(linea);
            }

        } catch (IOException | NumberFormatException e) {

            System.out.println("Error leyendo el resultado de " + vocal);
        }

        return -1;
    }
}