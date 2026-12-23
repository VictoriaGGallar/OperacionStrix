package operacionStrix;

import java.util.Random;

public class Experimentos {
    private static final Random RANDOM = new Random(Long.parseLong("DanielaBock", 36));
    private static final int ITERACIONES = 4;

    /**
     * Genera un mapa de un tamaño dado, con celdas de coste 1~9
     */
    public static int[][] genMapa(int size) {
        int[][] map = new int[size][size];

        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                map[i][j] = RANDOM.nextInt(1, 10);

        return map;
    }

    /**
     * Calentamiento para la JVM
     */
    public static void calentamiento() {
        for (int i = 0; i < 4; i++) {
            int[][] mapa = genMapa(5);
            RutaMaestra.encontrarCamino(mapa, true);
            CorredoresVigilados.encontrarCamino(mapa, true);
            ColoniaSuprema.resolver(mapa, 15, true, true, false, true);
            ColoniaSuprema.resolver(mapa, 15, true, false, false, true);
        }
    }

    /**
     * Mide el tiempo en calcular el camino óptimo usando RutaMaestra
     */
    public static double medirRutaMaestra(int[][] mapa, boolean poda) {
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {

            long inicio = System.nanoTime();
            RutaMaestra.encontrarCamino(mapa, poda);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }

    /**
     * Mide el tiempo en calcular el camino óptimo usando CorredoresVigilados
     */
    public static double medirCorredoresVigilados(int[][] mapa, boolean poda) {
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {

            long inicio = System.nanoTime();
            CorredoresVigilados.encontrarCamino(mapa, poda);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }

    /**
     * Mide el tiempo en resolver usando ColoniaSuprema
     */
    public static double medirColoniaSuprema(int[][] mapa, boolean todas, boolean ordenar) {
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {

            long inicio = System.nanoTime();
            ColoniaSuprema.resolver(mapa, 15, true, todas, ordenar, false);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }
}