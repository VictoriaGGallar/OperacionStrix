package operacionStrix;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Datos {
//TODO: Leer y validar archivos CSV

	//Vic: Esto esta hecho por la profesora, voto por cambiar los sysos por loggers :)
	public static int[][] leerCSV(String archivo) throws IOException {

		BufferedReader br = new BufferedReader(new FileReader(archivo));
		String linea;
		int filas = 0;
		int columnas = 0;
		// Primera lectura: contar filas y columnas
		while ((linea = br.readLine()) != null) {

			if (filas == 0) {
				columnas = linea.split(",", -1).length;
			}
			filas++;
		}
		br.close();
		// Crear matriz con las dimensiones obtenidas
		int[][] matriz = new int[filas][columnas];

		// Segunda lectura: cargar los valores
		br = new BufferedReader(new FileReader(archivo));
		int i = 0;
		while ((linea = br.readLine()) != null) {
			String[] valores = linea.split(",", -1);
			if (valores.length != columnas) {
				br.close();
				throw new IOException("Número de columnas incorrecto");
			}

			for (int j = 0; j < columnas; j++) {
				matriz[i][j] = Integer.parseInt(valores[j].trim());
				if (matriz[i][j] < 0) {
					br.close();
					throw new IOException("No se permiten valores negativos");
				}
			}
			i++;
		}

		br.close();
		return matriz;
	}

	public static void main(String[] args) {

		try {
			int[][] mapa = leerCSV("data/colonia.csv");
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
