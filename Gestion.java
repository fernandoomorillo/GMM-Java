package modulo4;

import java.util.Scanner;
import java.io.*;
import java.util.ArrayList;

import modulo8.Registros;

public class Gestion {

    public static void gestionar() {

        String java = System.getProperty("java.home") + "/bin/java";

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            java += ".exe";
        }

        String ruta = System.getProperty("java.class.path");

        File carpeta = new File("registros");

        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        // M4.1 CAPTURA DE SALIDA ESTANDAR

        System.out.println("\n--- M4.1 SALIDA ESTANDAR ---");

        try {

            ProcessBuilder pb = new ProcessBuilder("hostname");
            Process proceso = pb.start();

            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(proceso.getInputStream()));

            String linea;
            StringBuilder resultado = new StringBuilder();

            while ((linea = lector.readLine()) != null) {
                System.out.println(linea);
                resultado.append(linea).append(" ");
            }

            int codigo = proceso.waitFor();

            Registros.registrar("MODULO 4 - M4.1",
                    "Captura de salida estandar. Resultado: "
                            + resultado + " | Codigo: " + codigo);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.1",
                    "ERROR: " + e.getMessage());
        }


        // M4.2 CAPTURA DE ERRORES

        System.out.println("\n--- M4.2 CAPTURA DE ERRORES ---");

        try {

            ArrayList<String> comando = new ArrayList<>();
            comando.add(java);
            comando.add("-cp");
            comando.add(ruta);
            comando.add("modulo4.EcoLector");
            comando.add("error");

            Process proceso = new ProcessBuilder(comando).start();

            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(proceso.getErrorStream()));

            String linea;
            StringBuilder errores = new StringBuilder();

            while ((linea = lector.readLine()) != null) {
                System.out.println("ERROR: " + linea);
                errores.append(linea).append(" ");
            }

            int codigo = proceso.waitFor();

            Registros.registrar("MODULO 4 - M4.2",
                    "Captura de errores. Mensaje: "
                            + errores + " | Codigo: " + codigo);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.2",
                    "ERROR: " + e.getMessage());
        }


        // M4.3 COMBINACION DE FLUJOS

        System.out.println("\n--- M4.3 COMBINACION DE FLUJOS ---");

        try {

            ArrayList<String> comando = new ArrayList<>();
            comando.add(java);
            comando.add("-cp");
            comando.add(ruta);
            comando.add("modulo4.EcoLector");
            comando.add("error");

            ProcessBuilder pb = new ProcessBuilder(comando);

            pb.redirectErrorStream(true);

            Process proceso = pb.start();

            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(proceso.getInputStream()));

            String linea;
            StringBuilder resultado = new StringBuilder();

            while ((linea = lector.readLine()) != null) {
                System.out.println(linea);
                resultado.append(linea).append(" ");
            }

            int codigo = proceso.waitFor();

            Registros.registrar("MODULO 4 - M4.3",
                    "Combinacion de flujos. Resultado: "
                            + resultado + " | Codigo: " + codigo);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.3",
                    "ERROR: " + e.getMessage());
        }


        // M4.4 REGISTRO EN FICHEROS

        System.out.println("\n--- M4.4 REGISTRO EN FICHEROS ---");

        try {

            File salida = new File(carpeta, "salida.txt");
            File errores = new File(carpeta, "errores.txt");

            // SOBRESCRIBIR FICHERO

            ProcessBuilder pb1 = new ProcessBuilder("hostname");
            pb1.redirectOutput(salida);
            pb1.start().waitFor();

            // AÑADIR INFORMACION

            ProcessBuilder pb2 = new ProcessBuilder("hostname");
            pb2.redirectOutput(ProcessBuilder.Redirect.appendTo(salida));
            pb2.start().waitFor();

            // GUARDAR ERRORES

            ArrayList<String> comando = new ArrayList<>();
            comando.add(java);
            comando.add("-cp");
            comando.add(ruta);
            comando.add("modulo4.EcoLector");
            comando.add("error");

            ProcessBuilder pb3 = new ProcessBuilder(comando);
            pb3.redirectError(errores);

            pb3.start().waitFor();

            System.out.println("Archivos guardados en: "
                    + carpeta.getAbsolutePath());

            Registros.registrar("MODULO 4 - M4.4",
                    "Ficheros salida.txt y errores.txt generados correctamente.");

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.4",
                    "ERROR: " + e.getMessage());
        }


        // M4.5 COMUNICACION PADRE-HIJO

        System.out.println("\n--- M4.5 COMUNICACION PADRE-HIJO ---");

        try {

            ArrayList<String> comando = new ArrayList<>();
            comando.add(java);
            comando.add("-cp");
            comando.add(ruta);
            comando.add("modulo4.EcoLector");

            Process proceso = new ProcessBuilder(comando).start();

            PrintWriter escritor = new PrintWriter(proceso.getOutputStream());

            escritor.println("Hola, soy el proceso principal.");
            escritor.println("Este mensaje lo envia el proceso padre.");
            escritor.println("FIN");
            escritor.close();

            BufferedReader lector = new BufferedReader(
                    new InputStreamReader(proceso.getInputStream()));

            String linea;
            StringBuilder resultado = new StringBuilder();

            while ((linea = lector.readLine()) != null) {
                System.out.println(linea);
                resultado.append(linea).append(" ");
            }

            int codigo = proceso.waitFor();

            Registros.registrar("MODULO 4 - M4.5",
                    "Comunicacion padre-hijo. Resultado: "
                            + resultado + " | Codigo: " + codigo);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.5",
                    "ERROR: " + e.getMessage());
        }


        // M4.6 HERENCIA DE CONSOLA

        System.out.println("\n--- M4.6 HERENCIA DE CONSOLA ---");

        try {

            ArrayList<String> comando = new ArrayList<>();
            comando.add(java);
            comando.add("-cp");
            comando.add(ruta);
            comando.add("modulo4.EcoLector");
            comando.add("consola");

            ProcessBuilder pb = new ProcessBuilder(comando);

            pb.inheritIO();

            int codigo = pb.start().waitFor();

            Registros.registrar("MODULO 4 - M4.6",
                    "Herencia de consola ejecutada. Codigo: " + codigo);

        } catch (Exception e) {

            System.out.println("Error: " + e.getMessage());

            Registros.registrar("MODULO 4 - M4.6",
                    "ERROR: " + e.getMessage());
        }
    }
}


// CLASE AUXILIAR ECOLECTOR

class EcoLector {

    public static void main(String[] args) {

        if (args.length > 0 && args[0].equals("error")) {

            System.err.println("Este es un error de prueba.");

        } else if (args.length > 0 && args[0].equals("consola")) {

            System.out.println(
                    "El proceso hijo utiliza la consola del padre.");

        } else {

            Scanner lector = new Scanner(System.in);

            while (lector.hasNextLine()) {

                String texto = lector.nextLine();

                if (texto.equals("FIN")) {
                    break;
                }

                System.out.println("Mensaje recibido: " + texto);
            }

            lector.close();
        }
    }
}