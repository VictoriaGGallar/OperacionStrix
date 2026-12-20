package operacionStrix;

import java.io.IOException;

import static operacionStrix.Datos.leerCSV;

public class Main {
    public static void main(String[] args) {
        try {
            int[][] mapa = leerCSV("datos/mapa.csv");

            RutaMaestra.encontrarCamino(mapa);
            System.out.println("-----------");
            CorredoresVigilados.encontrarCamino(mapa);

        } catch (IOException | NumberFormatException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}