package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.excepciones.IngredienteRepetidoException;
import uniandes.dpoo.hamburguesas.excepciones.NoHayPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoFaltanteException;
import uniandes.dpoo.hamburguesas.excepciones.ProductoRepetidoException;
import uniandes.dpoo.hamburguesas.excepciones.YaHayUnPedidoEnCursoException;
import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.Restaurante;

public class RestauranteTest
{
    private static final String DATA = "./data/";

    private static final String PRUEBAS = "./data/pruebas/";

    private Restaurante restaurante;

    private File facturaGenerada;

    @BeforeEach
    void setUp( ) throws Exception
    {
        restaurante = new Restaurante( );
        facturaGenerada = null;
        // El restaurante guarda las facturas en esta carpeta, que debe existir
        new File( "./facturas" ).mkdirs( );
    }

    @AfterEach
    void tearDown( ) throws Exception
    {
        if( facturaGenerada != null && facturaGenerada.exists( ) )
            facturaGenerada.delete( );
    }

    private File f( String ruta )
    {
        return new File( ruta );
    }

    // ---------------------------------------------------------
    // Restaurante vacío
    // ---------------------------------------------------------

    @Test
    void testRestauranteNuevoEstaVacio( )
    {
        assertTrue( restaurante.getPedidos( ).isEmpty( ), "No debe haber pedidos." );
        assertTrue( restaurante.getIngredientes( ).isEmpty( ), "No debe haber ingredientes." );
        assertTrue( restaurante.getMenuBase( ).isEmpty( ), "No debe haber productos en el menú." );
        assertTrue( restaurante.getMenuCombos( ).isEmpty( ), "No debe haber combos." );
        assertNull( restaurante.getPedidoEnCurso( ), "No debe haber pedido en curso." );
    }

    // ---------------------------------------------------------
    // Carga de información
    // ---------------------------------------------------------

    @Test
    void testCargarInformacionCompleta( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( f( DATA + "ingredientes.txt" ), f( DATA + "menu.txt" ), f( DATA + "combos.txt" ) );

        assertEquals( 15, restaurante.getIngredientes( ).size( ), "Cantidad de ingredientes cargados." );
        assertEquals( 22, restaurante.getMenuBase( ).size( ), "Cantidad de productos del menú cargados." );
        assertEquals( 4, restaurante.getMenuCombos( ).size( ), "Cantidad de combos cargados." );

        assertEquals( "lechuga", restaurante.getIngredientes( ).get( 0 ).getNombre( ) );
        assertEquals( 1000, restaurante.getIngredientes( ).get( 0 ).getCostoAdicional( ) );
        assertEquals( "corral", restaurante.getMenuBase( ).get( 0 ).getNombre( ) );
        assertEquals( 14000, restaurante.getMenuBase( ).get( 0 ).getPrecio( ) );

        Combo primero = restaurante.getMenuCombos( ).get( 0 );
        assertEquals( "combo corral", primero.getNombre( ) );
        // corral 14000 + papas medianas 5500 + gaseosa 5000 = 24500, con 10% de descuento
        assertEquals( 22050, primero.getPrecio( ), "El precio del primer combo no es el esperado." );

        Combo especial = restaurante.getMenuCombos( ).get( 3 );
        assertEquals( "combo especial", especial.getNombre( ) );
        // especial 24000 + papas medianas 5500 + gaseosa 5000 = 34500, con 9.5% de descuento = 31222.5
        assertEquals( 31222, especial.getPrecio( ), "El descuento decimal del combo especial no es el esperado." );
    }

    @Test
    void testCargarIgnoraLineasVacias( ) throws Exception
    {
        restaurante.cargarInformacionRestaurante( f( PRUEBAS + "ingredientes_con_lineas_vacias.txt" ), f( PRUEBAS + "menu_con_lineas_vacias.txt" ), f( PRUEBAS + "combos_validos.txt" ) );

        assertEquals( 3, restaurante.getIngredientes( ).size( ) );
        assertEquals( 2, restaurante.getMenuBase( ).size( ) );
        assertEquals( 2, restaurante.getMenuCombos( ).size( ) );
        // combo uno: 14000 + 5000 = 19000 con 10% = 17100
        assertEquals( 17100, restaurante.getMenuCombos( ).get( 0 ).getPrecio( ) );
        // combo dos: 14000 con 9.5% = 12670
        assertEquals( 12670, restaurante.getMenuCombos( ).get( 1 ).getPrecio( ) );
    }

    @Test
    void testCargarIngredientesRepetidos( )
    {
        assertThrows( IngredienteRepetidoException.class,
                ( ) -> restaurante.cargarInformacionRestaurante( f( PRUEBAS + "ingredientes_repetidos.txt" ), f( PRUEBAS + "menu_con_lineas_vacias.txt" ), f( PRUEBAS + "combos_validos.txt" ) ) );
    }

    @Test
    void testCargarMenuRepetido( )
    {
        assertThrows( ProductoRepetidoException.class,
                ( ) -> restaurante.cargarInformacionRestaurante( f( PRUEBAS + "ingredientes_con_lineas_vacias.txt" ), f( PRUEBAS + "menu_repetido.txt" ), f( PRUEBAS + "combos_validos.txt" ) ) );
    }

    @Test
    void testCargarComboRepetido( )
    {
        assertThrows( ProductoRepetidoException.class,
                ( ) -> restaurante.cargarInformacionRestaurante( f( PRUEBAS + "ingredientes_con_lineas_vacias.txt" ), f( PRUEBAS + "menu_con_lineas_vacias.txt" ), f( PRUEBAS + "combos_repetido.txt" ) ) );
    }

    @Test
    void testCargarComboConProductoFaltante( )
    {
        assertThrows( ProductoFaltanteException.class,
                ( ) -> restaurante.cargarInformacionRestaurante( f( PRUEBAS + "ingredientes_con_lineas_vacias.txt" ), f( PRUEBAS + "menu_con_lineas_vacias.txt" ), f( PRUEBAS + "combos_faltante.txt" ) ) );
    }

    // ---------------------------------------------------------
    // Pedidos
    // ---------------------------------------------------------

    @Test
    void testIniciarPedido( ) throws Exception
    {
        restaurante.iniciarPedido( "Ana", "Calle 1" );

        Pedido enCurso = restaurante.getPedidoEnCurso( );
        assertNotNull( enCurso, "Debe haber un pedido en curso." );
        assertEquals( "Ana", enCurso.getNombreCliente( ) );
        assertTrue( restaurante.getPedidos( ).isEmpty( ), "Un pedido en curso aún no está en el histórico." );
    }

    @Test
    void testIniciarPedidoConOtroEnCurso( ) throws Exception
    {
        restaurante.iniciarPedido( "Ana", "Calle 1" );
        Pedido original = restaurante.getPedidoEnCurso( );

        assertThrows( YaHayUnPedidoEnCursoException.class, ( ) -> restaurante.iniciarPedido( "Luis", "Calle 2" ) );
        assertSame( original, restaurante.getPedidoEnCurso( ), "El pedido en curso no debe cambiar." );
    }

    @Test
    void testCerrarSinPedidoEnCurso( )
    {
        assertThrows( NoHayPedidoEnCursoException.class, ( ) -> restaurante.cerrarYGuardarPedido( ) );
    }

    @Test
    void testCerrarYGuardarPedido( ) throws Exception
    {
        restaurante.iniciarPedido( "Ana", "Calle 1" );
        Pedido pedido = restaurante.getPedidoEnCurso( );
        int id = pedido.getIdPedido( );
        String factura = pedido.generarTextoFactura( );
        facturaGenerada = new File( "./facturas/factura_" + id + ".txt" );
        facturaGenerada.delete( );

        restaurante.cerrarYGuardarPedido( );

        assertNull( restaurante.getPedidoEnCurso( ), "Al cerrar, no debe quedar pedido en curso." );
        assertTrue( facturaGenerada.exists( ), "Debe existir el archivo factura_<id>.txt en la carpeta de facturas." );
        String contenido = new String( Files.readAllBytes( facturaGenerada.toPath( ) ), StandardCharsets.UTF_8 );
        assertEquals( factura, contenido, "El archivo debe contener la factura del pedido." );
    }

    @Test
    void testCerrarPedidoLoGuardaEnElHistorico( ) throws Exception
    {
        restaurante.iniciarPedido( "Ana", "Calle 1" );
        Pedido pedido = restaurante.getPedidoEnCurso( );
        facturaGenerada = new File( "./facturas/factura_" + pedido.getIdPedido( ) + ".txt" );

        restaurante.cerrarYGuardarPedido( );

        assertEquals( 1, restaurante.getPedidos( ).size( ), "El pedido cerrado debe quedar en el histórico." );
        assertSame( pedido, restaurante.getPedidos( ).get( 0 ), "El pedido del histórico debe ser el que se cerró." );
    }
}