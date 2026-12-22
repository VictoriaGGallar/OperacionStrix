package operacionStrix;

import java.util.Random;

public class Experimentos {
    private static final Random RANDOM = new Random(Long.parseLong("DanielaBock", 36));
    private static final int ITERACIONES = 3;

    public static int[][] genMapa(int size) {
        int[][] map = new int[size][size];

        for (int i = 0; i < size; i++)
            for (int j = 0; j < size; j++)
                map[i][j] = RANDOM.nextInt(1, 10);

        return map;
    }

    public static void calentamiento() {
        for (int i = 0; i < 4; i++) {
            int[][] mapa = genMapa(5);
            RutaMaestra.encontrarCamino(mapa, true);
            CorredoresVigilados.encontrarCamino(mapa, true);
            ColoniaSuprema.resolver(mapa, 15, true, true, false, true, true);
            ColoniaSuprema.resolver(mapa, 15, true, false, false, true, true);
        }
    }

    /**
     * Mide el tiempo en calcular el camino óptimo usando RutaMaestra
     */
    public static double medirRutaMaestra(int[][] mapa) {
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            
            long inicio = System.nanoTime();
            RutaMaestra.encontrarCamino(mapa, true);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }
    
    /**
     * Mide el tiempo en calcular el camino óptimo usando CorredoresVigilados
     */
    public static double medirCorredoresVigilados(int[][] mapa) {
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            
            long inicio = System.nanoTime();
            CorredoresVigilados.encontrarCamino(mapa, true);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }
    
    /**
     * Mide el tiempo en resolver usando ColoniaSuprema
     */
    public static double medirColoniaSuprema(int[][] mapa, boolean todas, boolean ordenar) {
        String sizeStr = String.format("%dx%d", mapa.length, mapa[0].length);
        
        double tiempoTotal = 0;

        for (int i = 0; i < ITERACIONES; i++) {
            
            long inicio = System.nanoTime();
            ColoniaSuprema.resolver(mapa, 15, true, todas, false, ordenar, true);
            long fin = System.nanoTime();

            tiempoTotal += fin - inicio;
        }

        return tiempoTotal / ITERACIONES / 1_000_000;
    }
}