package uniandes.dpoo.aerolinea.consola;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.persistencia.CentralPersistencia;

public class ConsolaArerolinea extends ConsolaBasica
{
    private Aerolinea unaAerolinea;

    public void inicializarAplicacion( )
    {
        unaAerolinea = new Aerolinea( );
    }

    public void correrAplicacion( )
    {
        try
        {
            // 1. Cargar la estructura base de datos de prueba en memoria directamente
            prepararDatosBase( );

            // 2. Cargar tiquetes
            unaAerolinea.cargarTiquetes( "./datos/tiquetes.json", CentralPersistencia.JSON );
            System.out.println( "Tiquetes cargados correctamente." );
        }
        catch ( InformacionInconsistenteException e )
        {
            System.out.println( "Error de inconsistencia en los datos: " + e.getMessage( ) );
        }
        catch ( Exception e )
        {
            System.out.println( "Error al ejecutar la aplicación: " + e.getMessage( ) );
        }
    }

    private void prepararDatosBase( ) throws Exception
    {
        Aeropuerto bog = new Aeropuerto( "El Dorado", "BOG", "Bogotá", 4.7016, -74.1469 );
        Aeropuerto mde = new Aeropuerto( "José María Córdova", "MDE", "Medellín", 6.1645, -75.4231 );

        Ruta ruta = new Ruta( bog, mde, "0800", "0900", "4558" );
        unaAerolinea.agregarRuta( ruta );

        Avion avion = new Avion( "Airbus A320", 150 );
        unaAerolinea.agregarAvion( avion );

        unaAerolinea.programarVuelo( "2024-11-05", "4558", "Airbus A320" );
    }

    public static void main( String[] args )
    {
        ConsolaArerolinea consola = new ConsolaArerolinea( );
        consola.inicializarAplicacion( );
        consola.correrAplicacion( );
    }
}