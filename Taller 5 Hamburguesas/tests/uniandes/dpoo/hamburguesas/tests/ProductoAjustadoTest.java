package uniandes.dpoo.hamburguesas.tests;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import uniandes.dpoo.hamburguesas.mundo.Ingrediente;
import uniandes.dpoo.hamburguesas.mundo.ProductoAjustado;
import uniandes.dpoo.hamburguesas.mundo.ProductoMenu;

public class ProductoAjustadoTest
{
    private ProductoMenu base;

    private ProductoAjustado ajustado;

    private Ingrediente lechuga;

    private Ingrediente tocineta;

    private Ingrediente tomate;

    @BeforeEach
    void setUp( ) throws Exception
    {
        base = new ProductoMenu( "corral", 14000 );
        ajustado = new ProductoAjustado( base );
        lechuga = new Ingrediente( "lechuga", 1000 );
        tocineta = new Ingrediente( "tocineta express", 2500 );
        tomate = new Ingrediente( "tomate", 1000 );
    }

    /**
     * La clase no ofrece métodos para agregar o eliminar ingredientes, así que los listas privadas se llenan por reflexión para poder probar los escenarios con ajustes.
     */
    @SuppressWarnings( "unchecked" )
    private void llenarLista( String campo, Ingrediente... ingredientes ) throws Exception
    {
        Field f = ProductoAjustado.class.getDeclaredField( campo );
        f.setAccessible( true );
        ArrayList<Ingrediente> lista = ( ArrayList<Ingrediente> ) f.get( ajustado );
        lista.addAll( Arrays.asList( ingredientes ) );
    }

    @Test
    void testGetNombre( )
    {
        assertEquals( "corral", ajustado.getNombre( ), "El nombre debe ser el del producto base." );
    }

    @Test
    void testGetPrecioSinAjustes( )
    {
        assertEquals( 14000, ajustado.getPrecio( ), "Sin ajustes el precio debe ser el del producto base." );
    }

    @Test
    void testGetPrecioConAgregados( ) throws Exception
    {
        llenarLista( "agregados", lechuga, tocineta );
        assertEquals( 14000 + 1000 + 2500, ajustado.getPrecio( ), "El precio debe sumar el costo de los ingredientes agregados." );
    }

    @Test
    void testGetPrecioConAgregadoRepetido( ) throws Exception
    {
        llenarLista( "agregados", tocineta, tocineta );
        assertEquals( 14000 + 2500 + 2500, ajustado.getPrecio( ), "Un mismo ingrediente agregado dos veces debe cobrarse dos veces." );
    }

    @Test
    void testGetPrecioConEliminados( ) throws Exception
    {
        llenarLista( "eliminados", tomate );
        assertEquals( 14000, ajustado.getPrecio( ), "Eliminar ingredientes no debe cambiar el precio." );
    }

    @Test
    void testGetPrecioConAgregadosYEliminados( ) throws Exception
    {
        llenarLista( "agregados", tocineta );
        llenarLista( "eliminados", tomate, lechuga );
        assertEquals( 14000 + 2500, ajustado.getPrecio( ), "Solo los agregados deben afectar el precio." );
    }

    @Test
    void testGenerarTextoFacturaSinAjustes( )
    {
        String esperado = "corral\n" + "            14000\n";
        assertEquals( esperado, ajustado.generarTextoFactura( ), "El texto sin ajustes no es el esperado." );
    }

    @Test
    void testGenerarTextoFacturaConAjustes( ) throws Exception
    {
        llenarLista( "agregados", lechuga, tocineta );
        llenarLista( "eliminados", tomate );

        String esperado = "corral\n" + "    +lechuga                1000\n" + "    +tocineta express                2500\n" + "    -tomate\n" + "            17500\n";
        assertEquals( esperado, ajustado.generarTextoFactura( ), "El texto con ajustes no es el esperado." );
    }
}
