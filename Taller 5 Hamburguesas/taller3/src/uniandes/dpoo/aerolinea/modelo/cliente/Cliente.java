package uniandes.dpoo.aerolinea.modelo.cliente;

import java.util.ArrayList;
import java.util.List;

import uniandes.dpoo.aerolinea.modelo.Vuelo;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

/**
 * Esta clase abstracta representa a un cliente de la aerolínea.
 */
public abstract class Cliente
{
    // Atributo para guardar los tiquetes que compra el cliente
    protected List<Tiquete> tiquetes;

    /**
     * Constructor por defecto
     */
    public Cliente( )
    {
        // Se inicializa la lista vacía
        this.tiquetes = new ArrayList<>();
    }

    /**
     * Retorna el tipo del cliente
     * @return El string que identifica el tipo de cliente (debe coincidir con alguna de las constantes de las subclases)
     */
    public abstract String getTipoCliente( );

    /**
     * Retorna el identificador del cliente
     * @return El string que identifica al cliente (depende del tipo de cliente)
     */
    public abstract String getIdentificador( );

    /**
     * Agrega un nuevo tiquete a los tiquetes que ya ha comprado el cliente
     * @param tiquete El nuevo tiquete que se va a agregar
     */
    public void agregarTiquete( Tiquete tiquete )
    {
        this.tiquetes.add(tiquete);
    }

    /**
     * Calcula el valor total de los tiquetes que ha comprado el cliente
     * @return El valor total de los tiquetes
     */
    public int calcularValorTotalTiquetes( )
    {
        int total = 0;
        for (Tiquete tiquete : tiquetes) 
        {
            total += tiquete.getTarifa();
        }
        return total;
    }

    /**
     * Marca como usados todos los tiquetes del cliente que se hayan comprado para el vuelo dado
     * @param vuelo El vuelo para el cual se van a usar los tiquetes
     */
    public void usarTiquetes( Vuelo vuelo )
    {
        for (Tiquete tiquete : tiquetes) 
        {
            if (tiquete.getVuelo().equals(vuelo)) 
            {
                tiquete.marcarComoUsado();
            }
        }
    }
}