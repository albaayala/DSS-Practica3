package es.ugr.dss.dsshop;

import static org.junit.Assert.*;

import org.junit.Before;
import org.junit.Test;

import es.ugr.dss.dsshop.cart.CartManager;
import es.ugr.dss.dsshop.models.Product;

public class ExampleUnitTest {

    private CartManager cart;

    @Before
    public void prepararCarrito() {
        cart = CartManager.getInstance();
        cart.clearCart();
    }

    @Test
    public void productoSeCreaCorrectamente() {
        Product producto = new Product("Portátil", 1000.0);

        assertEquals("Portátil", producto.getName());
        assertEquals(1000.0, producto.getPrice(), 0.001);
    }

    @Test
    public void productoPermiteModificarSusDatos() {
        Product producto = new Product();

        producto.setName("Ratón");
        producto.setPrice(25.0);
        producto.setId(1L);

        assertEquals("Ratón", producto.getName());
        assertEquals(25.0, producto.getPrice(), 0.001);
        assertEquals(Long.valueOf(1), producto.getId());
    }

    @Test
    public void anadirProductoAlCarrito() {
        Product producto = new Product("Ratón", 25.0);

        cart.addProduct(producto);

        assertEquals(1, cart.getCartSize());
    }

    @Test
    public void eliminarProductoDelCarrito() {
        Product producto = new Product("Ratón", 25.0);

        cart.addProduct(producto);
        cart.removeProduct(producto);

        assertEquals(0, cart.getCartSize());
    }

    @Test
    public void calcularPrecioTotal() {
        cart.addProduct(new Product("Portátil", 1000.0));
        cart.addProduct(new Product("Ratón", 25.0));

        assertEquals(1025.0, cart.getTotalPrice(), 0.001);
    }

    @Test
    public void vaciarCarrito() {
        cart.addProduct(new Product("Portátil", 1000.0));
        cart.addProduct(new Product("Ratón", 25.0));

        cart.clearCart();

        assertEquals(0, cart.getCartSize());
        assertEquals(0.0, cart.getTotalPrice(), 0.001);
    }
}