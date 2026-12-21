package operacionStrix;

import java.io.IOException;

import static operacionStrix.Datos.leerMapa;

public class Main {
    public static void main(String[] args) {
        try {
            int[][] mapa = leerMapa("datos/mapa.csv");

            printMat(RutaMaestra.encontrarCamino(mapa, true));
            System.out.println("-----------");
            printMat(CorredoresVigilados.encontrarCamino(mapa, true));

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void printMat(boolean[][] mat) {
        for (boolean[] i : mat) {
            for (boolean j : i)
                System.out.printf("%s ", j ? "\uD83D\uDC1C" : "\uD83D\uDFEB");
            System.out.println();
        }
    }
}