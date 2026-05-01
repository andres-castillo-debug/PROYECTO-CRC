/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import control.MotorDeJuego;
import entidades.Direccion;
import frontera.EntradaTeclado;

/**
 * Punto de entrada principal del sistema Pacman CRC.
 *
 * Arquitectura basada en la metodologia Clase-Responsabilidad-Colaborador
 * segun Roger Pressman - Ingenieria de Software (6ta Edicion)
 *
 * Capas del sistema:
 *   entidades/  -> Clases de dominio (Pacman, Fantasma, Punto)
 *   estructura/ -> Estructuras de datos del dominio (Laberinto)
 *   control/    -> Logica de negocio y coordinacion (MotorDeJuego, IAFantasma)
 *   frontera/   -> I/O y visualizacion (PantallaJuego, EntradaTeclado)
 */
public class Main {

    public static void main(String[] args) {

        System.out.println("=========================================");
        System.out.println("  PACMAN CRC - Modelado Pressman (6ed)  ");
        System.out.println("=========================================\n");

        MotorDeJuego   motor  = new MotorDeJuego();
        EntradaTeclado teclado = new EntradaTeclado();

        // Coordinar inicio de partida (Responsabilidad del MotorDeJuego)
        motor.iniciarPartida();

        // Game Loop principal
        while (motor.isPartidaActiva() && !motor.isJuegoTerminado()) {

            // Capturar input del usuario (Responsabilidad de EntradaTeclado)
            Direccion input = teclado.capturarInput();

            // Señal de salida manual
            if (input == null) {
                System.out.println("\n[Main] Partida abandonada por el usuario.");
                motor.terminarPartida(false);
                break;
            }

            // Delegar la actualizacion al Motor (COLABORACION PRINCIPAL)
            motor.actualizarFrame(input);
        }

        // Liberar recursos
        teclado.cerrar();
        System.out.println("[Main] Sistema terminado correctamente.");
    }
}

