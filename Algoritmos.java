package modulo7;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

public class Algoritmos {

    public static class Tramo {
        String proceso;
        int inicio;
        int fin;

        Tramo(String proceso, int inicio, int fin) {
            this.proceso = proceso;
            this.inicio = inicio;
            this.fin = fin;
        }
    }

    public static class Resultado {
        ArrayList<Proceso> procesos;
        ArrayList<String> gantt;
        ArrayList<Tramo> tramos;
        int cambios;

        Resultado(ArrayList<Proceso> procesos, ArrayList<String> gantt, int cambios) {
            this.procesos = procesos;
            this.gantt = gantt;
            this.tramos = crearTramos(gantt);
            this.cambios = cambios;
        }
    }

    private static final String INACTIVA = "CPU inactiva";

    public static Resultado ejecutar(ArrayList<Proceso> originales, int opcion, int quantum) {
        if (originales == null || originales.isEmpty()) {
            throw new IllegalArgumentException("Debe existir al menos un proceso.");
        }
        if (opcion < 1 || opcion > 6) {
            throw new IllegalArgumentException("Algoritmo no valido.");
        }
        if (opcion == 6 && quantum <= 0) {
            throw new IllegalArgumentException("El quantum debe ser mayor que cero.");
        }

        ArrayList<Proceso> procesos = copiarYOrdenar(originales);
        ArrayList<String> lineaTiempo = new ArrayList<String>();
        int tiempo = 0;
        int terminados = 0;
        Proceso actual = null;

        if (opcion == 6) {
            ArrayList<Proceso> cola = new ArrayList<Proceso>();
            int siguienteLlegada = 0;

            while (terminados < procesos.size()) {
                while (siguienteLlegada < procesos.size()
                        && procesos.get(siguienteLlegada).llegada <= tiempo) {
                    cola.add(procesos.get(siguienteLlegada));
                    siguienteLlegada++;
                }

                if (cola.isEmpty()) {
                    lineaTiempo.add(INACTIVA);
                    tiempo++;
                    continue;
                }

                actual = cola.remove(0);
                if (actual.primeraEjecucion == -1) {
                    actual.primeraEjecucion = tiempo;
                }

                int unidades = 0;
                while (unidades < quantum && actual.restante > 0) {
                    lineaTiempo.add(actual.id);
                    actual.restante--;
                    tiempo++;
                    unidades++;

                    // Los procesos que llegan al final del quantum se encolan
                    // antes de reencolar el proceso que acaba de ejecutarse.
                    while (siguienteLlegada < procesos.size()
                            && procesos.get(siguienteLlegada).llegada <= tiempo) {
                        cola.add(procesos.get(siguienteLlegada));
                        siguienteLlegada++;
                    }
                }

                if (actual.restante == 0) {
                    actual.finalizacion = tiempo;
                    terminados++;
                } else {
                    cola.add(actual);
                }
            }
        } else {
            while (terminados < procesos.size()) {
                if (opcion == 1 || opcion == 2 || opcion == 4) {
                    if (actual == null) {
                        actual = elegir(procesos, tiempo, opcion);
                    }
                } else {
                    actual = elegir(procesos, tiempo, opcion);
                }

                if (actual == null) {
                    lineaTiempo.add(INACTIVA);
                    tiempo++;
                    continue;
                }

                if (actual.primeraEjecucion == -1) {
                    actual.primeraEjecucion = tiempo;
                }
                lineaTiempo.add(actual.id);
                actual.restante--;
                tiempo++;

                if (actual.restante == 0) {
                    actual.finalizacion = tiempo;
                    terminados++;
                    actual = null;
                }
            }
        }

        int cambios = contarCambios(lineaTiempo);
        return new Resultado(procesos, lineaTiempo, cambios);
    }

    private static ArrayList<Proceso> copiarYOrdenar(ArrayList<Proceso> originales) {
        ArrayList<Proceso> copia = new ArrayList<Proceso>();
        for (Proceso p : originales) {
            copia.add(new Proceso(p.id, p.llegada, p.rafaga, p.prioridad));
        }
        Collections.sort(copia, new Comparator<Proceso>() {
            public int compare(Proceso a, Proceso b) {
                int porLlegada = Integer.compare(a.llegada, b.llegada);
                if (porLlegada != 0) return porLlegada;
                return a.id.compareTo(b.id);
            }
        });
        return copia;
    }

    private static Proceso elegir(List<Proceso> procesos, int tiempo, int opcion) {
        ArrayList<Proceso> disponibles = new ArrayList<Proceso>();
        for (Proceso p : procesos) {
            if (p.llegada <= tiempo && p.restante > 0) disponibles.add(p);
        }
        if (disponibles.isEmpty()) return null;

        Comparator<Proceso> comparador;
        if (opcion == 1) {
            comparador = compararLlegadaEId();
        } else if (opcion == 2) {
            comparador = new Comparator<Proceso>() {
                public int compare(Proceso a, Proceso b) {
                    int r = Integer.compare(a.rafaga, b.rafaga);
                    return r != 0 ? r : compararLlegadaEId().compare(a, b);
                }
            };
        } else if (opcion == 3) {
            comparador = new Comparator<Proceso>() {
                public int compare(Proceso a, Proceso b) {
                    int r = Integer.compare(a.restante, b.restante);
                    return r != 0 ? r : compararLlegadaEId().compare(a, b);
                }
            };
        } else {
            comparador = new Comparator<Proceso>() {
                public int compare(Proceso a, Proceso b) {
                    int r = Integer.compare(a.prioridad, b.prioridad);
                    return r != 0 ? r : compararLlegadaEId().compare(a, b);
                }
            };
        }
        Collections.sort(disponibles, comparador);
        return disponibles.get(0);
    }

    private static Comparator<Proceso> compararLlegadaEId() {
        return new Comparator<Proceso>() {
            public int compare(Proceso a, Proceso b) {
                int r = Integer.compare(a.llegada, b.llegada);
                return r != 0 ? r : a.id.compareTo(b.id);
            }
        };
    }

    private static int contarCambios(ArrayList<String> lineaTiempo) {
        int cambios = 0;
        String anterior = null;
        for (String actual : lineaTiempo) {
            if (!INACTIVA.equals(anterior) && !INACTIVA.equals(actual)
                    && anterior != null && !anterior.equals(actual)) {
                cambios++;
            }
            anterior = actual;
        }
        return cambios;
    }

    private static ArrayList<Tramo> crearTramos(ArrayList<String> lineaTiempo) {
        ArrayList<Tramo> tramos = new ArrayList<Tramo>();
        if (lineaTiempo.isEmpty()) return tramos;
        int inicio = 0;
        String proceso = lineaTiempo.get(0);
        for (int i = 1; i <= lineaTiempo.size(); i++) {
            if (i == lineaTiempo.size() || !lineaTiempo.get(i).equals(proceso)) {
                tramos.add(new Tramo(proceso, inicio, i));
                if (i < lineaTiempo.size()) {
                    proceso = lineaTiempo.get(i);
                    inicio = i;
                }
            }
        }
        return tramos;
    }

    public static void mostrarGantt(Resultado resultado) {
        System.out.println("\nDIAGRAMA DE GANTT");
        for (Tramo tramo : resultado.tramos) {
            System.out.println("[" + tramo.inicio + " - " + tramo.fin + "] " + tramo.proceso);
        }
        System.out.println("Los cambios de tramo indican finalizaciones, interrupciones o reanudaciones.");
    }

    public static void mostrarResultados(Resultado resultado) {
        double espera = 0;
        double retorno = 0;
        double respuesta = 0;

        System.out.println("\nRESULTADOS POR PROCESO");
        System.out.printf("%-12s %-10s %-10s %-12s %-12s %-12s%n",
                "Proceso", "Finaliza", "Espera", "Retorno", "1a respuesta", "Prioridad");
        for (Proceso p : resultado.procesos) {
            System.out.printf("%-12s %-10d %-10d %-12d %-12d %-12d%n",
                    p.id, p.finalizacion, p.getEspera(), p.getRetorno(),
                    p.getRespuesta(), p.prioridad);
            espera += p.getEspera();
            retorno += p.getRetorno();
            respuesta += p.getRespuesta();
        }
        int cantidad = resultado.procesos.size();
        System.out.printf("\nTiempo medio de espera: %.2f%n", espera / cantidad);
        System.out.printf("Tiempo medio de retorno: %.2f%n", retorno / cantidad);
        System.out.printf("Tiempo medio de primera respuesta: %.2f%n", respuesta / cantidad);
        System.out.println("Cambios de proceso: " + resultado.cambios);
    }
}
