package modulo3;

import java.util.ArrayList;
import java.util.concurrent.TimeUnit;
import java.time.LocalDateTime;

public class Procesos {

    public static void ejecutarProcesos() {

        ArrayList<String> historial = new ArrayList<>();

        String java = System.getProperty("java.home")
                + "/bin/java";

        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            java += ".exe";
        }

        String ruta = System.getProperty("java.class.path");

        // PROCESO 1: EJECUCION CORRECTA

        ArrayList<String> comando1 = new ArrayList<>();
        comando1.add("hostname");

        ejecutar(comando1, 5, historial);

        // PROCESO 2: CONSULTAR JAVA

        ArrayList<String> comando2 = new ArrayList<>();
        comando2.add(java);
        comando2.add("-version");

        ejecutar(comando2, 5, historial);

        // PROCESO 3: EJECUTABLE INEXISTENTE

        ArrayList<String> comando3 = new ArrayList<>();
        comando3.add("programa_inexistente");

        ejecutar(comando3, 5, historial);

        // PROCESO 4: DEVUELVE CODIGO DE ERROR

        ArrayList<String> comando4 = new ArrayList<>();
        comando4.add(java);
        comando4.add("-cp");
        comando4.add(ruta);
        comando4.add("modulo3.ProcesoAuxiliar");
        comando4.add("error");

        ejecutar(comando4, 5, historial);

        // PROCESO 5: SUPERA EL TIEMPO MAXIMO

        ArrayList<String> comando5 = new ArrayList<>();
        comando5.add(java);
        comando5.add("-cp");
        comando5.add(ruta);
        comando5.add("modulo3.ProcesoAuxiliar");
        comando5.add("dormir");

        ejecutar(comando5, 2, historial);

        // PROCESO 6: FINALIZA CORRECTAMENTE

        ArrayList<String> comando6 = new ArrayList<>();
        comando6.add(java);
        comando6.add("-cp");
        comando6.add(ruta);
        comando6.add("modulo3.ProcesoAuxiliar");
        comando6.add("correcto");

        ejecutar(comando6, 5, historial);

        // MOSTRAR HISTORIAL

        System.out.println("\nHISTORIAL DE PROCESOS");

        for (String registro : historial) {
            System.out.println(registro);
        }
    }

    private static void ejecutar(ArrayList<String> comando,
                                 int tiempo,
                                 ArrayList<String> historial) {

        long inicio = System.currentTimeMillis();

        String horaInicio = LocalDateTime.now().toString();

        String estado = "";
        int codigo = -1;
        long id = -1;

        System.out.println("\nEjecutando: " + comando);

        try {

            ProcessBuilder pb = new ProcessBuilder(comando);

            pb.inheritIO();

            Process proceso = pb.start();

            id = proceso.pid();

            // ESPERA LIMITADA

            if (proceso.waitFor(tiempo, TimeUnit.SECONDS)) {

                codigo = proceso.exitValue();

                if (codigo == 0) {

                    estado = "COMPLETADO";

                } else {

                    estado = "ERROR";
                }

            } else {

                // CANCELACION DEL PROCESO

                System.out.println("El proceso supera el tiempo permitido.");

                estado = "TIMEOUT";

                System.out.println("Intentando cancelar el proceso...");

                proceso.destroy();

                if (!proceso.waitFor(1, TimeUnit.SECONDS)) {

                    System.out.println("Forzando finalizacion...");

                    proceso.destroyForcibly();

                    proceso.waitFor();
                }

                codigo = proceso.exitValue();

                System.out.println("Proceso cancelado.");
            }

        } catch (java.io.IOException e) {

            estado = "ERROR AL INICIAR";

            System.out.println("No se pudo iniciar el proceso.");

        } catch (InterruptedException e) {

            estado = "CANCELADO";

            Thread.currentThread().interrupt();

            System.out.println("Ejecucion interrumpida.");

        }

        long fin = System.currentTimeMillis();

        String horaFin = LocalDateTime.now().toString();

        long duracion = fin - inicio;

        // REGISTRAR RESULTADO

        String registro = "ID: " + id
                + " | Comando: " + comando
                + " | Inicio: " + horaInicio
                + " | Fin: " + horaFin
                + " | Duracion: " + duracion + " ms"
                + " | Codigo: " + codigo
                + " | Estado: " + estado;

        historial.add(registro);

        System.out.println("Estado: " + estado);
        System.out.println("Duracion: " + duracion + " ms");
    }
}


// PROCESO AUXILIAR

class ProcesoAuxiliar {

    public static void main(String[] args) {

        if (args[0].equals("dormir")) {

            try {

                Thread.sleep(10000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();
            }

        } else if (args[0].equals("error")) {

            System.exit(5);

        } else {

            System.out.println("Proceso auxiliar ejecutado correctamente.");

            System.exit(0);
        }
    }
}