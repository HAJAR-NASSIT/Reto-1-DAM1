package maquinaExpendedora;

import java.util.Scanner;
import java.util.concurrent.TimeUnit;

/**
 * Simula el funcionamiento de una máquina expendedora a través de la terminal.
 * El programa gestiona un inventario de productos, un carrito de la compra,
 * el proceso de pago y el cálculo del cambio. Está diseñado para funcionar
 * en un ciclo continuo, atendiendo a múltiples clientes.
 * 
 * 
 * @version 1.0
 * @author Grupo 4 :  Analí Chang, Hajar Nassit, Mohammed Aouragh, Solange Tragodara
 * 
 */
public class MaquinaExpendedora {

	// =================================================================================
	// --- VARIABLES GLOBALES ---
	// =================================================================================

	static Scanner teclado = new Scanner(System.in);

	// --- Mensajes de la Interfaz ---
	static String mensaje_bienvenida = "¡Bienvenido/a a Elorrieta Vending! Presione Enter para comenzar.";
	static String mensaje_menu_tipos = "\nSeleccione un tipo de producto:";
	static String mensaje_tipo_1 = "1. Bebidas";
	static String mensaje_tipo_2 = "2. Snacks";
	static String mensaje_tipo_3 = "3. Chuches";
	static String mensaje_tipo_4 = "4. Cafés";
	static String mensaje_confirmacion = "¿Estás de acuerdo con la compra? (S/N): ";
	static String mensaje_total_pagar = "Total a pagar (IVA incl.): ";
	static String mensaje_introduzca_pago = "Introduzca dinero: ";
	static String mensaje_gracias = "¡Gracias por su compra!";
	static String mensaje_dinero_faltante = "Falta: ";
	static String mensaje_su_cambio = "Su cambio es: ";
	static String mensaje_compra_cancelada = "Compra cancelada.";
	static String mensaje_siguiente_cliente = "\n----- Siguiente Cliente -----";

	// --- Inventario de Productos ---
	static String[][] productos = {
			{ "Agua", "0.50", "1" }, { "Refresco de cola", "1.25", "1" }, { "Té helado", "1.50", "1" }, {"Bebida energética", "2.50", "1"},
			{ "Patatas", "1.50", "2" }, { "Palomitas", "1.35", "2" }, { "Frutos Secos", "2.50", "2" }, {"Pipas", "1.80", "2"},
			{ "Galletas", "1.20", "3" }, { "Gominolas", "1.50", "3" }, {"Chicles", "1.20", "3"}, {"Caramelos", "1.50", "3"},
			{ "Expreso", "1.50", "4" }, { "Capuccino", "2.25", "4" }, {"Mocaccino", "2.50", "4"}, {"Latte", "2.00", "4"}
	};
	
	// --- Carrito de la Compra ---
	static int[] cantidadesCarrito = new int[productos.length];

	// --- Sistema de Cambio ---
	static int[] denominacionesCentimos = { 20000, 10000, 5000, 2000, 1000, 500, 200, 100, 50, 20, 10, 5, 2, 1 };
	static double[] denominacionesEuros = { 200.0, 100.0, 50.0, 20.0, 10.0, 5.0, 2.0, 1.0, 0.50, 0.20, 0.10, 0.05, 0.02, 0.01 };

	// =================================================================================
	// --- PROGRAMA PRINCIPAL  ---
	// =================================================================================

	/**
	 * Método principal que ejecuta el ciclo de  la máquina expendedora.
	 * Se ejecuta en un bucle infinito para atender a clientes de forma continua.
	 * @param args Argumentos por defecto de la línea de comandos.
	 */
	public static void main(String[] args) {
		while (true) {
			inicializarCarrito();
			mostrarBienvenida();
			procesoDeSeleccion();

			if (!carritoEstaVacio()) {
				procesoDePago();
			}
			
			try {
				System.out.println("\nLa máquina se reiniciará en 10 segundos...");
				TimeUnit.SECONDS.sleep(10);
			} catch (Exception e) {
			    System.out.println("Ocurrió un error inesperado durante la pausa.");
			    e.printStackTrace(); // Para depurar, saber qué ha fallado y en qué línea.
			}
			System.out.println(mensaje_siguiente_cliente);
		}
	}

	// =================================================================================
	// --- MÉTODOS AUXILIARES ---
	// =================================================================================

	/**
	 * Reinicia el array de cantidades del carrito, poniendo todos sus valores a cero.
	 * Esencial para preparar la máquina para un nuevo cliente.
	 */
	public static void inicializarCarrito() {
		for (int i = 0; i < cantidadesCarrito.length; i++) {
			cantidadesCarrito[i] = 0;
		}
	}

	/**
	 * Comprueba si se ha añadido algún producto al carrito.
	 * @return {@code true} si el carrito está vacío, {@code false} en caso contrario.
	 */
	public static boolean carritoEstaVacio() {
		for (int cantidad : cantidadesCarrito) {
			if (cantidad > 0) return false;
		}
		return true;
	}
	
	/**
	 * Muestra el mensaje de bienvenida y pausa la ejecución hasta que el usuario presione Enter.
	 */
	public static void mostrarBienvenida() {
		System.out.println(mensaje_bienvenida);
		teclado.nextLine();
	}

	// --- FASE 2: SELECCIÓN DE PRODUCTOS ---

	/**
	 * Controla el flujo completo de selección de productos. Permite al usuario
	 * ver tipos, elegir productos y decidir si continuar comprando o finalizar.
	 */
	public static void procesoDeSeleccion() {
		while (true) {
			int tipoElegido = leerOpcionTipo();
			int totalProductosEnTipo = mostrarProductosDeTipo(tipoElegido);

			if (totalProductosEnTipo > 0) {
				int productoElegido = leerOpcionProducto(totalProductosEnTipo);
				int indiceProducto = buscarIndiceDeProducto(tipoElegido, productoElegido);
				if (indiceProducto != -1) {
					actualizarCarrito(indiceProducto);
				}
			}
			
			mostrarCarrito();
			
			int opcionMenu = leerOpcionMenuSeleccion();
			if (opcionMenu == 2) { // 2 = Terminar y pasar al pago
				break;
			}
		}
	}
	
	/**
	 * Muestra un menú de opciones post-selección y gestiona la entrada del usuario.
	 * @return El número (1 o 2) de la opción elegida por el usuario.
	 */
	public static int leerOpcionMenuSeleccion() {
		System.out.println("\n¿Qué deseas hacer?");
		System.out.println("1. Elegir más productos o de otro tipo");
		System.out.println("2. Terminar y pasar al pago");
		
		while (true) {
			System.out.print("Introduce tu opción (1-2): ");
			try {
				int opcion = teclado.nextInt();
				teclado.nextLine();
				if (opcion >= 1 && opcion <= 2) {
					return opcion;
				} else {
					System.out.println("Error: Opción no válida.");
				}
			} catch (java.util.InputMismatchException e) {
				System.out.println("Error: Introduce solo números.");
				teclado.nextLine();
			}
		}
	}
	
	/**
	 * Muestra el contenido actual del carrito, incluyendo nombre, precio y cantidad de cada producto.
	 */
	public static void mostrarCarrito() {
		System.out.println("\n--- Carrito Actual ---");
		if (carritoEstaVacio()) {
			System.out.println("El carrito está vacío.");
		} else {
			for (int i = 0; i < cantidadesCarrito.length; i++) {
				if (cantidadesCarrito[i] > 0) {
					System.out.println(productos[i][0] + " (" + productos[i][1] + "€) x" + cantidadesCarrito[i]);
				}
			}
		}
	}

	// --- FASE 3: PAGO Y RESUMEN ---

	/**
	 * Controla el flujo del resumen de compra y el proceso de pago.
	 */
	public static void procesoDePago() {
		double totalAPagar = calcularTotalConIVA();
		
		mostrarResumenDetallado();
		System.out.printf(mensaje_total_pagar + "%.2f€\n", totalAPagar);

		System.out.print(mensaje_confirmacion);
		String respuesta = teclado.nextLine();

		if (respuesta.equalsIgnoreCase("S")) {
			realizarPago(totalAPagar);
			System.out.println(mensaje_gracias);
		} else {
			System.out.println(mensaje_compra_cancelada);
		}
	}

	/**
	 * Muestra un resumen detallado de la compra, con desglose de precios e IVA por cada producto.
	 */
	public static void mostrarResumenDetallado() {
		System.out.println("\n--- Resumen de Compra ---");
		for (int i = 0; i < cantidadesCarrito.length; i++) {
			if (cantidadesCarrito[i] > 0) {
				double precioSinIVA = Double.parseDouble(productos[i][1]);
				double precioConIVA = precioSinIVA * 1.21;
				System.out.printf("%s | Cantidad: %d | Precio Unitario: %.2f€ | Precio con IVA: %.2f€\n", 
					productos[i][0], cantidadesCarrito[i], precioSinIVA, precioConIVA);
			}
		}
	}
	
	/**
	 * Muestra el menú de tipos de producto y solicita una opción al usuario.
	 * Valida que la entrada sea un número dentro del rango correcto.
	 * @return El número del tipo de producto elegido por el usuario (1-4).
	 */
	public static int leerOpcionTipo() {
		System.out.println(mensaje_menu_tipos);
		System.out.println(mensaje_tipo_1); System.out.println(mensaje_tipo_2);
		System.out.println(mensaje_tipo_3); System.out.println(mensaje_tipo_4);
		while (true) {
			System.out.print("Introduce la opción deseada (1-4): ");
			try {
				int opcion = teclado.nextInt();
				teclado.nextLine();
				if (opcion >= 1 && opcion <= 4) return opcion;
				else System.out.println("Error: Debes introducir un número entre 1 y 4.");
			} catch (java.util.InputMismatchException e) {
				System.out.println("Error: Por favor, introduce solo números.");
				teclado.nextLine();
			}
		}
	}

	/**
	 * Muestra por pantalla la lista de productos que pertenecen a un tipo específico.
	 * @param tipo El número del tipo de producto a mostrar.
	 * @return El número de productos que se encontraron y mostraron para ese tipo.
	 */
	public static int mostrarProductosDeTipo(int tipo) {
		System.out.println("\n--- Productos Disponibles ---");
		int contador = 1;
		for (int i = 0; i < productos.length; i++) {
			if (Integer.parseInt(productos[i][2]) == tipo) {
				System.out.println(contador + ". " + productos[i][0] + " - " + productos[i][1] + "€");
				contador++;
			}
		}
		return contador - 1;
	}

	/**
	 * Solicita al usuario que elija un producto de la lista mostrada.
	 * Valida que la entrada sea un número dentro del rango de opciones.
	 * @param maxOpcion El número máximo de productos en la lista actual.
	 * @return El número del producto seleccionado por el usuario.
	 */
	public static int leerOpcionProducto(int maxOpcion) {
		while (true) {
			System.out.print("Introduce el número del producto que deseas (1-" + maxOpcion + "): ");
			try {
				int opcion = teclado.nextInt();
				teclado.nextLine();
				if (opcion >= 1 && opcion <= maxOpcion) return opcion;
				else System.out.println("Error: Número fuera de rango.");
			} catch (java.util.InputMismatchException e) {
				System.out.println("Error: Por favor, introduce solo números.");
				teclado.nextLine();
			}
		}
	}

	/**
	 * Convierte la selección del usuario (ej: el 2º producto del tipo 4) al índice
	 * real que ocupa ese producto en el array global {@code productos}.
	 * @param tipo El tipo de producto que se está mostrando.
	 * @param seleccion El número de orden del producto en su lista (ej: 1 para el primero).
	 * @return El índice del producto en el array {@code productos}, o -1 si no se encuentra.
	 */
	public static int buscarIndiceDeProducto(int tipo, int seleccion) {
		int contador = 1;
		for (int i = 0; i < productos.length; i++) {
			if (Integer.parseInt(productos[i][2]) == tipo) {
				if (contador == seleccion) return i;
				contador++;
			}
		}
		return -1;
	}

	/**
	 * Incrementa en uno la cantidad del producto especificado en el carrito.
	 * @param indiceProducto El índice del producto a añadir en el array {@code productos}.
	 */
	public static void actualizarCarrito(int indiceProducto) {
		cantidadesCarrito[indiceProducto]++;
		System.out.println("¡" + productos[indiceProducto][0] + " añadido al carrito!");
	}

	/**
	 * Calcula el precio total de todos los productos en el carrito, aplicando el 21% de IVA.
	 * @return El precio total final a pagar.
	 */
	public static double calcularTotalConIVA() {
		double totalSinIVA = 0;
		for (int i = 0; i < cantidadesCarrito.length; i++) {
			if (cantidadesCarrito[i] > 0) {
				totalSinIVA += Double.parseDouble(productos[i][1]) * cantidadesCarrito[i];
			}
		}
		return totalSinIVA * 1.21;
	}

	/**
	 * Gestiona el bucle de introducción de dinero por parte del usuario hasta que
	 * el importe total sea cubierto.
	 * @param totalAPagar El coste total de la compra.
	 */
	public static void realizarPago(double totalAPagar) {
		double dineroIntroducido = 0;
		while (dineroIntroducido < totalAPagar) {
			double faltante = totalAPagar - dineroIntroducido;
			System.out.printf(mensaje_dinero_faltante + "%.2f€\n", faltante);
			System.out.print(mensaje_introduzca_pago);
			try {
				double pago = teclado.nextDouble();
				teclado.nextLine();
				if (pago > 0) dineroIntroducido += pago;
				else System.out.println("Error: Por favor, introduce una cantidad positiva.");
			} catch (java.util.InputMismatchException e) {
				System.out.println("Error: Entrada no válida.");
				teclado.nextLine();
			}
		}
		double cambio = dineroIntroducido - totalAPagar;
		System.out.printf(mensaje_su_cambio + "%.2f€\n", cambio);
		int[] desglose = calcularDesgloseCambio(cambio);
		mostrarDesglose(desglose);
	}

	/**
	 * Calcula el desglose del cambio en la mínima cantidad de billetes y monedas.
	 * @param cambio La cantidad de dinero a devolver.
	 * @return Un array de enteros donde cada posición representa la cantidad de una
	 *         denominación a devolver.
	 */
	public static int[] calcularDesgloseCambio(double cambio) {
		int cambioEnCentimos = (int) Math.round(cambio * 100);
		int[] conteo = new int[denominacionesCentimos.length];
		for (int i = 0; i < denominacionesCentimos.length; i++) {
			if (cambioEnCentimos >= denominacionesCentimos[i]) {
				conteo[i] = cambioEnCentimos / denominacionesCentimos[i];
				cambioEnCentimos %= denominacionesCentimos[i];
			}
		}
		return conteo;
	}

	/**
	 * Muestra por pantalla el desglose del cambio de forma legible para el usuario.
	 * @param desglose El array de enteros con las cantidades de cada denominación.
	 */
	public static void mostrarDesglose(int[] desglose) {
		System.out.println("Desglose del cambio:");
		for (int i = 0; i < desglose.length; i++) {
			if (desglose[i] > 0) {
				if (denominacionesEuros[i] >= 5) {
					System.out.println("- " + desglose[i] + " billete(s) de " + (int) denominacionesEuros[i] + "€");
				} else {
					System.out.println("- " + desglose[i] + " moneda(s) de " + denominacionesEuros[i] + "€");
				}
			}
		}
	}
}