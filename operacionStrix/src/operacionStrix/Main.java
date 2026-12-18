package operacionStrix;

import java.io.IOException;

import static operacionStrix.Datos.leerCSV;

public class Main {

    public static void main(String[] args) {
        try {
            int[][] mapa = leerCSV("datos/mapa.csv");
            System.out.println("Filas: " + mapa.length);
            System.out.println("Columnas: " + mapa[0].length);

            for (int i = 0; i < mapa.length; i++) {
                for (int j = 0; j < mapa[i].length; j++) {
                    System.out.print(mapa[i][j] + " ");
                }
                System.out.println();
            }

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}