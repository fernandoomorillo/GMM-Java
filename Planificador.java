package modulo7;

import java.util.ArrayList;
import java.util.Scanner;

public class Planificador {

    // Se conserva este metodo para poder llamarlo desde versiones anteriores de Main.
    public static void planificar() {
        planificar(new Scanner(System.in));
    }

    // Recomendado: reutilizar el Scanner de Main para evitar problemas de lectura.
    public static void planificar(Scanner teclado) {
        ArrayList<Proceso> procesos = new ArrayList<Proceso>();
        System.out.println("\nSIMULADOR DE ALGORITMOS DE PLANIFICACION DE CPU");

        int cantidad = leerEntero(teclado, "Numero de procesos: ");
        while (cantidad <= 0) {
            System.out.println("Debe introducir al menos un proceso.");
            cantidad = leerEntero(teclado, "Numero de procesos: ");
        }

        for (int i = 0; i < cantidad; i++) {
            System.out.println("\nPROCESO " + (i + 1));
            String id;
            do {
                System.out.print("Identificador: ");
                id = teclado.nextLine().trim();
                if (id.isEmpty()) System.out.println("El identificador no puede estar vacio.");
                else if (existeId(procesos, id)) {
                    System.out.println("Ese identificador ya existe.");
                    id = "";
                }
            } while (id.isEmpty());

            int llegada = leerEntero(teclado, "Tiempo de llegada (>= 0): ");
            while (llegada < 0) {
                System.out.println("El tiempo de llegada no puede ser negativo.");
                llegada = leerEntero(teclado, "Tiempo de llegada (>= 0): ");
            }
            int rafaga = leerEntero(teclado, "Rafaga de CPU (> 0): ");
            while (rafaga <= 0) {
                System.out.println("La rafaga debe ser mayor que cero.");
                rafaga = leerEntero(teclado, "Rafaga de CPU (> 0): ");
            }
            int prioridad = leerEntero(teclado, "Prioridad (1 es la mas alta): ");
            while (prioridad <= 0) {
                System.out.println("La prioridad debe ser mayor que cero.");
                prioridad = leerEntero(teclado, "Prioridad (1 es la mas alta): ");
            }
            procesos.add(new Proceso(id, llegada, rafaga, prioridad));
        }

        int opcion = -1;
        while (opcion != 0) {
            mostrarMenu();
            opcion = leerEntero(teclado, "Selecciona una opcion: ");
            if (opcion >= 1 && opcion <= 6) {
                int quantum = 1;
                if (opcion == 6) quantum = leerQuantum(teclado);
                ejecutarYMostrar(procesos, opcion, quantum);
            } else if (opcion == 7) {
                int quantum = leerQuantum(teclado);
                comparar(procesos, quantum);
            } else if (opcion != 0) {
                System.out.println("Opcion no valida.");
            }
        }
    }

    private static void mostrarMenu() {
        System.out.println("\n--- MENU DE PLANIFICACION ---");
        System.out.println("[1] FCFS (primero en llegar, primero en ejecutarse)");
        System.out.println("[2] SJF (trabajo mas corto, sin expropiacion)");
        System.out.println("[3] SRTF (menor tiempo restante, con expropiacion)");
        System.out.println("[4] Prioridades sin expropiacion");
        System.out.println("[5] Prioridades con expropiacion");
        System.out.println("[6] Round Robin");
        System.out.println("[7] Comparar los seis algoritmos");
        System.out.println("[0] Volver al menu principal");
    }

    private static int leerQuantum(Scanner teclado) {
        int quantum = leerEntero(teclado, "Quantum (mayor que cero): ");
        while (quantum <= 0) {
            System.out.println("El quantum debe ser mayor que cero.");
            quantum = leerEntero(teclado, "Quantum (mayor que cero): ");
        }
        return quantum;
    }

    private static int leerEntero(Scanner teclado, String mensaje) {
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.nextLine();
            try {
                return Integer.parseInt(texto.trim());
            } catch (NumberFormatException e) {
                System.out.println("Introduce un numero entero valido.");
            }
        }
    }

    private static boolean existeId(ArrayList<Proceso> procesos, String id) {
        for (Proceso p : procesos) if (p.id.equals(id)) return true;
        return false;
    }

    private static void ejecutarYMostrar(ArrayList<Proceso> procesos, int opcion, int quantum) {
        String[] nombres = {"", "FCFS", "SJF", "SRTF", "Prioridades sin expropiacion",
                "Prioridades con expropiacion", "Round Robin"};
        System.out.println("\nEJECUTANDO: " + nombres[opcion]);
        Algoritmos.Resultado resultado = Algoritmos.ejecutar(procesos, opcion, quantum);
        Algoritmos.mostrarGantt(resultado);
        Algoritmos.mostrarResultados(resultado);
    }

    private static void comparar(ArrayList<Proceso> procesos, int quantum) {
        System.out.println("\nCOMPARACION DE ALGORITMOS");
        System.out.printf("%-30s %12s %12s %16s %12s%n",
                "Algoritmo", "Espera media", "Retorno medio", "Respuesta media", "Cambios");
        String[] nombres = {"", "FCFS", "SJF", "SRTF", "Prioridades sin expropiacion",
                "Prioridades con expropiacion", "Round Robin"};
        for (int i = 1; i <= 6; i++) {
            Algoritmos.Resultado r = Algoritmos.ejecutar(procesos, i, quantum);
            double espera = 0, retorno = 0, respuesta = 0;
            for (Proceso p : r.procesos) {
                espera += p.getEspera();
                retorno += p.getRetorno();
                respuesta += p.getRespuesta();
            }
            int n = r.procesos.size();
            System.out.printf("%-30s %12.2f %12.2f %16.2f %12d%n",
                    nombres[i], espera / n, retorno / n, respuesta / n, r.cambios);
        }
        System.out.println("\nNo existe un algoritmo optimo para todos los escenarios; los resultados dependen de las cargas de trabajo.");
    }
}
