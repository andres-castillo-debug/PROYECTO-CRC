/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package entidades;

import estructura.Laberinto;

/**
 * TARJETA CRC: Pacman
 * Tipo: Entidad
 *
 * RESPONSABILIDADES:
 *   - Mantener su posicion (x, y) en el mapa
 *   - Cambiar de direccion segun input del usuario
 *   - Notificar cuando consume un Punto
 *   - Reaccionar ante colision con un Fantasma
 *   - Gestionar su propio estado (vivo/muerto)
 *
 * COLABORADORES:
 *   - Laberinto  (valida si el movimiento es posible)
 *   - Punto      (solicita ser recolectado)
 *   - Fantasma   (detecta colision)
 */
public class Pacman {

    // -------------------------------------------------------------------------
    // ATRIBUTOS (lo que Pacman SABE)
    // -------------------------------------------------------------------------
    private int x;
    private int y;
    private int puntuacion;
    private int vidas;
    private boolean vivo;
    private boolean enModoPoder;
    private Direccion direccionActual;
    private Direccion direccionPendiente;

    // Colaborador estructural
    private final Laberinto laberinto;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public Pacman(int xInicial, int yInicial, Laberinto laberinto) {
        this.x                  = xInicial;
        this.y                  = yInicial;
        this.laberinto          = laberinto;
        this.puntuacion         = 0;
        this.vidas              = 3;
        this.vivo               = true;
        this.enModoPoder        = false;
        this.direccionActual    = Direccion.NINGUNA;
        this.direccionPendiente = Direccion.NINGUNA;
        System.out.println("[Pacman] Inicializado en posicion (" + x + "," + y + ")");
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES (lo que Pacman HACE)
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Cambiar la direccion de movimiento segun el input.
     * COLABORADOR: EntradaTeclado (quien invoca este metodo)
     *
     * @param nuevaDireccion la direccion solicitada por el usuario
     */
    public void cambiarDireccion(Direccion nuevaDireccion) {
        this.direccionPendiente = nuevaDireccion;
        System.out.println("[Pacman] Direccion pendiente registrada: " + nuevaDireccion);
    }

    /**
     * Responsabilidad: Intentar moverse en la direccion actual.
     * PATRON: Pacman como CLIENTE, Laberinto como SERVIDOR.
     *
     * Escenario (Seccion 3 del documento):
     *   1. Pacman recibe instruccion de moverse
     *   2. Pacman NO sabe si hay pared -> delega al Laberinto
     *   3. Laberinto valida y responde
     *   4. Pacman actualiza o ignora el movimiento
     */
    public void mover() {
        if (!vivo) return;

        // Intentar primero la direccion pendiente (solicitada por el usuario)
        if (direccionPendiente != Direccion.NINGUNA) {
            int nuevoX = x + direccionPendiente.getDeltaX();
            int nuevoY = y + direccionPendiente.getDeltaY();

            // Delegar validacion al Laberinto (COLABORACION CLIENTE-SERVIDOR)
            if (laberinto.esMovimientoValido(nuevoX, nuevoY)) {
                direccionActual    = direccionPendiente;
                direccionPendiente = Direccion.NINGUNA;
            }
        }

        // Continuar en la direccion actual si es posible
        if (direccionActual != Direccion.NINGUNA) {
            int nuevoX = x + direccionActual.getDeltaX();
            int nuevoY = y + direccionActual.getDeltaY();

            if (laberinto.esMovimientoValido(nuevoX, nuevoY)) {
                this.x = nuevoX;
                this.y = nuevoY;
                System.out.println("[Pacman] Movido a (" + x + "," + y + ")");
                verificarConsumo();
            } else {
                System.out.println("[Pacman] Movimiento bloqueado por pared en (" + nuevoX + "," + nuevoY + ")");
                direccionActual = Direccion.NINGUNA;
            }
        }
    }

    /**
     * Responsabilidad: Notificar cuando consume un Punto.
     * COLABORADOR: Laberinto (proporciona el Punto en la posicion actual)
     */
    private void verificarConsumo() {
        Punto puntoEnPosicion = laberinto.obtenerPuntoEn(x, y);

        if (puntoEnPosicion != null && !puntoEnPosicion.isConsumido()) {
            // Solicita al Punto que sea recolectado (DELEGACION)
            int valorGanado = puntoEnPosicion.serRecolectado();
            puntuacion += valorGanado;

            if (puntoEnPosicion.isEsPowerUp()) {
                activarModoPoder();
            }

            System.out.println("[Pacman] Puntuacion acumulada: " + puntuacion);
        }
    }

    /**
     * Responsabilidad: Reaccionar ante colision con un Fantasma.
     * COLABORADOR: Fantasma (quien invoca esta reaccion via MotorDeJuego)
     *
     * @param fantasma el fantasma con el que colisiona
     */
    public void reaccionarColision(Fantasma fantasma) {
        if (!vivo) return;

        if (enModoPoder && fantasma.getEstado() == EstadoFantasma.ASUSTADO) {
            // Pacman gana: el fantasma muere
            fantasma.serEliminado();
            puntuacion += 200;
            System.out.println("[Pacman] Fantasma eliminado! +200 puntos. Total: " + puntuacion);
        } else if (fantasma.getEstado() == EstadoFantasma.CAZADOR) {
            // Fantasma gana: Pacman pierde una vida
            perderVida();
        }
    }

    /**
     * Responsabilidad: Gestionar la perdida de una vida.
     */
    private void perderVida() {
        vidas--;
        enModoPoder = false;
        System.out.println("[Pacman] Vida perdida! Vidas restantes: " + vidas);

        if (vidas <= 0) {
            vivo = false;
            System.out.println("[Pacman] Game Over - Sin vidas restantes.");
        } else {
            // Regresar a posicion inicial (delegado al MotorDeJuego para reposicionar)
            System.out.println("[Pacman] Preparando respawn...");
        }
    }

    /**
     * Responsabilidad: Activar el modo poder temporalmente.
     */
    private void activarModoPoder() {
        enModoPoder = true;
        System.out.println("[Pacman] MODO PODER ACTIVADO!");
    }

    /**
     * Responsabilidad: Desactivar el modo poder.
     */
    public void desactivarModoPoder() {
        enModoPoder = false;
        System.out.println("[Pacman] Modo poder desactivado.");
    }

    /**
     * Responsabilidad: Reiniciarse para un nuevo nivel/respawn.
     * @param xInicial posicion X inicial
     * @param yInicial posicion Y inicial
     */
    public void reiniciar(int xInicial, int yInicial) {
        this.x               = xInicial;
        this.y               = yInicial;
        this.enModoPoder     = false;
        this.direccionActual = Direccion.NINGUNA;
        System.out.println("[Pacman] Reposicionado en (" + x + "," + y + ")");
    }

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------
    public int getX()                  { return x; }
    public int getY()                  { return y; }
    public int getPuntuacion()         { return puntuacion; }
    public int getVidas()              { return vidas; }
    public boolean isVivo()            { return vivo; }
    public boolean isEnModoPoder()     { return enModoPoder; }
    public Direccion getDireccion()    { return direccionActual; }
}

