package operacionStrix;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;

public class Datos {

	private static final Logger LOGGER = Logger.getLogger(Datos.class.getName());

	// Lector común para los CSV
	public static int[][] leerCSV(String archivo) throws IOException {
		String linea;
		int filas = 0;
		int columnas = 0;

		// Primera lectura: obtener y comprobar las dimensiones.
		try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
			while ((linea = br.readLine()) != null) {
				String[] valores = linea.split(",", -1);

				if (filas == 0) {
					columnas = valores.length;
				} else if (valores.length != columnas) {
					throw new IOException(archivo + ": número de columnas incorrecto" + " en la fila " + (filas + 1));
				}

				filas++;
			}
		}

		if (filas == 0) {
			throw new IOException(archivo + ": el fichero está vacío");
		}

		int[][] matriz = new int[filas][columnas];

		// Segunda lectura: cargar y comprobar los valores.
		try (BufferedReader br = new BufferedReader(new FileReader(archivo))) {
			int i = 0;

			while ((linea = br.readLine()) != null) {
				String[] valores = linea.split(",", -1);

				for (int j = 0; j < columnas; j++) {
					matriz[i][j] = validarValor(valores[j], archivo, i, j);
				}
				i++;
			}
		}

		LOGGER.info("CSV leído correctamente: " + archivo);
		return matriz;
	}

	private static int validarValor(String valor, String archivo, int fila, int columna) throws IOException {

		valor = valor.trim();

		String posicion = archivo + ": celda (" + fila + "," + columna + ")";

		if (valor.isEmpty()) {
			throw new IOException(posicion + " vacía");
		}

		int numero;

		try {
			numero = Integer.parseInt(valor);
		} catch (NumberFormatException e) {
			throw new IOException(posicion + " no contiene un entero válido", e);
		}

		if (numero < 0) {
			throw new IOException(posicion + " contiene un valor negativo");
		}

		return numero;
	}

	// El mapa de feromonas debe ser una matriz cuadrada N x N.
	public static int[][] leerMapa(String archivo) throws IOException {
		int[][] mapa = leerCSV(archivo);

		if (mapa.length != mapa[0].length) {
			throw new IOException(archivo + ": el mapa debe ser cuadrado");
		}

		return mapa;
	}

	// Las cámaras deben ser pares de coordenadas válidos y distintos.
	public static int[][] leerCamaras(String archivo, int[][] mapa) throws IOException {
		int[][] camaras = leerCSV(archivo);

		if (camaras[0].length != 2) {
			throw new IOException(archivo + ": cada cámara debe tener dos coordenadas");
		}

		// Permite detectar cámaras repetidas sin utilizar colecciones.
		boolean[][] ocupadas = new boolean[mapa.length][mapa[0].length];

		for (int i = 0; i < camaras.length; i++) {
			int fila = camaras[i][0];
			int columna = camaras[i][1];

			validarCoordenada(fila, columna, mapa, archivo);

			if (ocupadas[fila][columna]) {
				throw new IOException(archivo + ": cámara repetida en (" + fila + "," + columna + ")");
			}

			ocupadas[fila][columna] = true;
		}

		return camaras;
	}

	// El alimento se representa mediante una única coordenada.
	public static int[] leerAlimento(String archivo, int[][] mapa) throws IOException {
		int[][] alimento = leerCSV(archivo);

		if (alimento.length != 1 || alimento[0].length != 2) {
			throw new IOException(archivo + ": debe contener una única coordenada");
		}

		validarCoordenada(alimento[0][0], alimento[0][1], mapa, archivo);

		return alimento[0];
	}

	// Comprueba que una coordenada esté dentro de los límites del mapa.
	private static void validarCoordenada(int fila, int columna, int[][] mapa, String archivo) throws IOException {
		if (fila < 0 || fila >= mapa.length || columna < 0 || columna >= mapa[0].length) {
			throw new IOException(archivo + ": coordenada fuera del mapa (" + fila + "," + columna + ")");
		}
	}

	public static void escribirEnCsv(boolean append, String path, String fila) throws IOException {
		if (path == null || path.isBlank()) {
			throw new IOException("La ruta del CSV no puede estar vacía");
		}
		if (fila == null) {
			throw new IOException(path + ": la fila no puede ser nula");
		}

		Path ruta = Path.of(path);
		Path padre = ruta.getParent();
		if (padre != null) {
			Files.createDirectories(padre);
		}

		try (BufferedWriter bw = new BufferedWriter(new FileWriter(ruta.toFile(), append))) {
			bw.write(fila);
			bw.newLine();
		}

		LOGGER.info("CSV escrito correctamente: " + path);
	}
}
