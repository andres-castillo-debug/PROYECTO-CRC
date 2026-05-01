/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

    
package frontera;

import entidades.Fantasma;
import entidades.Pacman;
import estructura.Laberinto;

import java.util.List;

/**
 * TARJETA CRC: Pantalla de Juego
 * Tipo: Frontera
 *
 * RESPONSABILIDADES:
 *   - Renderizar el estado del laberinto en consola/pantalla
 *   - Mostrar la puntuacion y vidas actuales
 *   - Mostrar mensajes del sistema (nivel nuevo, game over)
 *   - NO calcula puntuacion (solo la visualiza)
 *
 * COLABORADORES:
 *   - Pacman     (lee posicion y estado para dibujar)
 *   - Fantasma[] (lee posiciones para dibujar)
 *   - Laberinto  (lee mapa y puntos para dibujar)
 *
 * PRINCIPIO: La Frontera NO sabe como se calculan los puntos;
 *            solo sabe como mostrarlos. (Pressman 6.5.4)
 */
public class PantallaJuego {

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Renderizar el estado completo del juego.
     * La Frontera solo DIBUJA; no toma decisiones.
     */
    public void renderizarEstado(Pacman pacman, List<Fantasma> fantasmas,
                                  Laberinto laberinto, int nivel) {
        System.out.println("\n========================================");
        System.out.println(" PACMAN CRC  |  Nivel: " + nivel
                + "  |  Vidas: " + pacman.getVidas()
                + "  |  Puntos: " + pacman.getPuntuacion());
        System.out.println("========================================");

        dibujarMapa(pacman, fantasmas, laberinto);

        System.out.println("----------------------------------------");
        System.out.println(" Pacman: (" + pacman.getX() + "," + pacman.getY() + ")"
                + (pacman.isEnModoPoder() ? " [PODER!]" : ""));

        for (Fantasma f : fantasmas) {
            System.out.println(" " + f.getNombre() + ": (" + f.getX() + "," + f.getY() + ")"
                    + " [" + f.getEstado() + "]");
        }

        System.out.println(" Puntos restantes: " + laberinto.contarPuntosRestantes());
        System.out.println("========================================\n");
    }

    /**
     * Responsabilidad: Dibujar el mapa caracter por caracter.
     * Superpone entidades sobre la estructura del laberinto.
     */
    private void dibujarMapa(Pacman pacman, List<Fantasma> fantasmas, Laberinto laberinto) {
        int[][] mapa = laberinto.getMapa();

        for (int fila = 0; fila < laberinto.getAlto(); fila++) {
            StringBuilder linea = new StringBuilder(" ");
            for (int col = 0; col < laberinto.getAncho(); col++) {

                // Verificar si hay una entidad en esta celda
                if (pacman.getX() == col && pacman.getY() == fila) {
                    linea.append(pacman.isEnModoPoder() ? "P*" : "P ");
                    continue;
                }

                boolean esFantasma = false;
                for (Fantasma f : fantasmas) {
                    if (f.getX() == col && f.getY() == fila) {
                        linea.append("F ");
                        esFantasma = true;
                        break;
                    }
                }
                if (esFantasma) continue;

                // Dibujar la celda del laberinto
                if (mapa[fila][col] == 1) {
                    linea.append("##");
                } else {
                    var punto = laberinto.obtenerPuntoEn(col, fila);
                    if (punto != null && !punto.isConsumido()) {
                        linea.append(punto.isEsPowerUp() ? "O " : ". ");
                    } else {
                        linea.append("  ");
                    }
                }
            }
            System.out.println(linea);
        }
    }

    /**
     * Responsabilidad: Mostrar un mensaje informativo del sistema.
     * @param mensaje texto a mostrar
     */
    public void mostrarMensaje(String mensaje) {
        System.out.println("\n>>> " + mensaje + " <<<\n");
    }

    /**
     * Responsabilidad: Mostrar la pantalla de fin de partida.
     * @param victoria true si el jugador gano
     * @param puntuacion puntuacion final
     */
    public void mostrarMensajeFinPartida(boolean victoria, int puntuacion) {
        System.out.println("\n========================================");
        if (victoria) {
            System.out.println("   FELICITACIONES - HAS GANADO!");
        } else {
            System.out.println("   GAME OVER");
        }
        System.out.println("   Puntuacion Final: " + puntuacion);
        System.out.println("========================================\n");
    }
}

