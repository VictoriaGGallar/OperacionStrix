package operacionStrix;

import java.util.Arrays;

public class Visualizacion {

    /**
     * Imprime el mapa sin modificar sus intensidades.
     * Cada coordenada tiene el formato {fila, columna}.
     * Los elementos que no se utilicen pueden pasarse como null.
     * Se supone que el mapa y las coordenadas ya se han validado.
     */
    public static void imprimirMapa(int[][] mapa, int[][] seleccion,
            int[][] camaras, int[] alimento, int[] inicio,
            int[] destino, boolean emojis) {

        char[][] simbolos = new char[mapa.length][mapa[0].length];

        // Todas las celdas son inicialmente túneles normales.
        for (char[] fila : simbolos) {
            Arrays.fill(fila, '.');
        }

        // Pintamos de menor a mayor prioridad según el enunciado.
        marcarCelda(simbolos, alimento, 'A');
        marcarCeldas(simbolos, camaras, 'C');
        marcarCeldas(simbolos, seleccion, '*');
        marcarCelda(simbolos, destino, 'F');
        marcarCelda(simbolos, inicio, 'I');

        for (char[] fila : simbolos) {
            StringBuilder linea = new StringBuilder();
            for (char simbolo : fila) {
                linea.append(representarSimbolo(simbolo, emojis)).append("  ");
            }
            System.out.println(linea);
        }
        System.out.println();
        imprimirLeyenda(emojis);
        System.out.println();

        // La información de las coordenadas se conserva aunque se
        // superpongan varios elementos en una misma celda.
        if (seleccion != null) {
            System.out.println("Celdas seleccionadas: " + Arrays.deepToString(seleccion));
        }
        if (camaras != null) {
            System.out.println("Cámaras: " + Arrays.deepToString(camaras));
        }
        if (alimento != null) {
            System.out.println("Alimento: " + Arrays.toString(alimento));
        }
        if (inicio != null) {
            System.out.println("Inicio: " + Arrays.toString(inicio));
        }
        if (destino != null) {
            System.out.println("Destino: " + Arrays.toString(destino));
        }
    }

    private static void imprimirLeyenda(boolean emojis) {
        System.out.println("Leyenda:");
        System.out.println(representarSimbolo('I', emojis) + " Inicio | "
                + representarSimbolo('F', emojis) + " Destino | "
                + representarSimbolo('*', emojis) + " Camino seleccionado");
        System.out.println(representarSimbolo('C', emojis) + " Cámara | "
                + representarSimbolo('A', emojis) + " Alimento | "
                + representarSimbolo('.', emojis) + " Túnel normal");
    }

    private static String representarSimbolo(char simbolo, boolean emojis) {
        return emojis ? obtenerEmoji(simbolo) + " " + simbolo : String.valueOf(simbolo);
    }

    private static void marcarCelda(char[][] simbolos, int[] coordenada, char simbolo) {
        if (coordenada != null) {
            simbolos[coordenada[0]][coordenada[1]] = simbolo;
        }
    }

    private static void marcarCeldas(char[][] simbolos, int[][] coordenadas, char simbolo) {
        if (coordenadas != null) {
            for (int[] coordenada : coordenadas) {
                marcarCelda(simbolos, coordenada, simbolo);
            }
        }
    }

    private static String obtenerEmoji(char simbolo) {
        return switch (simbolo) {
            case 'I' -> "🚩";
            case 'F' -> "🎯";
            case '*' -> "🐜";
            case 'C' -> "✴️";
            case 'A' -> "📦";
            default -> "🟫";
        };
    }

    public static void imprimirCamino(boolean[][] camino, String title) {
        System.out.printf("=== %s ===%n", title);

        for(boolean[] i :  camino) {
            for (boolean j : i)
                System.out.printf("%s ", j ? "🐜" : "🟫");
            System.out.println();
        }
    }
}
