package operacionStrix;

import java.io.IOException;
import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        System.out.println("Pruebas con datos iniciales (mapa.csv)");
        try {
            int[][] mapa = Datos.leerMapa("datos/mapa.csv");
            boolean[][] output = RutaMaestra.encontrarCamino(mapa, true);
            Visualizacion.imprimirCamino(output, "Ruta Maestra");

            System.out.println("------------");

            output = CorredoresVigilados.encontrarCamino(mapa, true);
            Visualizacion.imprimirCamino(output, "Corredores Vigilados");
            System.out.printf("Soluciones encontradas: %d%n", CorredoresVigilados.getnSoluciones());

        } catch (IOException e) {
            System.err.println("Error leyendo en datos/mapa.csv: " + e.getMessage());
        }

        System.out.println("\nIniciando experimentos de comparación de algoritmos...");

        Experimentos.calentamiento();
        System.out.println("Calentamiento completado.");

        int[] tamanios = {1,2,3,4,5,6,7,8,9,10,11};
        String rutaCsv = "datos/comparacion.csv";

        System.out.println("\n=== Resultados de comparación ===");
        System.out.printf("%-10s %-14s %-14s %-20s %-20s %-18s %-18s %-18s %-18s %-14s %-14s %-14s %-14s %-14s %-14s%n",
                "Tamaño", "RutaMaestraT", "RutaMaestraF", "CorredoresVigiladosT", "CorredoresVigiladosF",
                "ColoniaSupremaTT", "ColoniaSupremaTF", "ColoniaSupremaFT", "ColoniaSupremaFF",
                "SolCV_T", "SolCV_F", "SolCS_TT", "SolCS_TF", "SolCS_FT", "SolCS_FF");
        System.out.println("--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------");

        try {
            Datos.escribirEnCsv(false, rutaCsv,
                    "Tamano,RutaMaestraT,RutaMaestraF,CorredoresVigiladosT,CorredoresVigiladosF,"
                            + "ColoniaSupremaTT,ColoniaSupremaTF,ColoniaSupremaFT,ColoniaSupremaFF,"
                            + "Sol_CorredoresVigiladosT,Sol_CorredoresVigiladosF,"
                            + "Sol_ColoniaSupremaTT,Sol_ColoniaSupremaTF,Sol_ColoniaSupremaFT,Sol_ColoniaSupremaFF");

            for (int tam : tamanios) {
                int[][] mapa = Experimentos.genMapa(tam);
                double tiempoRMT = Experimentos.medirRutaMaestra(mapa, true);

                double tiempoRMF = (tam <= 6) ? Experimentos.medirRutaMaestra(mapa, false) : Double.NaN;

                double tiempoCVT = Experimentos.medirCorredoresVigilados(mapa, true);
                int solCVT = CorredoresVigilados.getnSoluciones();

                double tiempoCVF = Double.NaN;
                int solCVF = 0;
                if (tam <= 6) {
                    tiempoCVF = Experimentos.medirCorredoresVigilados(mapa, false);
                    solCVF = CorredoresVigilados.getnSoluciones();
                }

                double tiempoCStt = Experimentos.medirColoniaSuprema(mapa, true, true);
                int solCStt = ColoniaSuprema.getnSoluciones();

                double tiempoCStf = Experimentos.medirColoniaSuprema(mapa, true, false);
                int solCStf = ColoniaSuprema.getnSoluciones();

                double tiempoCSft = Experimentos.medirColoniaSuprema(mapa, false, true);
                int solCSft = ColoniaSuprema.getnSoluciones();

                double tiempoCSff = Experimentos.medirColoniaSuprema(mapa, false, false);
                int solCSff = ColoniaSuprema.getnSoluciones();

                System.out.printf("%-10d %-14.3f %-14.3f %-20.3f %-20.3f %-18.3f %-18.3f %-18.3f %-18.3f %-14d %-14d %-14d %-14d %-14d %-14d%n",
                        tam, tiempoRMT, tiempoRMF, tiempoCVT, tiempoCVF,
                        tiempoCStt, tiempoCStf, tiempoCSft, tiempoCSff,
                        solCVT, solCVF, solCStt, solCStf, solCSft, solCSff);

                String fila = String.format(Locale.US, "%d,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%.3f,%d,%d,%d,%d,%d,%d",
                        tam, tiempoRMT, tiempoRMF, tiempoCVT, tiempoCVF,
                        tiempoCStt, tiempoCStf, tiempoCSft, tiempoCSff,
                        solCVT, solCVF, solCStt, solCStf, solCSft, solCSff);
                Datos.escribirEnCsv(true, rutaCsv, fila);
            }
        } catch (IOException e) {
            System.err.println("Error escribiendo en " + rutaCsv + ": " + e.getMessage());
        }

        System.out.println("\nExperimentos completados.");
    }
}