package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.FileNotFoundException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.Pedido;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class PedidoTest
{
    private Pedido pedido;

    private ProductoMenu hamburguesa;

    private ProductoMenu gaseosa;

    private File archivoTemporal;

    @BeforeEach
    void setUp( ) throws Exception
    {
        pedido = new Pedido( "Ana Pérez", "Calle 1 # 2-3" );
        hamburguesa = new ProductoMenu( "corral", 14000 );
        gaseosa = new ProductoMenu( "gaseosa", 5000 );
        archivoTemporal = null;
    }

    @AfterEach
    void tearDown( ) throws Exception
    {
        if( archivoTemporal != null && archivoTemporal.exists( ) )
            archivoTemporal.delete( );
    }

    private String cabecera( )
    {
        return "Cliente: Ana Pérez\n" + "Dirección: Calle 1 # 2-3\n" + "----------------\n";
    }

    @Test
    void testGetNombreCliente( )
    {
        assertEquals( "Ana Pérez", pedido.getNombreCliente( ), "El nombre del cliente no es el esperado." );
    }

    @Test
    void testIdsConsecutivos( )
    {
        Pedido siguiente = new Pedido( "Luis", "Carrera 4" );
        Pedido otro = new Pedido( "Marta", "Avenida 5" );
        assertEquals( pedido.getIdPedido( ) + 1, siguiente.getIdPedido( ), "El id del siguiente pedido debe ser el anterior más uno." );
        assertEquals( siguiente.getIdPedido( ) + 1, otro.getIdPedido( ), "El id del siguiente pedido debe ser el anterior más uno." );
    }

    @Test
    void testPedidoVacio( )
    {
        assertEquals( 0, pedido.getPrecioTotalPedido( ), "Un pedido vacío debe costar 0." );
        String esperado = cabecera( ) + "----------------\n" + "Precio Neto:  0\n" + "IVA:          0\n" + "Precio Total: 0\n";
        assertEquals( esperado, pedido.generarTextoFactura( ), "La factura de un pedido vacío no es la esperada." );
    }

    @Test
    void testAgregarProductoBasico( )
    {
        pedido.agregarProducto( hamburguesa );
        // neto 14000, IVA 2660, total 16660
        assertEquals( 16660, pedido.getPrecioTotalPedido( ), "El total con un producto básico no es el esperado." );
    }

    @Test
    void testAgregarVariosProductos( )
    {
        pedido.agregarProducto( hamburguesa );
        pedido.agregarProducto( gaseosa );
        // neto 19000, IVA 3610, total 22610
        assertEquals( 22610, pedido.getPrecioTotalPedido( ), "El total con dos productos no es el esperado." );
    }

    @Test
    void testAgregarCombo( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<ProductoMenu>( );
        items.add( hamburguesa );
        items.add( gaseosa );
        // 19000 con 10% de descuento = 17100; IVA 3249; total 20349
        pedido.agregarProducto( new Combo( "combo", 0.1, items ) );
        assertEquals( 20349, pedido.getPrecioTotalPedido( ), "El total con un combo no es el esperado." );
    }

    @Test
    void testAgregarProductoAjustado( )
    {
        pedido.agregarProducto( new ProductoAjustado( hamburguesa ) );
        assertEquals( 16660, pedido.getPrecioTotalPedido( ), "El total con un producto ajustado no es el esperado." );
    }

    @Test
    void testGenerarTextoFactura( )
    {
        pedido.agregarProducto( hamburguesa );
        pedido.agregarProducto( gaseosa );

        String esperado = cabecera( ) + "corral\n" + "            14000\n" + "gaseosa\n" + "            5000\n" + "----------------\n" + "Precio Neto:  19000\n" + "IVA:          3610\n"
                + "Precio Total: 22610\n";
        assertEquals( esperado, pedido.generarTextoFactura( ), "El texto de la factura no es el esperado." );
    }

    @Test
    void testGenerarTextoFacturaConComboYAjustado( )
    {
        ArrayList<ProductoMenu> items = new ArrayList<ProductoMenu>( );
        items.add( hamburguesa );
        items.add( gaseosa );
        Combo combo = new Combo( "combo", 0.1, items );
        pedido.agregarProducto( combo );
        pedido.agregarProducto( new ProductoAjustado( gaseosa ) );

        // neto 17100 + 5000 = 22100; IVA 4199; total 26299
        String esperado = cabecera( ) + combo.generarTextoFactura( ) + "gaseosa\n" + "            5000\n" + "----------------\n" + "Precio Neto:  22100\n" + "IVA:          4199\n"
                + "Precio Total: 26299\n";
        assertEquals( esperado, pedido.generarTextoFactura( ), "La factura con combo y producto ajustado no es la esperada." );
    }

    @Test
    void testGuardarFactura( ) throws Exception
    {
        pedido.agregarProducto( hamburguesa );
        pedido.agregarProducto( gaseosa );

        archivoTemporal = File.createTempFile( "factura_prueba", ".txt" );
        pedido.guardarFactura( archivoTemporal );

        String contenido = new String( Files.readAllBytes( archivoTemporal.toPath( ) ), StandardCharsets.UTF_8 );
        assertEquals( pedido.generarTextoFactura( ), contenido, "El archivo debe contener exactamente el texto de la factura." );
    }

    @Test
    void testGuardarFacturaEnRutaInvalida( )
    {
        File invalido = new File( "./carpeta_que_no_existe_xyz/factura.txt" );
        assertThrows( FileNotFoundException.class, ( ) -> pedido.guardarFactura( invalido ), "Debe fallar si no se puede crear el archivo." );
    }
}
