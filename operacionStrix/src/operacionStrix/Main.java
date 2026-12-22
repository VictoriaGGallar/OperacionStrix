package operacionStrix;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando experimentos de comparación de algoritmos...");

        Experimentos.calentamiento();
        System.out.println("Calentamiento completado.");

        int[] tamanios = {1, 2, 3, 4, 5, 6, 7, 8, 9, 10};
        String rutaCsv = "datos/comparacion.csv";

        System.out.println("\n=== Resultados de comparación ===");
        System.out.printf("%-10s %-14s %-20s %-18s %-18s %-18s %-18s%n",
                "Tamaño", "RutaMaestra", "CorredoresVigilados",
                "ColoniaSupremaTT", "ColoniaSupremaTF", "ColoniaSupremaFT", "ColoniaSupremaFF");
        System.out.println("--------------------------------------------------------------------------------------------------------------------");

        try {
            Path csvPath = Path.of(rutaCsv);
            if (Files.notExists(csvPath) || Files.size(csvPath) == 0) {
                Datos.escribirEnCsv(false, rutaCsv,
                        "Tamano,RutaMaestra,CorredoresVigilados,ColoniaSupremaTT,ColoniaSupremaTF,ColoniaSupremaFT,ColoniaSupremaFF");
            }

            for (int tam : tamanios) {
                int[][] mapa = Experimentos.genMapa(tam);
                double tiempoRM = Experimentos.medirRutaMaestra(mapa);
                double tiempoCV = Experimentos.medirCorredoresVigilados(mapa);
                double tiempoCStt = Experimentos.medirColoniaSuprema(mapa, true, true);
                double tiempoCStf = Experimentos.medirColoniaSuprema(mapa, true, false);
                double tiempoCSft = Experimentos.medirColoniaSuprema(mapa, false, true);
                double tiempoCSff = Experimentos.medirColoniaSuprema(mapa, false, false);

                System.out.printf("%-10d %-14.3f %-20.3f %-18.3f %-18.3f %-18.3f %-18.3f%n",
                        tam, tiempoRM, tiempoCV, tiempoCStt, tiempoCStf, tiempoCSft, tiempoCSff);

                String fila = String.format(Locale.US, "%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f",
                        tam, tiempoRM, tiempoCV, tiempoCStt, tiempoCStf, tiempoCSft, tiempoCSff);
                Datos.escribirEnCsv(true, rutaCsv, fila);
            }
        } catch (IOException e) {
            System.err.println("Error escribiendo en " + rutaCsv + ": " + e.getMessage());
        }

        System.out.println("\nExperimentos completados.");
    }
}