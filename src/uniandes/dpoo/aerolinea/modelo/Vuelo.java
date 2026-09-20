package uniandes.dpoo.aerolinea.modelo;

import java.util.ArrayList;
import java.util.Collection;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;
import uniandes.dpoo.aerolinea.tiquetes.GeneradorTiquetes;
import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;

public class Vuelo
{
    private String fecha;
    private Ruta ruta;
    private Avion avion;
    private Collection<Tiquete> tiquetes;

    public Vuelo( Ruta ruta, String fecha, Avion avion )
    {
        this.ruta = ruta;
        this.fecha = fecha;
        this.avion = avion;
        this.tiquetes = new ArrayList<>( );
    }

    public String getFecha( )
    {
        return fecha;
    }

    public Ruta getRuta( )
    {
        return ruta;
    }

    public Avion getAvion( )
    {
        return avion;
    }

    public Collection<Tiquete> getTiquetes( )
    {
        return tiquetes;
    }

    public int venderTiquetes( Cliente cliente, CalculadoraTarifas calculadora, int cantidad ) throws VueloSobrevendidoException
    {
        if ( tiquetes.size( ) + cantidad > avion.getCapacidad( ) )
        {
            throw new VueloSobrevendidoException( this );
        }

        int tarifa = calculadora.calcularTarifa( this, cliente );
        int valorTotal = 0;

        for ( int i = 0; i < cantidad; i++ )
        {
            Tiquete tiquete = GeneradorTiquetes.generarTiquete( this, cliente, tarifa );
            tiquetes.add( tiquete );
            cliente.agregarTiquete( tiquete );
            valorTotal += tarifa;
        }

        return valorTotal;
    }
}