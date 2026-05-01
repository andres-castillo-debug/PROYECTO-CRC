/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package frontera;

import entidades.Direccion;

import java.util.Scanner;

/**
 * TARJETA CRC: Entrada de Teclado
 * Tipo: Frontera
 *
 * RESPONSABILIDADES:
 *   - Capturar la entrada del usuario desde el teclado
 *   - Traducir el input de texto a una Direccion valida del dominio
 *   - Proveer el input al Motor de Juego en cada frame
 *
 * COLABORADORES:
 *   - MotorDeJuego (receptor del input procesado)
 *
 * ANALOGIA SynapseLogic:
 *   EntradaTeclado es el JFileChooser del proyecto:
 *   la puerta de entrada de datos externos al sistema.
 */
public class EntradaTeclado {

    // -------------------------------------------------------------------------
    // ATRIBUTOS
    // -------------------------------------------------------------------------
    private final Scanner scanner;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public EntradaTeclado() {
        this.scanner = new Scanner(System.in);
        System.out.println("[EntradaTeclado] Sistema de input inicializado.");
        System.out.println("[EntradaTeclado] Comandos: W=Arriba, S=Abajo, A=Izquierda, D=Derecha, Q=Salir");
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Capturar y traducir el input del usuario.
     * La Frontera SOLO traduce el input; no toma decisiones de juego.
     *
     * @return Direccion resultante del input del usuario
     */
    public Direccion capturarInput() {
        System.out.print("\nIngrese direccion (W/A/S/D) o Q para salir: ");
        String entrada = scanner.nextLine().trim().toUpperCase();

        return switch (entrada) {
            case "W" -> Direccion.ARRIBA;
            case "S" -> Direccion.ABAJO;
            case "A" -> Direccion.IZQUIERDA;
            case "D" -> Direccion.DERECHA;
            case "Q" -> null; // Señal de salida
            default  -> {
                System.out.println("[EntradaTeclado] Input no reconocido. Sin movimiento.");
                yield Direccion.NINGUNA;
            }
        };
    }

    /**
     * Responsabilidad: Liberar recursos del scanner.
     */
    public void cerrar() {
        scanner.close();
        System.out.println("[EntradaTeclado] Scanner cerrado.");
    }
}

