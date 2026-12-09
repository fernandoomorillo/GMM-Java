package modulo5;

import java.io.*;
import java.nio.charset.StandardCharsets;

public class ProcesadorFicheros {

    public static void main(String[] args) {

        if (args.length != 3) {
            System.err.println("Error: argumentos incorrectos.");
            System.exit(1);
        }

        String ruta = args[0];
        String vocal = args[1].toLowerCase();
        String resultado = args[2];

        if (vocal.length() != 1
                || "aeiou".indexOf(vocal.charAt(0)) == -1) {

            System.err.println("Error: vocal no valida.");
            System.exit(1);
        }

        char letra = vocal.charAt(0);

        int contador = 0;

        try (BufferedReader lector = new BufferedReader(
                new InputStreamReader(
                        new FileInputStream(ruta),
                        StandardCharsets.UTF_8))) {

            String linea;

            while ((linea = lector.readLine()) != null) {

                for (int i = 0; i < linea.length(); i++) {

                    char caracter = Character.toLowerCase(
                            linea.charAt(i));

                    if (caracter == letra) {
                        contador++;
                    }
                }
            }

            try (PrintWriter escritor = new PrintWriter(
                    new OutputStreamWriter(
                            new FileOutputStream(resultado),
                            StandardCharsets.UTF_8))) {

                escritor.println("Vocal: " + letra);
                escritor.println(contador);
            }

        } catch (IOException e) {

            System.err.println("Error al procesar el fichero: "
                    + e.getMessage());

            System.exit(1);
        }
    }
}