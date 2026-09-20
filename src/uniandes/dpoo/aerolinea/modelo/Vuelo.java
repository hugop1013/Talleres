package uniandes.dpoo.aerolinea.modelo;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.tiquetes.GeneradorTiquetes;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

public class Vuelo
{
    private String fecha;
    private Ruta ruta;
    private Avion avion;
    private Map<String, Tiquete> tiquetes;

    public Vuelo( Ruta ruta, String fecha, Avion avion )
    {
        this.ruta = ruta;
        this.fecha = fecha;
        this.avion = avion;
        this.tiquetes = new HashMap<>( );
    }

    public Ruta getRuta( )
    {
        return ruta;
    }

    public String getFecha( )
    {
        return fecha;
    }

    public Avion getAvion( )
    {
        return avion;
    }

    public Collection<Tiquete> getTiquetes( )
    {
        return tiquetes.values( );
    }

    public int venderTiquetes( Cliente cliente, CalculadoraTarifas calculadora, int cantidad ) throws VueloSobrevendidoException
    {
        if ( tiquetes.size( ) + cantidad > avion.getCapacidad( ) )
        {
            throw new VueloSobrevendidoException( this );
        }

        int tarifaIndividual = calculadora.calcularTarifa( this, cliente );
        int costoTotal = 0;

        for ( int i = 0; i < cantidad; i++ )
        {
            Tiquete nuevoTiquete = GeneradorTiquetes.generarTiquete( this, cliente, tarifaIndividual );
            GeneradorTiquetes.registrarTiquete( nuevoTiquete );
            tiquetes.put( nuevoTiquete.getCodigo( ), nuevoTiquete );
            cliente.agregarTiquete( nuevoTiquete );
            costoTotal += tarifaIndividual;
        }

        return costoTotal;
    }

    public boolean equals( Object obj )
    {
        if ( this == obj )
            return true;
        if ( obj == null || getClass( ) != obj.getClass( ) )
            return false;
        Vuelo other = ( Vuelo ) obj;
        return fecha.equals( other.fecha ) && ruta.getCodigoRuta( ).equals( other.ruta.getCodigoRuta( ) );
    }
}