package uniandes.dpoo.aerolinea.modelo;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.exceptions.VueloSobrevendidoException;
import uniandes.dpoo.aerolinea.modelo.cliente.Cliente;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifas;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifasTemporadaAlta;
import uniandes.dpoo.aerolinea.modelo.tarifas.CalculadoraTarifasTemporadaBaja;
import uniandes.dpoo.aerolinea.persistencia.CentralPersistencia;
import uniandes.dpoo.aerolinea.persistencia.IPersistenciaAerolinea;
import uniandes.dpoo.aerolinea.persistencia.IPersistenciaTiquetes;
import uniandes.dpoo.aerolinea.persistencia.TipoInvalidoException;
import uniandes.dpoo.aerolinea.tiquetes.Tiquete;

public class Aerolinea
{
    private List<Avion> aviones;
    private Map<String, Ruta> rutas;
    private List<Vuelo> vuelos;
    private Map<String, Cliente> clientes;

    public Aerolinea( )
    {
        this.aviones = new ArrayList<>( );
        this.rutas = new HashMap<>( );
        this.vuelos = new ArrayList<>( );
        this.clientes = new HashMap<>( );
    }

    public void agregarRuta( Ruta ruta )
    {
        this.rutas.put( ruta.getCodigoRuta( ), ruta );
    }

    public void agregarAvion( Avion avion )
    {
        this.aviones.add( avion );
    }

    public void agregarCliente( Cliente cliente )
    {
        this.clientes.put( cliente.getIdentificador( ), cliente );
    }

    public boolean existeCliente( String identificador )
    {
        return this.clientes.containsKey( identificador );
    }

    public Cliente getCliente( String identificador )
    {
        return this.clientes.get( identificador );
    }

    public Collection<Cliente> getClientes( )
    {
        return this.clientes.values( );
    }

    public Collection<Avion> getAviones( )
    {
        return this.aviones;
    }

    public Avion getAvion( String nombre )
    {
        for ( Avion a : aviones )
        {
            if ( a.getNombre( ).equals( nombre ) )
            {
                return a;
            }
        }
        return null;
    }

    public Ruta getRuta( String codigoRuta )
    {
        return this.rutas.get( codigoRuta );
    }

    public Collection<Ruta> getRutas( )
    {
        return this.rutas.values( );
    }

    public Vuelo getVuelo( String codigoRuta, String fecha )
    {
        for ( Vuelo vuelo : vuelos )
        {
            if ( vuelo.getRuta( ).getCodigoRuta( ).equals( codigoRuta ) && vuelo.getFecha( ).trim( ).equals( fecha.trim( ) ) )
            {
                return vuelo;
            }
        }
        return null;
    }

    public Collection<Vuelo> getVuelos( )
    {
        return this.vuelos;
    }

    /**
     * Recolecta y retorna todos los tiquetes vendidos de todos los vuelos de la aerolínea.
     */
    public Collection<Tiquete> getTiquetes( )
    {
        List<Tiquete> tiquetesTotales = new ArrayList<>( );
        for ( Vuelo vuelo : vuelos )
        {
            tiquetesTotales.addAll( vuelo.getTiquetes( ) );
        }
        return tiquetesTotales;
    }

    public void programarVuelo( String fecha, String codigoRuta, String nombreAvion ) throws Exception
    {
        Ruta ruta = getRuta( codigoRuta );
        Avion avion = getAvion( nombreAvion );

        if ( ruta == null || avion == null )
        {
            throw new Exception( "La ruta o el avión especificado no existen." );
        }

        Vuelo vuelo = new Vuelo( ruta, fecha, avion );
        this.vuelos.add( vuelo );
    }

    public int venderTiquetes( String identificadorCliente, String fecha, String codigoRuta, int cantidad ) throws VueloSobrevendidoException, Exception
    {
        Cliente cliente = getCliente( identificadorCliente );
        if ( cliente == null )
        {
            throw new Exception( "El cliente especificado no existe." );
        }

        Vuelo vuelo = getVuelo( codigoRuta, fecha );
        if ( vuelo == null )
        {
            throw new Exception( "El vuelo especificado no existe." );
        }

        CalculadoraTarifas calculadora;
        String[] partesFecha = fecha.split( "-" );
        int mes = Integer.parseInt( partesFecha[ 1 ] );

        if ( ( mes >= 1 && mes <= 5 ) || ( mes >= 9 && mes <= 11 ) )
        {
            calculadora = new CalculadoraTarifasTemporadaBaja( );
        }
        else
        {
            calculadora = new CalculadoraTarifasTemporadaAlta( );
        }

        return vuelo.venderTiquetes( cliente, calculadora, cantidad );
    }

    public void registrarVueloRealizado( String fecha, String codigoRuta )
    {
        Vuelo vuelo = getVuelo( codigoRuta, fecha );
        if ( vuelo != null )
        {
            for ( Tiquete tiquete : vuelo.getTiquetes( ) )
            {
                tiquete.marcarComoUsado( );
            }
        }
    }

    public String consultarSaldoPendienteCliente( String identificadorCliente )
    {
        Cliente cliente = getCliente( identificadorCliente );
        if ( cliente == null )
        {
            return "0";
        }

        int saldoPendiente = 0;
        for ( Vuelo vuelo : vuelos )
        {
            for ( Tiquete tiquete : vuelo.getTiquetes( ) )
            {
                if ( tiquete.getCliente( ).getIdentificador( ).equals( identificadorCliente ) && !tiquete.esUsado( ) )
                {
                    saldoPendiente += tiquete.getTarifa( );
                }
            }
        }

        return String.valueOf( saldoPendiente );
    }

    public void cargarAerolinea( String archivo, String tipoArchivo ) throws IOException, InformacionInconsistenteException, TipoInvalidoException
    {
        IPersistenciaAerolinea cargador = CentralPersistencia.getPersistenciaAerolinea( tipoArchivo );
        cargador.cargarAerolinea( archivo, this );
    }

    public void salvarAerolinea( String archivo, String tipoArchivo ) throws IOException, TipoInvalidoException
    {
        IPersistenciaAerolinea cargador = CentralPersistencia.getPersistenciaAerolinea( tipoArchivo );
        cargador.salvarAerolinea( archivo, this );
    }

    public void cargarTiquetes( String archivo, String tipoArchivo ) throws IOException, InformacionInconsistenteException, TipoInvalidoException
    {
        IPersistenciaTiquetes cargador = CentralPersistencia.getPersistenciaTiquetes( tipoArchivo );
        cargador.cargarTiquetes( archivo, this );
    }

    public void salvarTiquetes( String archivo, String tipoArchivo ) throws IOException, TipoInvalidoException
    {
        IPersistenciaTiquetes cargador = CentralPersistencia.getPersistenciaTiquetes( tipoArchivo );
        cargador.salvarTiquetes( archivo, this );
    }
}