package operacionStrix;

/**
 * Problema 3: La Colonia Suprema (Subset Sum).
 *
 * Backtracking sobre las celdas del mapa. Cada celda se puede elegir una vez.
 * "objetivo" indica la intensidad que falta para alcanzar M.
 *
 * Las dos podas son: objetivo negativo y suma restante insuficiente.
 * Se puede ordenar el orden de exploracion, sin modificar el mapa original.
 * Con todas=false se detiene la busqueda en la primera solucion.
 *
 * Para N x N: O(2^(N^2)) llamadas en el peor caso y O(N^2)
 * espacio auxiliar. La ordenacion por insercion cuesta O(N^4).
 * Verificar o imprimir cada solucion añade O(N^2) por solucion.
 */
public class ColoniaSuprema {

    // Atributos de clase: la misma configuracion para toda la recursion.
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
     * @param mostrar true para imprimir las soluciones
     * @return numero de soluciones encontradas
     */
    public static long subsetSum(int posicion, int[][] mapa, int[] orden,
            long objetivo, long sumaRestante, boolean[][] seleccionadas,
            boolean todas, boolean mostrar) {

        nodos++;

        // Comprobamos las podas, tambien en el nodo raiz.
        if (poda && (objetivo < 0 || sumaRestante < objetivo)) {
            return 0;
        }

        // Terminacion anticipada SOLO si buscamos una solucion.
        // Las celdas todavia no decididas permanecen en false.
        // Se aplica tanto con poda como sin poda para comparar ambas.
        if (!todas && objetivo == 0) {
            registrarSolucion(mapa, seleccionadas, mostrar);
            return 1;
        }

        // Caso base: hemos decidido todas las celdas.
        // Si buscamos todas las soluciones, no nos detenemos antes:
        // podria haber celdas de valor 0 que generen otras soluciones.
        if (posicion == orden.length) {
            if (objetivo == 0) {
                registrarSolucion(mapa, seleccionadas, mostrar);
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
                    todas, mostrar);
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
                    todas, mostrar);

            // Vuelta atras: deshacemos la seleccion.
            seleccionadas[fila][columna] = false;
        }

        return sinCelda + conCelda;
    }

    /**
     * Mantiene la llamada original al metodo resolver.
     * Por defecto se ordenan las celdas en ambas variantes (con y sin poda).
     * Por defecto se verifican todas las soluciones encontradas.
     * Si mostrar=true, se imprime cada solucion encontrada.
     */
    public static long resolver(int[][] mapa, int m,
            boolean activarPoda, boolean todas, boolean mostrar) {

        return resolver(mapa, m, activarPoda, todas, mostrar,
                true, true);
    }

    /**
     * Variante configurable para comparar las optimizaciones por separado.
     * ordenar=false conserva el recorrido original por filas.
     * activarValidacion=true comprueba todas las soluciones.
     * mostrar=true imprime todas las soluciones que encuentre la busqueda.
     *
     * Para medir tiempos, usar mostrar=false y activarValidacion=false,
     * despues de haber verificado los resultados.
     */
    public static long resolver(int[][] mapa, int m,
            boolean activarPoda, boolean todas, boolean mostrar,
            boolean ordenar, boolean activarValidacion) {

        if (m < 0) {
            throw new IllegalArgumentException("M debe ser no negativo");
        }

        comprobarMapa(mapa);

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
                seleccionadas, todas, mostrar);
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
     * Verifica e imprime de manera independiente.
     * Solo se llama cuando se encuentra una solucion valida.
     */
    private static void registrarSolucion(int[][] mapa,
            boolean[][] seleccionadas, boolean mostrar) {

        if (validar && !verificar(mapa, seleccionadas, mInicial)) {
            throw new IllegalStateException("Solucion incorrecta");
        }

        if (mostrar) {
            imprimirSolucion(mapa, seleccionadas);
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

    // Visualiza el mapa y las coordenadas elegidas.
    public static void imprimirSolucion(int[][] mapa,
            boolean[][] seleccionadas) {

        long suma = 0;
        int elegidas = 0;
        StringBuilder celdas = new StringBuilder();

        System.out.println("Leyenda: * seleccionada | . no seleccionada");

        for (int i = 0; i < mapa.length; i++) {
            StringBuilder linea = new StringBuilder();

            for (int j = 0; j < mapa.length; j++) {
                if (seleccionadas[i][j]) {
                    linea.append("* ");
                    celdas.append("(").append(i).append(",")
                            .append(j).append(")=")
                            .append(mapa[i][j]).append(" ");
                    suma += mapa[i][j];
                    elegidas++;
                } else {
                    linea.append(". ");
                }
            }

            System.out.println(linea.toString().trim());
        }

        if (elegidas == 0) {
            celdas.append("ninguna (subconjunto vacio)");
        }

        System.out.println("Celdas: " + celdas.toString().trim());
        System.out.println("Suma: " + suma + " (M = " + mInicial + ")"
                + (suma == mInicial ? " -> VERIFICADA" : " -> ERROR"));
        System.out.println();
    }

    // Las podas solo son correctas para matrices cuadradas no negativas.
    private static void comprobarMapa(int[][] mapa) {
        if (mapa == null || mapa.length == 0) {
            throw new IllegalArgumentException("Mapa vacio");
        }

        int n = mapa.length;

        for (int i = 0; i < n; i++) {
            if (mapa[i] == null || mapa[i].length != n) {
                throw new IllegalArgumentException("Mapa no cuadrado");
            }
            for (int j = 0; j < n; j++) {
                if (mapa[i][j] < 0) {
                    throw new IllegalArgumentException(
                            "Las intensidades deben ser no negativas");
                }
            }
        }
    }

    /**
     * Muestra el orden de las celdas que va a considerar el backtracking.
     * No altera el mapa: cada valor conserva sus coordenadas originales.
     */
    private static void mostrarOrden(int[][] mapa, boolean ordenar) {
        int n = mapa.length;
        int[] orden = crearOrden(mapa, ordenar);

        System.out.println(ordenar
                ? "CON ORDENACION (intensidad descendente):"
                : "SIN ORDENACION (recorrido por filas):");

        System.out.print("Indices:      ");
        for (int i = 0; i < orden.length; i++) {
            System.out.print(orden[i] + " ");
        }
        System.out.println();

        System.out.print("Intensidades: ");
        for (int i = 0; i < orden.length; i++) {
            int fila = orden[i] / n;
            int columna = orden[i] % n;
            System.out.print(mapa[fila][columna] + " ");
        }
        System.out.println();

        System.out.print("Coordenadas:  ");
        for (int i = 0; i < orden.length; i++) {
            System.out.print("(" + orden[i] / n + ","
                    + orden[i] % n + ") ");
        }
        System.out.println();
    }

    /**
     * Mide el coste completo de resolver: incluye preparar el mapa y el
     * orden (si procede), pero no imprimir ni verificar las soluciones.
     * Primero hace 3 iteraciones de calentamiento de la JVM.
     */
    private static double medirTiempoMedio(int[][] mapa, int m,
            boolean activarPoda, boolean ordenar, boolean todas,
            long esperado, int repeticiones) {

        for (int i = 0; i < 3; i++) {
            resolver(mapa, m, activarPoda, todas, false,
                    ordenar, false);
        }

        long tiempoTotal = 0;

        for (int i = 0; i < repeticiones; i++) {
            long inicio = System.nanoTime();

            long resultado = resolver(mapa, m, activarPoda, todas,
                    false, ordenar, false);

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
            long solucionesEsperadas) {

        final int REPETICIONES = 10;
        long unaEsperada = solucionesEsperadas > 0 ? 1 : 0;

        System.out.println("\n=== COMPARACION EXPERIMENTAL ===");
        System.out.println("M = " + m + " | N = " + mapa.length);
        System.out.println("3 calentamientos y " + REPETICIONES
                + " mediciones por variante y tipo de busqueda");
        System.out.println("Tiempo medio (ns); incluye la ordenacion.");
        System.out.println();

        System.out.printf("%-12s %-8s %-15s %12s %12s %18s%n",
                "Ordenacion", "Poda", "Busqueda", "Soluciones",
                "Nodos", "Tiempo medio (ns)");

        // 2 opciones de ordenacion x 2 opciones de poda.
        for (int o = 0; o < 2; o++) {
            boolean ordenar = (o == 1);

            for (int p = 0; p < 2; p++) {
                boolean activarPoda = (p == 1);

                // Verificamos primero, sin imprimir durante la busqueda.
                long una = resolver(mapa, m, activarPoda, false, false,
                        ordenar, true);
                long nodosUna = nodos;

                long todas = resolver(mapa, m, activarPoda, true, false,
                        ordenar, true);
                long nodosTodas = nodos;

                if (una != unaEsperada || todas != solucionesEsperadas) {
                    throw new IllegalStateException("Prueba incorrecta");
                }

                // Medimos sin impresiones ni verificaciones.
                double tiempoUna = medirTiempoMedio(mapa, m, activarPoda,
                        ordenar, false, unaEsperada, REPETICIONES);
                double tiempoTodas = medirTiempoMedio(mapa, m, activarPoda,
                        ordenar, true, solucionesEsperadas, REPETICIONES);

                String etiquetaOrden = ordenar ? "SI" : "NO";
                String etiquetaPoda = activarPoda ? "SI" : "NO";

                System.out.printf(java.util.Locale.ROOT,
                        "%-12s %-8s %-15s %12d %12d %18.2f%n",
                        etiquetaOrden, etiquetaPoda, "UNA",
                        una, nodosUna, tiempoUna);

                System.out.printf(java.util.Locale.ROOT,
                        "%-12s %-8s %-15s %12d %12d %18.2f%n",
                        etiquetaOrden, etiquetaPoda, "TODAS",
                        todas, nodosTodas, tiempoTodas);
            }
        }
    }

    // PRUEBAS TEMPORALES: integrar despues con el Main y el lector CSV comun.
    public static void main(String[] args) {

        int[][] mapa = {
            {5, 3, 7, 4},
            {6, 2, 1, 5},
            {9, 3, 2, 8},
            {4, 6, 5, 1}
        };

        int m = 15;

        System.out.println("=== ORDEN DE EXPLORACION ===");
        mostrarOrden(mapa, false);
        System.out.println();
        mostrarOrden(mapa, true);

        // Mostramos ambas busquedas con la poda activada para apreciar
        // las diferencias de recorrido y de soluciones encontradas.
        for (int o = 0; o < 2; o++) {
            boolean ordenar = (o == 1);

            System.out.println(ordenar
                    ? "\n=== CON ORDENACION (CON PODA) ==="
                    : "\n=== SIN ORDENACION (CON PODA) ===");

            System.out.println("Buscando una solucion:");
            long resultado = resolver(mapa, m, true, false, true,
                    ordenar, true);

            if (resultado == 0) {
                System.out.println("No existe solucion");
            }
            System.out.println("Nodos explorados: " + nodos);

            System.out.println("\nBuscando todas las soluciones:");

            resultado = resolver(mapa, m, true, true, false,
                    ordenar, true);

            System.out.println("Total de soluciones: " + resultado);
            System.out.println("Nodos explorados: " + nodos);
        }

        // Las cuatro variantes: con/sin poda y con/sin ordenacion.
        compararVariantes(mapa, m, 339);

        // Caso especial: cuatro ceros, M=0, 2^4 subconjuntos distintos.
        int[][] ceros = {{0, 0}, {0, 0}};
        for (int o = 0; o < 2; o++) {
            for (int p = 0; p < 2; p++) {
                long totalCeros = resolver(ceros, 0, p == 1, true,
                        false, o == 1, true);
                if (totalCeros != 16) {
                    throw new IllegalStateException("Prueba de ceros incorrecta");
                }
            }
        }

        System.out.println("\nPrueba de ceros: 16 soluciones en las 4 variantes (OK)");
    }
}
