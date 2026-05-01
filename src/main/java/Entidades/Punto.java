/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package entidades;

/**
 * TARJETA CRC: Punto (Pellet)
 * Tipo: Entidad
 *
 * RESPONSABILIDADES:
 *   - Mantener su posicion en el laberinto
 *   - Conocer su valor en puntos
 *   - Saber si ha sido consumido
 *   - Poder ser recolectado
 *
 * COLABORADORES: Ninguno (entidad autonoma)
 */
public class Punto {

    // -------------------------------------------------------------------------
    // ATRIBUTOS (lo que la clase SABE)
    // -------------------------------------------------------------------------
    private final int x;
    private final int y;
    private final int valor;
    private final boolean esPowerUp;
    private boolean consumido;

    // -------------------------------------------------------------------------
    // CONSTRUCTOR
    // -------------------------------------------------------------------------
    public Punto(int x, int y, boolean esPowerUp) {
        this.x         = x;
        this.y         = y;
        this.esPowerUp = esPowerUp;
        this.valor     = esPowerUp ? 50 : 10;
        this.consumido = false;
    }

    // -------------------------------------------------------------------------
    // RESPONSABILIDADES (lo que la clase HACE)
    // -------------------------------------------------------------------------

    /**
     * Responsabilidad: Ser recolectado por Pacman.
     * @return valor en puntos del item recolectado
     */
    public int serRecolectado() {
        if (!consumido) {
            consumido = true;
            System.out.println("[Punto] Punto en (" + x + "," + y + ") consumido. Valor: " + valor);
            return valor;
        }
        return 0;
    }

    /**
     * Responsabilidad: Reiniciarse al comenzar un nuevo nivel.
     */
    public void reiniciar() {
        this.consumido = false;
        System.out.println("[Punto] Punto en (" + x + "," + y + ") repuesto.");
    }

    // -------------------------------------------------------------------------
    // GETTERS
    // -------------------------------------------------------------------------
    public int getX()             { return x; }
    public int getY()             { return y; }
    public int getValor()         { return valor; }
    public boolean isEsPowerUp()  { return esPowerUp; }
    public boolean isConsumido()  { return consumido; }
}
