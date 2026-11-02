package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Combo;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ComboTest
{
    private ProductoMenu hamburguesa;

    private ProductoMenu papas;

    private ProductoMenu gaseosa;

    private ArrayList<ProductoMenu> items;

    private Combo combo;

    @BeforeEach
    void setUp( ) throws Exception
    {
        hamburguesa = new ProductoMenu( "corral", 14000 );
        papas = new ProductoMenu( "papas medianas", 5500 );
        gaseosa = new ProductoMenu( "gaseosa", 5000 );

        items = new ArrayList<ProductoMenu>( );
        items.add( hamburguesa );
        items.add( papas );
        items.add( gaseosa );

        // Suma de los productos: 24500. Con 10% de descuento: 22050
        combo = new Combo( "combo corral", 0.1, items );
    }

    @Test
    void testGetNombre( )
    {
        assertEquals( "combo corral", combo.getNombre( ), "El nombre del combo no es el esperado." );
    }

    @Test
    void testGetPrecioConDescuento( )
    {
        assertEquals( 22050, combo.getPrecio( ), "El precio debe ser la suma de los productos menos el descuento (10%)." );
    }

    @Test
    void testGetPrecioSinDescuento( )
    {
        Combo sinDescuento = new Combo( "sin descuento", 0.0, items );
        assertEquals( 24500, sinDescuento.getPrecio( ), "Con descuento 0 el precio es la suma de los productos." );
    }

    @Test
    void testGetPrecioDescuentoTotal( )
    {
        Combo gratis = new Combo( "gratis", 1.0, items );
        assertEquals( 0, gratis.getPrecio( ), "Con descuento 1 el combo es gratis." );
    }

    @Test
    void testGetPrecioConDescuentoDecimal( )
    {
        // 24500 con 9.5% de descuento: 24500 * 0.905 = 22172.5, que se trunca a 22172
        Combo especial = new Combo( "especial", 0.095, items );
        assertEquals( 22172, especial.getPrecio( ), "El precio con descuento decimal no es el esperado." );
    }

    @Test
    void testGetPrecioUnSoloItem( )
    {
        ArrayList<ProductoMenu> uno = new ArrayList<ProductoMenu>( );
        uno.add( hamburguesa );
        Combo combo1 = new Combo( "uno", 0.5, uno );
        assertEquals( 7000, combo1.getPrecio( ), "El precio de un combo de un solo ítem no es el esperado." );
    }

    @Test
    void testGetPrecioSinItems( )
    {
        Combo vacio = new Combo( "vacio", 0.1, new ArrayList<ProductoMenu>( ) );
        assertEquals( 0, vacio.getPrecio( ), "Un combo sin ítems debe costar 0." );
    }

    @Test
    void testGenerarTextoFactura( )
    {
        String esperado = "Combo combo corral\n" + " Descuento: 0.1\n" + "            22050\n";
        assertEquals( esperado, combo.generarTextoFactura( ), "El texto de la factura del combo no es el esperado." );
    }
}
