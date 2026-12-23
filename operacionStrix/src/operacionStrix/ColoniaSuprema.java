package operacionStrix;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public class ColoniaSuprema {

    private static boolean poda = true;
    private static boolean validar = true;

    static long nodos = 0;
    static long mInicial = 0;

    /**
     * Busca uno o todos los subconjuntos de suma M.
     *
     * @param posicion indice dentro del array orden
     * @param orden posiciones originales de las celdas (fila * n + columna)
     * @param objetivo suma que falta para alcanzar M
     * @param sumaRestante suma de las celdas pendientes de decidir
     * @param seleccionadas conjunto que estamos construyendo
     * @param todas true para enumerar todas las soluciones
     * @return numero de soluciones encontradas
     */
    public static long subsetSum(int posicion, int[][] mapa, int[] orden,
            long objetivo, long sumaRestante, boolean[][] seleccionadas,
            boolean todas) {

        nodos++;

        // Comprobamos las podas, tambien en el nodo raiz.
        if (poda && (objetivo < 0 || sumaRestante < objetivo)) {
            return 0;
        }

        // Terminacion anticipada SOLO si buscamos una solucion.
        // Las celdas todavia no decididas permanecen en false.
        // Se aplica tanto con poda como sin poda para comparar ambas.
        if (!todas && objetivo == 0) {
            validarSolucion(mapa, seleccionadas);
            return 1;
        }

        // Caso base: hemos decidido todas las celdas.
        // Si buscamos todas las soluciones, no nos detenemos antes:
        // podria haber celdas de valor 0 que generen otras soluciones.
        if (posicion == orden.length) {
            if (objetivo == 0) {
                validarSolucion(mapa, seleccionadas);
                return 1;
            }
            return 0;
        }

        // Recuperamos la coordenada original de la celda.
        int n = mapa.length;
        int celda = orden[posicion];
        int fila = celda / n;
        int columna = celda % n;
        int valor = mapa[fila][columna];

        long nuevaSumaRestante = sumaRestante - valor;
        long sinCelda = 0;
        long conCelda = 0;

        // OPCION 1: no seleccionar la celda.
        // No llamamos si las celdas restantes no alcanzan el objetivo.
        seleccionadas[fila][columna] = false;

        if (!poda || nuevaSumaRestante >= objetivo) {
            sinCelda = subsetSum(posicion + 1, mapa, orden,
                    objetivo, nuevaSumaRestante, seleccionadas,
                    todas);
        }

        // Si solo queremos una solucion, no exploramos la segunda rama.
        if (!todas && sinCelda > 0) {
            return sinCelda;
        }

        // OPCION 2: seleccionar la celda.
        // No llamamos si su valor supera lo que falta para alcanzar M.
        if (!poda || valor <= objetivo) {
            seleccionadas[fila][columna] = true;

            conCelda = subsetSum(posicion + 1, mapa, orden,
                    objetivo - valor, nuevaSumaRestante, seleccionadas,
                    todas);

            // Vuelta atras: deshacemos la seleccion.
            seleccionadas[fila][columna] = false;
        }

        return sinCelda + conCelda;
    }

    /**
     * Variante con la configuracion por defecto.
     * Por defecto se ordenan las celdas en ambas variantes (con y sin poda) y se verifican todas las soluciones encontradas.
     */
    public static long resolver(int[][] mapa, int m,
            boolean activarPoda, boolean todas) {

        return resolver(mapa, m, activarPoda, todas,
                true, true);
    }

    /**
     * Variante configurable para comparar las optimizaciones por separado.
     * ordenar=false conserva el recorrido original por filas.
     * activarValidacion=true comprueba todas las soluciones.
     *
     * Para medir tiempos, usar activarValidacion=false,
     * despues de haber verificado los resultados.
     */
    public static long resolver(int[][] mapa, int m,
            boolean activarPoda, boolean todas,
            boolean ordenar, boolean activarValidacion) {

        if (m < 0) {
            throw new IllegalArgumentException("M debe ser no negativo");
        }


        // Configuramos los atributos una sola vez por busqueda.
        // La recursion consulta poda y validar sin recibirlos como parametros.
        poda = activarPoda;
        validar = activarValidacion;

        int n = mapa.length;
        boolean[][] seleccionadas = new boolean[n][n];

        // La matriz mapa no cambia. Solo ordenamos sus posiciones.
        int[] orden = crearOrden(mapa, ordenar);

        long sumaRestante = 0;

        for (int i = 0; i < n; i++) {
            for (int j = 0; j < n; j++) {
                sumaRestante += mapa[i][j];
            }
        }

        nodos = 0;
        mInicial = m;

        return subsetSum(0, mapa, orden, m, sumaRestante,
                seleccionadas, todas);
    }

    /**
     * Devuelve las posiciones originales de las celdas.
     * Con ordenar=true las ordena de mayor a menor intensidad.
     * Esta heuristica intenta que las podas actuen antes. Considerar valores
     * grandes puede agotar pronto la suma restante o superar el objetivo.
     * No garantiza menos nodos en todas las instancias.
     * Usamos insercion sobre un array primitivo para los mapas pequenos
     * de la practica y mantenemos las coordenadas originales.
     */
    private static int[] crearOrden(int[][] mapa, boolean ordenar) {

        int n = mapa.length;
        int[] orden = new int[n * n];

        for (int i = 0; i < orden.length; i++) {
            orden[i] = i;
        }

        if (!ordenar) {
            return orden;
        }

        // Ordenacion descendente por insercion.
        for (int i = 1; i < orden.length; i++) {
            int posicion = orden[i];
            int valor = mapa[posicion / n][posicion % n];
            int j = i - 1;

            while (j >= 0
                    && mapa[orden[j] / n][orden[j] % n] < valor) {
                orden[j + 1] = orden[j];
                j--;
            }

            orden[j + 1] = posicion;
        }

        return orden;
    }

    /**
     * Verifica la solucion de manera independiente.
     * Solo se llama cuando se encuentra una solucion valida.
     */
    private static void validarSolucion(int[][] mapa,
            boolean[][] seleccionadas) {

        if (validar && !verificar(mapa, seleccionadas, mInicial)) {
            throw new IllegalStateException("Solucion incorrecta");
        }
    }

    // Comprueba la suma de las celdas elegidas independientemente.
    public static boolean verificar(int[][] mapa,
            boolean[][] seleccionadas, long m) {

        long suma = 0;

        for (int i = 0; i < mapa.length; i++) {
            for (int j = 0; j < mapa.length; j++) {
                if (seleccionadas[i][j]) {
                    suma += mapa[i][j];
                }
            }
        }

        return suma == m;
    }

    
    //====================== PRUEBAS INDEPENDIENTES ==================================	
    
    /**
     * Mide el coste completo de resolver: incluye preparar el mapa y el
     * orden (si procede), pero no verificar las soluciones.
     * Primero hace 3 iteraciones de calentamiento de la JVM.
     */
    private static double medirTiempoMedio(int[][] mapa, int m,
            boolean activarPoda, boolean ordenar, boolean todas,
            long esperado, int repeticiones) {

        for (int i = 0; i < 3; i++) {
            resolver(mapa, m, activarPoda, todas,
                    ordenar, false);
        }

        long tiempoTotal = 0;

        for (int i = 0; i < repeticiones; i++) {
            long inicio = System.nanoTime();

            long resultado = resolver(mapa, m, activarPoda, todas,
                    ordenar, false);

            tiempoTotal += System.nanoTime() - inicio;

            // Comprobacion fuera del intervalo medido.
            if (resultado != esperado) {
                throw new IllegalStateException("Resultado incorrecto");
            }
        }

        return (double) tiempoTotal / repeticiones;
    }

    /**
     * Compara las cuatro variantes de forma independiente.
     * Para cada par de configuraciones, verifica todas las soluciones
     * antes de medir. Los tiempos se expresan en nanosegundos.
     */
    public static void compararVariantes(int[][] mapa, int m,
            long solucionesEsperadas, String rutaCsv) throws IOException {

        final int REPETICIONES = 10;
        long unaEsperada = solucionesEsperadas > 0 ? 1 : 0;

        // 2 opciones de ordenacion x 2 opciones de poda.
        for (int o = 0; o < 2; o++) {
            boolean ordenar = (o == 1);

            for (int p = 0; p < 2; p++) {
                boolean activarPoda = (p == 1);

                // Verificamos primero las soluciones.
                long una = resolver(mapa, m, activarPoda, false,
                        ordenar, true);
                long nodosUna = nodos;

                long todas = resolver(mapa, m, activarPoda, true,
                        ordenar, true);
                long nodosTodas = nodos;

                if (una != unaEsperada || todas != solucionesEsperadas) {
                    throw new IllegalStateException("Prueba incorrecta");
                }

                // Medimos sin verificaciones.
                double tiempoUna = medirTiempoMedio(mapa, m, activarPoda,
                        ordenar, false, unaEsperada, REPETICIONES);
                double tiempoTodas = medirTiempoMedio(mapa, m, activarPoda,
                        ordenar, true, solucionesEsperadas, REPETICIONES);

                String etiquetaOrden = ordenar ? "SI" : "NO";
                String etiquetaPoda = activarPoda ? "SI" : "NO";

                String filaUna = String.format(Locale.US,
                        "%d,%d,%s,%s,%s,%d,%d,%.2f",
                        mapa.length, m, etiquetaOrden, etiquetaPoda, "UNA",
                        una, nodosUna, tiempoUna);
                Datos.escribirEnCsv(true, rutaCsv, filaUna);

                String filaTodas = String.format(Locale.US,
                        "%d,%d,%s,%s,%s,%d,%d,%.2f",
                        mapa.length, m, etiquetaOrden, etiquetaPoda, "TODAS",
                        todas, nodosTodas, tiempoTodas);
                Datos.escribirEnCsv(true, rutaCsv, filaTodas);
            }
        }
    }

    public static void main(String[] args) {

        int[][] mapa = {
            {5, 3, 7, 4},
            {6, 2, 1, 5},
            {9, 3, 2, 8},
            {4, 6, 5, 1}
        };

        int m = 15;
        String rutaCsv = "datos/comparacion.csv";

        try {
            Path csvPath = Path.of(rutaCsv);
            Datos.escribirEnCsv(true, rutaCsv,
                    "PRUEBAS INDEPENDIENTES COLONIA SUPREMA");

            Datos.escribirEnCsv(true, rutaCsv,
                    "Tamano,M,Ordenacion,Poda,Busqueda,Soluciones,Nodos,TiempoMedioNs");
            // Las cuatro variantes: con/sin poda y con/sin ordenacion.
            compararVariantes(mapa, m, 339, rutaCsv);

        } catch (IOException e) {
            System.err.println("Error escribiendo en " + rutaCsv + ": "
                    + e.getMessage());
        }

        // Caso especial: cuatro ceros, M=0, 2^4 subconjuntos distintos.
        int[][] ceros = {{0, 0}, {0, 0}};
        for (int o = 0; o < 2; o++) {
            for (int p = 0; p < 2; p++) {
                long totalCeros = resolver(ceros, 0, p == 1, true,
                        o == 1, true);
                if (totalCeros != 16) {
                    throw new IllegalStateException("Prueba de ceros incorrecta");
                }
            }
        }
    }
}
