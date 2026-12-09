package modulo8;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class Registros {

    private static final String CARPETA = "registros";
    private static final String ARCHIVO = "ejecuciones.txt";

    // Guarda un registro en el fichero
    public static void registrar(String modulo, String mensaje) {

        File carpeta = new File(CARPETA);

        if (!carpeta.exists()) {
            carpeta.mkdirs();
        }

        File archivo = new File(carpeta, ARCHIVO);

        String fecha = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")
        );

        String registro = "[" + fecha + "] "
                + "[" + modulo + "] "
                + mensaje
                + System.lineSeparator();

        try (FileWriter escritor = new FileWriter(archivo, true)) {

            escritor.write(registro);

        } catch (IOException e) {

            System.out.println("Error al guardar el registro: "
                    + e.getMessage());
        }
    }

    // Consulta todos los registros guardados
    public static void consultar() {

        File archivo = new File(CARPETA, ARCHIVO);
        System.out.println("HISTORIAL DE EJECUCIONES");

        if (!archivo.exists()) {

            System.out.println("Todavia no existen registros.");

            return;
        }

        try {

            List<String> lineas = Files.readAllLines(
                    archivo.toPath(),
                    StandardCharsets.UTF_8
            );

            if (lineas.isEmpty()) {

                System.out.println("El historial esta vacio.");

            } else {

                for (String linea : lineas) {
                    System.out.println(linea);
                }
            }

        } catch (IOException e) {

            System.out.println("Error al consultar los registros: "
                    + e.getMessage());
        }
    }
}