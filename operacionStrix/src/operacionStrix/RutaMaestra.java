package operacionStrix;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public class RutaMaestra {
    private enum Direccion {
        ARRIBA,
        ABAJO,
        IZQUIERDA,
        DERECHA
    }

    ;

    public static boolean[][] encontrarCamino(int[][] mapa) {
        if (mapa.length != mapa[0].length)
            throw new IllegalArgumentException("El mapa debe de ser NxN");

        int N = mapa.length;

        boolean[][] visitado = new boolean[N][N];
        visitado[0][0] = true;

        int costeAcumulado = mapa[0][0];
        Map<Direccion, Integer> costeDireccional = new HashMap<>();

        int iteraciones = 0;
        int i = 0;
        int j = 0;

        // Seguimos buscando hasta que llegamos al final o nos quedamos sin iteraciones
        while (!(i == N - 1 && j == N - 1) && iteraciones < N * N) {
            // Para cada celda

            // Ver cuanto cuestan las celdas vecinas, si no hay, cuesta "infinito"
            costeDireccional.put(Direccion.ARRIBA, calcularCoste(mapa, i - 1, j, N, costeAcumulado));
            costeDireccional.put(Direccion.ABAJO, calcularCoste(mapa, i + 1, j, N, costeAcumulado));
            costeDireccional.put(Direccion.IZQUIERDA, calcularCoste(mapa, i, j - 1, N, costeAcumulado));
            costeDireccional.put(Direccion.DERECHA, calcularCoste(mapa, i, j + 1, N, costeAcumulado));

            // Escoger el camino
            boolean encontrado = false;
            while (!encontrado) {
                Direccion mejor = calcularMejorDireccion(costeDireccional);

                // Actualizar costeAcumulado y visitado
                switch (mejor) {
                    case ARRIBA -> {
                        if (!visitado[i - 1][j]) {
                            i--;
                            encontrado = true;
                        } else {
                            costeDireccional.remove(Direccion.ARRIBA);
                        }
                    }
                    case ABAJO -> {
                        if (!visitado[i + 1][j]) {
                            i++;
                            encontrado = true;
                        } else {
                            costeDireccional.remove(Direccion.ABAJO);
                        }
                    }
                    case IZQUIERDA -> {
                        if (!visitado[i][j - 1]) {
                            j--;
                            encontrado = true;
                        } else {
                            costeDireccional.remove(Direccion.IZQUIERDA);
                        }
                    }
                    case DERECHA -> {
                        if (!visitado[i][j + 1]) {
                            j++;
                            encontrado = true;
                        } else {
                            costeDireccional.remove(Direccion.DERECHA);
                        }
                    }
                    case null, default -> {
                        System.out.println("Como hemos llegado aqui?");
                    }
                }
            }

            costeAcumulado += mapa[i][j];
            visitado[i][j] = true;
            iteraciones++;
        }

        printMat(mapa);
        System.out.println("----------------------");
        printMat(visitado);

        return visitado;
    }

    // Para cada direccion se calcula, costeActual + costeCelda + distancia hasta salida
    private static int calcularCoste(int[][] mapa, int ni, int nj, int N, int costeAcumulado) {
        if (ni < 0 || ni >= N || nj < 0 || nj >= N)
            return Integer.MAX_VALUE;

        int h = (Math.abs(N - ni) + Math.abs(N - nj));
        return costeAcumulado + mapa[ni][nj] + (N - ni + N - nj) + h;
    }

    private static Direccion calcularMejorDireccion(Map<Direccion, Integer> costes) {
        // Comparamos todos los values y nos quedamos con la key del valor mas pequeño
        return Collections.min(costes.entrySet(), (o1, o2) -> o1.getValue() - o2.getValue()).getKey();
    }

    private static void printMat(int[][] mat) {
        for (int[] i : mat) {
            for (int j : i)
                System.out.printf("%d ", j);
            System.out.println();
        }
    }

    private static void printMat(boolean[][] mat) {
        for (boolean[] i : mat) {
            for (boolean j : i)
                System.out.printf("%s ", j ? "#" : ".");
            System.out.println();
        }
    }
}

