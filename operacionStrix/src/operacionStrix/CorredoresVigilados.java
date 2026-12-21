package operacionStrix;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

public class CorredoresVigilados {
    private enum Direccion {
        ARRIBA, ABAJO, IZQUIERDA, DERECHA
    }

    private static int mejorCoste = Integer.MAX_VALUE;
    private static boolean[][] visitado;
    private static boolean[][] interseccion;

    public static boolean[][] encontrarCamino(int[][] mapa, boolean poda) {
        // Validación NxN al inicio
        if (mapa == null) throw new IllegalArgumentException("El mapa no puede ser nulo");
        if (mapa.length == 0) throw new IllegalArgumentException("El mapa no puede estar vacío");
        if (mapa[0] == null) throw new IllegalArgumentException("Las filas del mapa no pueden ser nulas");
        if (mapa.length != mapa[0].length) throw new IllegalArgumentException("El mapa debe de ser NxN");
        
        int sizeMapa = mapa.length;
        int costeMin = getMin(mapa);

        interseccion = new boolean[sizeMapa][sizeMapa];
        for (boolean[] fila : interseccion) Arrays.fill(fila, true);
        visitado = new boolean[sizeMapa][sizeMapa];
        visitado[0][0] = true;

        if (poda)
            mejorCoste = calcularSolucionInicialParaPoda(mapa, sizeMapa, costeMin);

        // Backtracking
        encontrarCamino_bt(mapa, mapa[0][0], sizeMapa, costeMin, 0, 0, poda);
        
        return interseccion;
    }

    private static void encontrarCamino_bt(int[][] mapa, int costeAcumulado, int sizeMapa, int costeMin,
                                           int i, int j, boolean poda) {

        // Llegamos al destino
        if (i == sizeMapa - 1 && j == sizeMapa - 1) {
            // Si hay un nuevo mejor, descartamos lo anterior
            if (costeAcumulado < mejorCoste) {
                mejorCoste = costeAcumulado;
                copy(visitado, interseccion);
            } else if (costeAcumulado == mejorCoste) {
                interseccion(interseccion, visitado, interseccion);
            }
            return;
        }

        // Probar todas las direcciones posibles
        for (Direccion d : new Direccion[]{Direccion.ARRIBA, Direccion.ABAJO, Direccion.IZQUIERDA, Direccion.DERECHA}) {
            int newI = i, newJ = j;

            switch (d) {
                case ARRIBA -> newI = i - 1;
                case ABAJO -> newI = i + 1;
                case IZQUIERDA -> newJ = j - 1;
                case DERECHA -> newJ = j + 1;
            }

            // Si la celda es válida y no ha sido visitada
            if (fueraMapa(newI, newJ, sizeMapa) || visitado[newI][newJ]) continue;

            // Calcular el coste de esta nueva celda (g ya se tiene, calculamos h)
            int g = costeAcumulado + mapa[newI][newJ];
            int h = heuristica(newI, newJ, sizeMapa, costeMin);
            int f = g + h; // No recalculamos g

            // Poda: si el coste estimado supera la mejor solución actual, descartar
            // La poda es estricta para conservar rutas empatadas
            if (poda && f > mejorCoste) continue;

            // Marcar celda como visitada y explorar recursivamente
            visitado[newI][newJ] = true;
            encontrarCamino_bt(mapa, g, sizeMapa, costeMin, newI, newJ, poda);
            visitado[newI][newJ] = false; // Desmarcar para backtracking
        }
    }

    /**
     * Calcula una solución inicial mediante greedy, para ser usada como cota superior en el algoritmo de poda.
     *
     * @param mapa     El mapa del entorno representado como matriz de enteros
     * @param sizeMapa El tamaño del mapa (NxN)
     * @param costeMin El valor mínimo encontrado en el mapa
     * @return El costo total del camino encontrado con el enfoque greedy
     */
    private static int calcularSolucionInicialParaPoda(int[][] mapa, int sizeMapa, int costeMin) {
        if (mapa == null) throw new IllegalArgumentException("El mapa no puede ser nulo");
        if (mapa.length == 0) throw new IllegalArgumentException("El mapa no puede estar vacío");
        if (mapa[0] == null) throw new IllegalArgumentException("Las filas del mapa no pueden ser nulas");
        
        boolean[][] visitadoLocal = new boolean[sizeMapa][sizeMapa];
        visitadoLocal[0][0] = true;

        int costeAcumulado = mapa[0][0];
        Map<Direccion, Integer> costeDireccional = new HashMap<>();

        int i = 0;
        int j = 0;

        // Seguimos buscando hasta que llegamos al final
        while (!(i == sizeMapa - 1 && j == sizeMapa - 1)) {
            // Ver cuanto cuestan las celdas vecinas, si no hay, cuesta "infinito"
            costeDireccional.put(Direccion.ARRIBA, calcularCoste(mapa, i - 1, j, sizeMapa, costeAcumulado, costeMin, 2));
            costeDireccional.put(Direccion.ABAJO, calcularCoste(mapa, i + 1, j, sizeMapa, costeAcumulado, costeMin, 2));
            costeDireccional.put(Direccion.IZQUIERDA, calcularCoste(mapa, i, j - 1, sizeMapa, costeAcumulado, costeMin, 2));
            costeDireccional.put(Direccion.DERECHA, calcularCoste(mapa, i, j + 1, sizeMapa, costeAcumulado, costeMin, 2));

            // Escoger el camino
            boolean encontrado = false;
            while (!encontrado) {
                Direccion mejor = calcularMejorDireccion(costeDireccional);

                // Actualizar costeAcumulado y visitado
                switch (mejor) {
                    case ARRIBA -> {
                        if (i - 1 >= 0 && !visitadoLocal[i - 1][j]) {
                            i--;
                            encontrado = true;
                        } else costeDireccional.remove(Direccion.ARRIBA);
                    }
                    case ABAJO -> {
                        if (i + 1 < sizeMapa && !visitadoLocal[i + 1][j]) {
                            i++;
                            encontrado = true;
                        } else costeDireccional.remove(Direccion.ABAJO);
                    }
                    case IZQUIERDA -> {
                        if (j - 1 >= 0 && !visitadoLocal[i][j - 1]) {
                            j--;
                            encontrado = true;
                        } else costeDireccional.remove(Direccion.IZQUIERDA);
                    }
                    case DERECHA -> {
                        if (j + 1 < sizeMapa && !visitadoLocal[i][j + 1]) {
                            j++;
                            encontrado = true;
                        } else costeDireccional.remove(Direccion.DERECHA);
                    }
                    case null, default -> {
                        System.out.println("Nos hemos quedado encerradas?");
                        return Integer.MAX_VALUE;
                    }
                }
            }

            costeAcumulado += mapa[i][j];
            visitadoLocal[i][j] = true;
        }

        // No se necesita copiar el mejorCamino, ya que no se usa en este método
        return costeAcumulado;
    }

    /**
     * Calcula la heurística (distancia manhattan) para una celda dada hasta la salida.
     *
     * @param i        La coordenada i (fila) de la celda
     * @param j        La coordenada j (columna) de la celda
     * @param sizeMapa El tamaño del mapa (NxN)
     * @param costeMin El valor mínimo encontrado en el mapa
     * @return La heurística calculada para la celda
     */
    private static int heuristica(int i, int j, int sizeMapa, int costeMin) {
        return ((sizeMapa - 1 - i) + (sizeMapa - 1 - j)) * costeMin;
    }

    /**
     * Calcula el coste total para una celda dada, considerando el coste acumulado,
     * el coste de la celda y la heurística hasta la salida.
     *
     * @param mapa           El mapa del entorno
     * @param i              La coordenada i (fila) de la celda
     * @param j              La coordenada j (columna) de la celda
     * @param sizeMapa       El tamaño del mapa (NxN)
     * @param costeAcumulado El coste acumulado hasta llegar a esta celda
     * @param costeMin       El valor mínimo encontrado en el mapa
     * @param weight         Peso de la heurística en el cálculo de f
     * @return El coste total calculado para la celda, o Integer.MAX_VALUE si está fuera de los límites
     */
    private static int calcularCoste(int[][] mapa, int i, int j, int sizeMapa, int costeAcumulado, int costeMin, int weight) {
        if (fueraMapa(i, j, sizeMapa)) return Integer.MAX_VALUE;

        int g = costeAcumulado + mapa[i][j];
        int h = heuristica(i, j, sizeMapa, costeMin);
        return g + weight * h;
    }

    /**
     * Calcula la dirección con el coste mínimo entre todas las direcciones disponibles.
     *
     * @param costes Mapa que contiene las direcciones como claves y sus respectivos costes como valores
     * @return La dirección con el costo mínimo, o null si no hay direcciones disponibles
     */
    private static Direccion calcularMejorDireccion(Map<Direccion, Integer> costes) {
        // return Collections.min(costes.entrySet(), (o1, o2) -> o1.getValue() - o2.getValue()).getKey();

        Direccion mejorDireccion = null;
        int mejorCoste = Integer.MAX_VALUE;

        for (Map.Entry<Direccion, Integer> entry : costes.entrySet()) {
            if (entry.getValue() < mejorCoste) {
                mejorCoste = entry.getValue();
                mejorDireccion = entry.getKey();
            }
        }

        return mejorDireccion;
    }

    private static boolean fueraMapa(int i, int j, int sizeMapa) {
        return i < 0 || i >= sizeMapa || j < 0 || j >= sizeMapa;
    }

    // ====== Funciones Auxiliares ======
    // Todo: deberiamos hacer su propia clase?

    private static void printMat(boolean[][] mat) {
        for (boolean[] i : mat) {
            for (boolean j : i)
                System.out.printf("%s ", j ? "\uD83D\uDC1C" : "\uD83D\uDFEB");
            System.out.println();
        }
    }

    private static int getMin(int[][] mapa) {
        int min = Integer.MAX_VALUE;

        for (int[] i : mapa)
            for (int j : i)
                if (j < min) min = j;

        return min;
    }

    /**
     * Copia todos los elementos de A en B
     */
    private static void copy(boolean[][] a, boolean[][] b) {
        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < a[i].length; j++)
                b[i][j] = a[i][j];
    }

    /**
     * Hace una interseccion dest = a & b
     */
    private static void interseccion(boolean[][] a, boolean[][] b, boolean[][] dest) {
        for (int i = 0; i < a.length; i++)
            for (int j = 0; j < a[i].length; j++)
                dest[i][j] = a[i][j] && b[i][j];
    }
}
