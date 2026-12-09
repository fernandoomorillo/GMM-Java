package modulo2;

import java.io.BufferedReader;
import java.io.File;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Scanner;

public class Comandos {

    public static void ejecutarComandos(Scanner teclado) {

        String sistema = System.getProperty("os.name").toLowerCase();

        if (sistema.contains("win")) {
            sistema = "windows";
        } else if (sistema.contains("linux")) {
            sistema = "linux";
        } else {
            System.out.println("Sistema operativo no compatible.");
            return;
        }

        System.out.println("\nDIRECTORIO DE TRABAJO:");
        System.out.println("Introduce una ruta o pulsa ENTER para utilizar la actual.");

        String ruta = teclado.nextLine();

        File directorio;

        if (ruta.isEmpty()) {
            directorio = new File(System.getProperty("user.dir"));
        } else {
            directorio = new File(ruta);
        }

        if (!directorio.exists() || !directorio.isDirectory()
                || !directorio.canRead()) {

            System.out.println("Directorio no valido.");
            return;
        }

        System.out.println("\nDIRECTORIO: " + directorio.getAbsolutePath());

        int opcion;

        do {

            System.out.println("\n--- EJECUTOR DE COMANDOS ---");
            System.out.println("[1] Listar archivos");
            System.out.println("[2] Informacion de red");
            System.out.println("[3] Nombre del equipo");
            System.out.println("[4] Version de Java");
            System.out.println("[5] Ejecutar clase Java");
            System.out.println("[0] Volver");

            System.out.print("Selecciona una opcion: ");

            try {

                opcion = Integer.parseInt(teclado.nextLine());

            } catch (NumberFormatException e) {

                System.out.println("Debes introducir un numero.");
                continue;
            }

            ArrayList<String> comando = new ArrayList<>();

            switch (opcion) {

                case 1:

                    if (sistema.equals("windows")) {
                        comando.add("cmd.exe");
                        comando.add("/c");
                        comando.add("dir");
                    } else {
                        comando.add("ls");
                        comando.add("-la");
                    }

                    break;

                case 2:

                    if (sistema.equals("windows")) {
                        comando.add("ipconfig");
                    } else {
                        comando.add("ip");
                        comando.add("addr");
                    }

                    break;

                case 3:

                    comando.add("hostname");
                    break;

                case 4:

                    comando.add("java");
                    comando.add("-version");
                    break;

                case 5:

                    System.out.print("Nombre de la clase Java: ");

                    String clase = teclado.nextLine();

                    comando.add("java");
                    comando.add("-cp");

                    String classpath = System.getProperty("java.class.path");

                    String[] rutas = classpath.split(
                            java.util.regex.Pattern.quote(File.pathSeparator));

                    StringBuilder rutaCompleta = new StringBuilder();

                    for (String elemento : rutas) {

                        if (rutaCompleta.length() > 0) {
                            rutaCompleta.append(File.pathSeparator);
                        }

                        File archivo = new File(elemento);

                        if (!archivo.isAbsolute()) {
                            archivo = new File(System.getProperty("user.dir"), elemento);
                        }

                        rutaCompleta.append(archivo.getAbsolutePath());
                    }

                    comando.add(rutaCompleta.toString());
                    comando.add(clase);

                    break;

                case 0:

                    System.out.println("Volviendo al menu principal...");
                    continue;

                default:

                    System.out.println("Opcion no valida.");
                    continue;
            }

            ProcessBuilder pb = new ProcessBuilder(comando);

            pb.directory(directorio);
            pb.redirectErrorStream(true);

            System.out.println("\nComando ejecutado: " + comando);

            try {

                Process proceso = pb.start();

                BufferedReader salida = new BufferedReader(
                        new InputStreamReader(proceso.getInputStream()));

                String linea;

                while ((linea = salida.readLine()) != null) {
                    System.out.println(linea);
                }

                int resultado = proceso.waitFor();

                if (resultado == 0) {

                    System.out.println("\nComando ejecutado correctamente.");

                } else {

                    System.out.println("\nEl proceso ha terminado con errores.");
                    System.out.println("Codigo de salida: " + resultado);
                }

            } catch (java.io.IOException e) {

                System.out.println("\nERROR: No se ha podido iniciar el programa.");
                System.out.println(e.getMessage());

            } catch (InterruptedException e) {

                System.out.println("\nERROR: Ejecucion interrumpida.");

                Thread.currentThread().interrupt();
                return;
            }

        } while (true);
    }
}