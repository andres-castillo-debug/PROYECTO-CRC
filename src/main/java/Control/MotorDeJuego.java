/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package control;

import entidades.Direccion;
import entidades.EstadoFantasma;
import entidades.Fantasma;
import entidades.Pacman;
import estructura.Laberinto;
import frontera.PantallaJuego;

import java.util.ArrayList;
import java.util.List;

/**
 * TARJETA CRC: Motor de Juego
 * Tipo: Controlador
 *
 * RESPONSABILIDADES:
 *   - Coordinar el inicio y fin de la partida
 *   - Actualizar el estado global del sistema en cada frame (game loop)
 *   - Gestionar el sistema de vidas y niveles
 *   - Detectar colisiones entre Pacman y Fantasmas
 *   - Verificar condiciones de victoria y derrota
 *   - Notificar a la Pantalla cuando el estado cambia
 *
 * COLABORADORES:
 *   - Pacman          (entidad principal a controlar)
 *   - Fantasma[]      (enemigos a gestionar)
 *   - Laberinto       (estado del nivel)
 *   - IAFantasma      (delegado para mover los fantasmas)
 *   - PantallaJuego   (para actualizar la visualizacion)
 */
public class MotorDeJuego {

    // -------------------------------------------------------------------------
    // ATRIBUTOS (lo que el Motor SABE)
    // -------------------------------------------------------------------------
    private Pacman          pacman;
    private final List<Fantasma>  fantasmas;
    private Laberinto       laberinto;
    private IAFantasma      iaFantasma;
    private PantallaJuego   pantalla;

    private int     nivel;
    private boolean partidaActiva;
    private boolean juegoTerminado;
    private int     timerModoPoder;

    private static final int DURACION_MODO_PODER = 20; // frames

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public MotorDeJuego() {
        this.fantasmas      = new ArrayList<>();
        this.nivel          = 1;
        this.partidaActiva  = false;
        this.juegoTerminado = false;
        this.timerModoPoder = 0;
        System.out.println("[MotorDeJuego] Sistema de control instanciado.");
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Coordinar el inicio de la partida.
     * Inicializa todos los colaboradores y arranca el game loop.
     */
    public void iniciarPartida() {
        System.out.println("\n=== INICIANDO PARTIDA - Nivel " + nivel + " ===");

        // Construir colaboradores
        laberinto  = new Laberinto();
        iaFantasma = new IAFantasma(laberinto);
        pantalla   = new PantallaJuego();

        // Crear Pacman
        pacman = new Pacman(1, 1, laberinto);

        // Crear fantasmas
        fantasmas.clear();
        fantasmas.add(new Fantasma("Blinky", 8, 1, laberinto));
        fantasmas.add(new Fantasma("Pinky",  8, 8, laberinto));

        partidaActiva  = true;
        juegoTerminado = false;

        // Mostrar estado inicial
        pantalla.renderizarEstado(pacman, fantasmas, laberinto, nivel);

        System.out.println("[MotorDeJuego] Partida iniciada correctamente.");
    }

    /**
     * Responsabilidad: Actualizar el estado global en cada frame.
     * Este es el GAME LOOP central.
     *
     * @param inputDireccion direccion ingresada por el usuario en este frame
     */
    public void actualizarFrame(Direccion inputDireccion) {
        if (!partidaActiva || juegoTerminado) return;

        System.out.println("\n--- Frame: Input=" + inputDireccion + " ---");

        // 1. Transmitir input del usuario a Pacman
        if (inputDireccion != Direccion.NINGUNA) {
            pacman.cambiarDireccion(inputDireccion);
        }

        // 2. Mover a Pacman (Pacman delega validacion al Laberinto)
        pacman.mover();

        // 3. Mover a cada Fantasma usando la IA
        for (Fantasma fantasma : fantasmas) {
            iaFantasma.actualizarMovimiento(fantasma, pacman);
        }

        // 4. Detectar colisiones Pacman-Fantasma
        detectarColisiones();

        // 5. Gestionar el timer del modo poder
        gestionarModoPoder();

        // 6. Verificar condiciones de nivel completado
        if (laberinto.nivelCompletado()) {
            avanzarNivel();
            return;
        }

        // 7. Verificar condicion de Game Over
        if (!pacman.isVivo()) {
            terminarPartida(false);
            return;
        }

        // 8. Actualizar la pantalla (COLABORADOR: PantallaJuego)
        pantalla.renderizarEstado(pacman, fantasmas, laberinto, nivel);
    }

    /**
     * Responsabilidad: Detectar y resolver colisiones entre Pacman y Fantasmas.
     * Es responsabilidad del Motor detectar la colision; Pacman reacciona.
     */
    private void detectarColisiones() {
        for (Fantasma fantasma : fantasmas) {
            if (fantasma.getX() == pacman.getX() && fantasma.getY() == pacman.getY()) {
                System.out.println("[MotorDeJuego] Colision detectada con " + fantasma.getNombre());
                // Pacman reacciona: decide el resultado segun estados
                pacman.reaccionarColision(fantasma);

                // Si Pacman pierde una vida, asustar a los demas fantasmas no aplica
                if (!pacman.isVivo()) break;
            }
        }

        // Si Pacman activo modo poder, asustar a todos los fantasmas
        if (pacman.isEnModoPoder()) {
            timerModoPoder = DURACION_MODO_PODER;
            fantasmas.stream()
                     .filter(f -> f.getEstado() == EstadoFantasma.CAZADOR)
                     .forEach(Fantasma::asustarse);
        }
    }

    /**
     * Responsabilidad: Gestionar la duracion del modo poder de Pacman.
     */
    private void gestionarModoPoder() {
        if (pacman.isEnModoPoder()) {
            timerModoPoder--;
            if (timerModoPoder <= 0) {
                pacman.desactivarModoPoder();
                fantasmas.stream()
                         .filter(f -> f.getEstado() == EstadoFantasma.ASUSTADO)
                         .forEach(Fantasma::recuperarse);
            }
        }
    }

    /**
     * Responsabilidad: Gestionar el sistema de vidas y avance de nivel.
     * COLABORADOR: PantallaJuego (notificacion de nuevo nivel)
     */
    private void avanzarNivel() {
        nivel++;
        System.out.println("\n[MotorDeJuego] NIVEL COMPLETADO! Avanzando a nivel " + nivel);
        laberinto.reponerPuntos();
        pacman.reiniciar(1, 1);
        fantasmas.forEach(f -> {});
        pantalla.mostrarMensaje("NIVEL " + nivel + " - PREPARADO!");
    }

    /**
     * Responsabilidad: Terminar la partida.
     * @param victoria true si el jugador gano, false si perdio
     */
    public void terminarPartida(boolean victoria) {
        partidaActiva  = false;
        juegoTerminado = true;
        String mensaje = victoria ? "VICTORIA - Puntuacion final: " : "GAME OVER - Puntuacion final: ";
        System.out.println("\n[MotorDeJuego] " + mensaje + pacman.getPuntuacion());
        pantalla.mostrarMensajeFinPartida(victoria, pacman.getPuntuacion());
    }

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------
    public boolean isPartidaActiva()  { return partidaActiva; }
    public boolean isJuegoTerminado() { return juegoTerminado; }
    public int getNivel()             { return nivel; }
    public Pacman getPacman()         { return pacman; }
}

