package operacionStrix;

public class Main {
    public static void main(String[] args) {
        System.out.println("Iniciando experimentos de comparación de algoritmos...");
        
        // Calentamiento del sistema
        Experimentos.calentamiento();
        System.out.println("Calentamiento completado.");
        
        // Medir tiempos para diferentes tamaños de mapa
        int[] tamanios = {2,4,6,8,10,12};
        
        System.out.println("\n=== Resultados de comparación ===");
        System.out.printf("%-10s %-15s %-20s %-15s%n", "Tamaño", "RutaMaestra", "CorredoresVigilados", "ColoniaSuprema");
        System.out.println("------------------------------------------------------------------------");

        for (int tam : tamanios) {
            double tiempoRM = Experimentos.medirRutaMaestra(tam);
            double tiempoCV = Experimentos.medirCorredoresVigilados(tam);
            double tiempoCS = Experimentos.medirColoniaSuprema(tam);

            System.out.printf("%-10d %-15.3f %-20.3f %-15.3f%n", 
                            tam, tiempoRM, tiempoCV, tiempoCS);
        }

        System.out.println("\nExperimentos completados.");
    }
}