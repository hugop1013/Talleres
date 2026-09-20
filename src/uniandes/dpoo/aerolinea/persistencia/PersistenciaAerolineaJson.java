package uniandes.dpoo.aerolinea.persistencia;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import org.json.JSONArray;
import org.json.JSONObject;

import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;
import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;

public class PersistenciaAerolineaJson implements IPersistenciaAerolinea
{
    @Override
    public void cargarAerolinea( String archivo, Aerolinea aerolinea ) throws IOException, InformacionInconsistenteException
    {
        File file = new File( archivo );
        if ( !file.exists( ) )
        {
            return;
        }

        String contenido = new String( Files.readAllBytes( file.toPath( ) ) );
        if ( contenido.trim( ).isEmpty( ) )
        {
            return;
        }

        JSONObject jObjetos = new JSONObject( contenido );

        // Cargar aviones si la clave existe
        if ( jObjetos.has( "aviones" ) )
        {
            JSONArray jAviones = jObjetos.getJSONArray( "aviones" );
            for ( int i = 0; i < jAviones.length( ); i++ )
            {
                JSONObject jAvion = jAviones.getJSONObject( i );
                String nombre = jAvion.getString( "nombre" );
                int capacidad = jAvion.getInt( "capacidad" );
                Avion avion = new Avion( nombre, capacidad );
                aerolinea.agregarAvion( avion );
            }
        }

        // Cargar aeropuertos si la clave existe
        if ( jObjetos.has( "aeropuertos" ) )
        {
            JSONArray jAeropuertos = jObjetos.getJSONArray( "aeropuertos" );
            for ( int i = 0; i < jAeropuertos.length( ); i++ )
            {
                JSONObject jAeropuerto = jAeropuertos.getJSONObject( i );
                try
                {
                    new Aeropuerto(
                        jAeropuerto.getString( "nombre" ),
                        jAeropuerto.getString( "codigo" ),
                        jAeropuerto.getString( "nombreCiudad" ),
                        jAeropuerto.getDouble( "latitud" ),
                        jAeropuerto.getDouble( "longitud" )
                    );
                }
                catch ( Exception e )
                {
                    // Si el aeropuerto ya estaba cargado o hay un duplicado, se ignora la excepción
                }
            }
        }

        // Cargar rutas si la clave existe
        if ( jObjetos.has( "rutas" ) )
        {
            JSONArray jRutas = jObjetos.getJSONArray( "rutas" );
            for ( int i = 0; i < jRutas.length( ); i++ )
            {
                JSONObject jRuta = jRutas.getJSONObject( i );
                String codigoRuta = jRuta.getString( "codigoRuta" );
                String horaSalida = jRuta.getString( "horaSalida" );
                String horaLlegada = jRuta.getString( "horaLlegada" );

                JSONObject jOrigen = jRuta.getJSONObject( "origen" );
                Aeropuerto origen = null;
                try
                {
                    origen = new Aeropuerto( 
                        jOrigen.getString( "nombre" ), 
                        jOrigen.getString( "codigo" ), 
                        jOrigen.getString( "nombreCiudad" ), 
                        jOrigen.getDouble( "latitud" ), 
                        jOrigen.getDouble( "longitud" ) 
                    );
                }
                catch ( Exception e )
                {
                    
                }

                JSONObject jDestino = jRuta.getJSONObject( "destino" );
                Aeropuerto destino = null;
                try
                {
                    destino = new Aeropuerto( 
                        jDestino.getString( "nombre" ), 
                        jDestino.getString( "codigo" ), 
                        jDestino.getString( "nombreCiudad" ), 
                        jDestino.getDouble( "latitud" ), 
                        jDestino.getDouble( "longitud" ) 
                    );
                }
                catch ( Exception e )
                {
                    
                }

                Ruta ruta = new Ruta( origen, destino, horaSalida, horaLlegada, codigoRuta );
                aerolinea.agregarRuta( ruta );
            }
        }

        // Cargar vuelos si la clave existe
        if ( jObjetos.has( "vuelos" ) )
        {
            JSONArray jVuelos = jObjetos.getJSONArray( "vuelos" );
            for ( int i = 0; i < jVuelos.length( ); i++ )
            {
                JSONObject jVuelo = jVuelos.getJSONObject( i );
                String fecha = jVuelo.getString( "fecha" );
                String codigoRuta = jVuelo.getString( "codigoRuta" );
                String nombreAvion = jVuelo.getString( "nombreAvion" );

                try
                {
                    aerolinea.programarVuelo( fecha, codigoRuta, nombreAvion );
                }
                catch ( Exception e )
                {
                    throw new InformacionInconsistenteException( e.getMessage( ) );
                }
            }
        }
    }

    @Override
    public void salvarAerolinea( String archivo, Aerolinea aerolinea ) throws IOException
    {
        JSONObject jObjetos = new JSONObject( );

        // Guardar Aviones
        JSONArray jAviones = new JSONArray( );
        for ( Avion avion : aerolinea.getAviones( ) )
        {
            JSONObject jAvion = new JSONObject( );
            jAvion.put( "nombre", avion.getNombre( ) );
            jAvion.put( "capacidad", avion.getCapacidad( ) );
            jAviones.put( jAvion );
        }
        jObjetos.put( "aviones", jAviones );

        // Guardar Rutas
        JSONArray jRutas = new JSONArray( );
        for ( Ruta ruta : aerolinea.getRutas( ) )
        {
            JSONObject jRuta = new JSONObject( );
            jRuta.put( "codigoRuta", ruta.getCodigoRuta( ) );
            jRuta.put( "horaSalida", ruta.getHoraSalida( ) );
            jRuta.put( "horaLlegada", ruta.getHoraLlegada( ) );

            JSONObject jOrigen = new JSONObject( );
            jOrigen.put( "nombre", ruta.getOrigen( ).getNombre( ) );
            jOrigen.put( "codigo", ruta.getOrigen( ).getCodigo( ) );
            jOrigen.put( "nombreCiudad", ruta.getOrigen( ).getNombreCiudad( ) );
            jOrigen.put( "latitud", ruta.getOrigen( ).getLatitud( ) );
            jOrigen.put( "longitud", ruta.getOrigen( ).getLongitud( ) );
            jRuta.put( "origen", jOrigen );

            JSONObject jDestino = new JSONObject( );
            jDestino.put( "nombre", ruta.getDestino( ).getNombre( ) );
            jDestino.put( "codigo", ruta.getDestino( ).getCodigo( ) );
            jDestino.put( "nombreCiudad", ruta.getDestino( ).getNombreCiudad( ) );
            jDestino.put( "latitud", ruta.getDestino( ).getLatitud( ) );
            jDestino.put( "longitud", ruta.getDestino( ).getLongitud( ) );
            jRuta.put( "destino", jDestino );

            jRutas.put( jRuta );
        }
        jObjetos.put( "rutas", jRutas );

        Files.write( new File( archivo ).toPath( ), jObjetos.toString( 2 ).getBytes( ) );
    }
}