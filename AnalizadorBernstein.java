package modulo6;

import java.util.ArrayList;
import java.util.Scanner;

public class AnalizadorBernstein {

    public static void analizar(Scanner teclado) {

        ArrayList<String> tareas = new ArrayList<>();
        ArrayList<ArrayList<String>> lecturas = new ArrayList<>();
        ArrayList<ArrayList<String>> escrituras = new ArrayList<>();

        int cantidad;

        System.out.println("\nANALIZADOR DE BERNSTEIN");

        // NUMERO DE TAREAS

        while (true) {

            try {
                System.out.print("Numero de tareas (minimo 4): ");
                cantidad = Integer.parseInt(teclado.nextLine());

                if (cantidad >= 4) {
                    break;
                }

                System.out.println("Debes introducir al menos 4 tareas.");

            } catch (NumberFormatException e) {
                System.out.println("Introduce un numero valido.");
            }
        }

        // DEFINICION DE TAREAS

        for (int i = 0; i < cantidad; i++) {

            System.out.println("\nTAREA " + (i + 1));

            String identificador;

            while (true) {

                System.out.print("Identificador: ");
                identificador = teclado.nextLine().trim();

                if (identificador.isEmpty()) {
                    System.out.println("El identificador no puede estar vacio.");
                } else if (tareas.contains(identificador)) {
                    System.out.println("Ese identificador ya existe.");
                } else {
                    break;
                }
            }

            tareas.add(identificador);

            System.out.print("Variables que lee (separadas por comas): ");
            String lectura = teclado.nextLine();

            ArrayList<String> listaLecturas = convertirLista(lectura);

            lecturas.add(listaLecturas);

            System.out.print("Variables que escribe (separadas por comas): ");
            String escritura = teclado.nextLine();

            ArrayList<String> listaEscrituras = convertirLista(escritura);

            escrituras.add(listaEscrituras);
        }

        // MATRIZ DE COMPATIBILIDAD

        System.out.println("\nMATRIZ DE COMPATIBILIDAD");

        System.out.print("       ");

        for (String tarea : tareas) {
            System.out.printf("%-10s", tarea);
        }

        System.out.println();

        for (int i = 0; i < cantidad; i++) {

            System.out.printf("%-7s", tareas.get(i));

            for (int j = 0; j < cantidad; j++) {

                if (i == j) {
                    System.out.printf("%-10s", "-");
                } else {

                    boolean compatible = comprobarCompatibilidad(
                            lecturas.get(i),
                            escrituras.get(i),
                            lecturas.get(j),
                            escrituras.get(j));

                    if (compatible) {
                        System.out.printf("%-10s", "SI");
                    } else {
                        System.out.printf("%-10s", "NO");
                    }
                }
            }

            System.out.println();
        }

        // ANALISIS DE DEPENDENCIAS

        System.out.println("\nANALISIS DE DEPENDENCIAS");

        ArrayList<String> grafo = new ArrayList<>();

        for (int i = 0; i < cantidad; i++) {

            for (int j = i + 1; j < cantidad; j++) {

                boolean dependencia = false;

                System.out.println("\n"
                        + tareas.get(i) + " y " + tareas.get(j));

                // RAW: Pi escribe y Pj lee.

                ArrayList<String> raw = interseccion(
                        escrituras.get(i), lecturas.get(j));

                if (!raw.isEmpty()) {
                    System.out.println("RAW: " + raw
                            + " (Pi escribe y Pj lee).");
                    dependencia = true;
                }

                // WAR: Pi lee y Pj escribe.

                ArrayList<String> war = interseccion(
                        lecturas.get(i), escrituras.get(j));

                if (!war.isEmpty()) {
                    System.out.println("WAR: " + war
                            + " (Pi lee y Pj escribe).");
                    dependencia = true;
                }

                // WAW: Pi escribe y Pj escribe.

                ArrayList<String> waw = interseccion(
                        escrituras.get(i), escrituras.get(j));

                if (!waw.isEmpty()) {
                    System.out.println("WAW: " + waw
                            + " (ambas tareas escriben).");
                    dependencia = true;
                }

                if (dependencia) {

                    System.out.println("Tareas incompatibles.");

                    grafo.add(tareas.get(i) + " -> " + tareas.get(j));

                } else {

                    System.out.println("Tareas compatibles.");
                }
            }
        }

        // GRAFO DE DEPENDENCIAS

        System.out.println("\nGRAFO DE DEPENDENCIAS");

        if (grafo.isEmpty()) {

            System.out.println("No existen dependencias.");

        } else {

            for (String arista : grafo) {
                System.out.println(arista);
            }
        }

        System.out.println("\nAnalisis finalizado.");
    }

    // CONVIERTE EL TEXTO INTRODUCIDO EN UNA LISTA DE VARIABLES.

    private static ArrayList<String> convertirLista(String texto) {

        ArrayList<String> lista = new ArrayList<>();

        String[] variables = texto.split(",");

        for (String variable : variables) {

            String nombre = variable.trim();

            if (!nombre.isEmpty() && !lista.contains(nombre)) {
                lista.add(nombre);
            }
        }

        return lista;
    }

    // COMPRUEBA LAS TRES CONDICIONES DE BERNSTEIN.

    private static boolean comprobarCompatibilidad(
            ArrayList<String> lectura1,
            ArrayList<String> escritura1,
            ArrayList<String> lectura2,
            ArrayList<String> escritura2) {

        boolean condicion1 = interseccion(
                escritura1, lectura2).isEmpty();

        boolean condicion2 = interseccion(
                lectura1, escritura2).isEmpty();

        boolean condicion3 = interseccion(
                escritura1, escritura2).isEmpty();

        return condicion1 && condicion2 && condicion3;
    }

    // DEVUELVE LAS VARIABLES QUE APARECEN EN AMBAS LISTAS.

    private static ArrayList<String> interseccion(
            ArrayList<String> lista1,
            ArrayList<String> lista2) {

        ArrayList<String> resultado = new ArrayList<>();

        for (String variable : lista1) {

            if (lista2.contains(variable)
                    && !resultado.contains(variable)) {

                resultado.add(variable);
            }
        }

        return resultado;
    }
}