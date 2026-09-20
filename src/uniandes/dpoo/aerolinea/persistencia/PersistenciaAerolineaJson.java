package uniandes.dpoo.aerolinea.persistencia;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;

import org.json.JSONArray;
import org.json.JSONObject;

import uniandes.dpoo.aerolinea.exceptions.AeropuertoDuplicadoException;
import uniandes.dpoo.aerolinea.exceptions.InformacionInconsistenteException;

import uniandes.dpoo.aerolinea.modelo.Aerolinea;
import uniandes.dpoo.aerolinea.modelo.Aeropuerto;
import uniandes.dpoo.aerolinea.modelo.Avion;
import uniandes.dpoo.aerolinea.modelo.Ruta;
import uniandes.dpoo.aerolinea.modelo.Vuelo;

public class PersistenciaAerolineaJson implements IPersistenciaAerolinea
{
    private static final String NOMBRE_AEROPUERTO = "nombre";
    private static final String CODIGO_AEROPUERTO = "codigo";
    private static final String CIUDAD_AEROPUERTO = "ciudad";
    private static final String LATITUD_AEROPUERTO = "latitud";
    private static final String LONGITUD_AEROPUERTO = "longitud";

    private static final String NOMBRE_AVION = "nombre";
    private static final String CAPACIDAD_AVION = "capacidad";

    private static final String CODIGO_RUTA = "codigoRuta";
    private static final String HORA_SALIDA_RUTA = "horaSalida";
    private static final String HORA_LLEGADA_RUTA = "horaLlegada";
    private static final String ORIGEN_RUTA = "origen";
    private static final String DESTINO_RUTA = "destino";

    private static final String FECHA_VUELO = "fecha";
    private static final String RUTA_VUELO = "codigoRuta";
    private static final String AVION_VUELO = "nombreAvion";

    @Override
    public void cargarAerolinea( String archivo, Aerolinea aerolinea ) throws IOException, InformacionInconsistenteException
    {
        String contenido = new String( Files.readAllBytes( new File( archivo ).toPath( ) ) );
        JSONObject jObject = new JSONObject( contenido );

        cargarAeropuertos( jObject.getJSONArray( "aeropuertos" ) );
        cargarAviones( aerolinea, jObject.getJSONArray( "aviones" ) );
        cargarRutas( aerolinea, jObject.getJSONArray( "rutas" ) );
        cargarVuelos( aerolinea, jObject.getJSONArray( "vuelos" ) );
    }

    @Override
    public void salvarAerolinea( String archivo, Aerolinea aerolinea ) throws IOException
    {
        JSONObject jObject = new JSONObject( );

        JSONArray jAeropuertos = salvarAeropuertos( aerolinea );
        jObject.put( "aeropuertos", jAeropuertos );

        JSONArray jAviones = salvarAviones( aerolinea );
        jObject.put( "aviones", jAviones );

        JSONArray jRutas = salvarRutas( aerolinea );
        jObject.put( "rutas", jRutas );

        JSONArray jVuelos = salvarVuelos( aerolinea );
        jObject.put( "vuelos", jVuelos );

        PrintWriter pw = new PrintWriter( archivo );
        jObject.write( pw, 2, 0 );
        pw.close( );
    }

    private void cargarAeropuertos( JSONArray jAeropuertos ) throws InformacionInconsistenteException
    {
        for ( int i = 0; i < jAeropuertos.length( ); i++ )
        {
            JSONObject jAeropuerto = jAeropuertos.getJSONObject( i );
            String nombre = jAeropuerto.getString( NOMBRE_AEROPUERTO );
            String codigo = jAeropuerto.getString( CODIGO_AEROPUERTO );
            String ciudad = jAeropuerto.getString( CIUDAD_AEROPUERTO );
            double latitud = jAeropuerto.getDouble( LATITUD_AEROPUERTO );
            double longitud = jAeropuerto.getDouble( LONGITUD_AEROPUERTO );

            try
            {
                new Aeropuerto( nombre, codigo, ciudad, latitud, longitud );
            }
            catch ( AeropuertoDuplicadoException e )
            {
                throw new InformacionInconsistenteException( "Aeropuerto duplicado: " + codigo );
            }
        }
    }

    private void cargarAviones( Aerolinea aerolinea, JSONArray jAviones )
    {
        for ( int i = 0; i < jAviones.length( ); i++ )
        {
            JSONObject jAvion = jAviones.getJSONObject( i );
            String nombre = jAvion.getString( NOMBRE_AVION );
            int capacidad = jAvion.getInt( CAPACIDAD_AVION );

            Avion avion = new Avion( nombre, capacidad );
            aerolinea.agregarAvion( avion );
        }
    }

    private void cargarRutas( Aerolinea aerolinea, JSONArray jRutas ) throws InformacionInconsistenteException
    {
        for ( int i = 0; i < jRutas.length( ); i++ )
        {
            JSONObject jRuta = jRutas.getJSONObject( i );
            String codigoRuta = jRuta.getString( CODIGO_RUTA );
            String horaSalida = jRuta.getString( HORA_SALIDA_RUTA );
            String horaLlegada = jRuta.getString( HORA_LLEGADA_RUTA );
            String codigoOrigen = jRuta.getString( ORIGEN_RUTA );
            String codigoDestino = jRuta.getString( DESTINO_RUTA );

            Aeropuerto origen = null;
            Aeropuerto destino = null;

            for ( Ruta r : aerolinea.getRutas( ) )
            {
                if ( r.getOrigen( ).getCodigo( ).equals( codigoOrigen ) ) origen = r.getOrigen( );
                if ( r.getDestino( ).getCodigo( ).equals( codigoDestino ) ) destino = r.getDestino( );
            }

            Ruta ruta = new Ruta( origen, destino, horaSalida, horaLlegada, codigoRuta );
            aerolinea.agregarRuta( ruta );
        }
    }

    private void cargarVuelos( Aerolinea aerolinea, JSONArray jVuelos ) throws InformacionInconsistenteException
    {
        for ( int i = 0; i < jVuelos.length( ); i++ )
        {
            JSONObject jVuelo = jVuelos.getJSONObject( i );
            String fecha = jVuelo.getString( FECHA_VUELO );
            String codigoRuta = jVuelo.getString( RUTA_VUELO );
            String nombreAvion = jVuelo.getString( AVION_VUELO );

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

    private JSONArray salvarAeropuertos( Aerolinea aerolinea )
    {
        JSONArray jAeropuertos = new JSONArray( );
        for ( Ruta ruta : aerolinea.getRutas( ) )
        {
            Aeropuerto origen = ruta.getOrigen( );
            JSONObject jOrigen = new JSONObject( );
            jOrigen.put( NOMBRE_AEROPUERTO, origen.getNombre( ) );
            jOrigen.put( CODIGO_AEROPUERTO, origen.getCodigo( ) );
            jOrigen.put( CIUDAD_AEROPUERTO, origen.getNombreCiudad( ) );
            jOrigen.put( LATITUD_AEROPUERTO, origen.getLatitud( ) );
            jOrigen.put( LONGITUD_AEROPUERTO, origen.getLongitud( ) );
            jAeropuertos.put( jOrigen );
        }
        return jAeropuertos;
    }

    private JSONArray salvarAviones( Aerolinea aerolinea )
    {
        JSONArray jAviones = new JSONArray( );
        for ( Avion avion : aerolinea.getAviones( ) )
        {
            JSONObject jAvion = new JSONObject( );
            jAvion.put( NOMBRE_AVION, avion.getNombre( ) );
            jAvion.put( CAPACIDAD_AVION, avion.getCapacidad( ) );
            jAviones.put( jAvion );
        }
        return jAviones;
    }

    private JSONArray salvarRutas( Aerolinea aerolinea )
    {
        JSONArray jRutas = new JSONArray( );
        for ( Ruta ruta : aerolinea.getRutas( ) )
        {
            JSONObject jRuta = new JSONObject( );
            jRuta.put( CODIGO_RUTA, ruta.getCodigoRuta( ) );
            jRuta.put( HORA_SALIDA_RUTA, ruta.getHoraSalida( ) );
            jRuta.put( HORA_LLEGADA_RUTA, ruta.getHoraLlegada( ) );
            jRuta.put( ORIGEN_RUTA, ruta.getOrigen( ).getCodigo( ) );
            jRuta.put( DESTINO_RUTA, ruta.getDestino( ).getCodigo( ) );
            jRutas.put( jRuta );
        }
        return jRutas;
    }

    private JSONArray salvarVuelos( Aerolinea aerolinea )
    {
        JSONArray jVuelos = new JSONArray( );
        for ( Vuelo vuelo : aerolinea.getVuelos( ) )
        {
            JSONObject jVuelo = new JSONObject( );
            jVuelo.put( FECHA_VUELO, vuelo.getFecha( ) );
            jVuelo.put( RUTA_VUELO, vuelo.getRuta( ).getCodigoRuta( ) );
            jVuelo.put( AVION_VUELO, vuelo.getAvion( ).getNombre( ) );
            jVuelos.put( jVuelo );
        }
        return jVuelos;
    }
}