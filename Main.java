import java.util.Scanner;

import modulo1.MonitorSistema;
import modulo2.Comandos;
import modulo3.Procesos;
import modulo4.Gestion;
import modulo5.Lanzador;
import modulo6.AnalizadorBernstein;
import modulo7.Planificador;
import modulo8.Registros;

public class Main {

    public static void main(String[] args) {

        Scanner teclado = new Scanner(System.in);
        int opcion = -1;

        do {
            mostrarMenu();

            System.out.print("\nSeleccione una opcion: ");

            try {
                opcion = Integer.parseInt(teclado.nextLine());

                switch (opcion) {

                    case 1:
                        MonitorSistema.mostrarInformacion();
                        break;

                    case 2:
                        Comandos.ejecutarComandos(teclado);
                        break;

                    case 3:
                        Procesos.ejecutarProcesos();
                        break;

                    case 4:
                        Gestion.gestionar();
                        break;

                    case 5:
                        System.out.print("\nIntroduzca la ruta del fichero: ");
                        String ruta = teclado.nextLine();

                        Lanzador.lanzar(ruta);
                        break;

                    case 6:
                        AnalizadorBernstein.analizar(teclado);
                        break;

                    case 7:
                        Planificador.planificar(teclado);
                        break;

                    case 8:
                        Registros.consultar();
                        break;

                    case 0:
                        System.out.println("\nCerrando GMM-Java...");
                        break;

                    default:
                        System.out.println("\nERROR: Opcion no valida.");
                        break;
                }

            } catch (NumberFormatException e) {

                System.out.println("\nERROR: Debes introducir un numero.");

            } catch (Exception e) {

                System.out.println("\nERROR: " + e.getMessage());

            }

        } while (opcion != 0);

        teclado.close();
    }

    private static void mostrarMenu() {
        System.out.println("GMM-JAVA | GESTOR MULTIPROCESO");

        System.out.println("\nSistema operativo: "
                + System.getProperty("os.name"));

        System.out.println("Version de Java: "
                + System.getProperty("java.version"));

        System.out.println("Procesadores disponibles: "
                + Runtime.getRuntime().availableProcessors());

        System.out.println("\n[1] Informacion del sistema");
        System.out.println("[2] Ejecutor multiplataforma de comandos");
        System.out.println("[3] Control y supervision de procesos");
        System.out.println("[4] Gestion de entrada/salida y logs");
        System.out.println("[5] Procesamiento paralelo de ficheros");
        System.out.println("[6] Analisis de dependencias de Bernstein");
        System.out.println("[7] Simulador de planificacion de CPU");
        System.out.println("[8] Consultar registros de ejecucion");
        System.out.println("[0] Salir");
    }
}