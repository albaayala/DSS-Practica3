package es.ugr.dss.dsshop.cart;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dsshop.models.Product;
/**
 * Encargadad de:
 * - añadir productos al carrito
 * - eliminar productos del carrito
 * - consultar los productos añadidos
 * - vaciar el carrito.
 *
 * Se ha usado el patron singleto, para que solo exista una instacia
 * durante la ejecución de la aplicación.
 */
public class CartManager {
    private static CartManager instance;
    private final List<Product> cartItems;

    private CartManager(){
        cartItems = new ArrayList<>();
    }

    public static CartManager getInstance(){
        if (instance == null){
            instance = new CartManager();
        }
        return instance;
    }

    // Añadir un producto al carrito
    public void addProduct(Product product){
        cartItems.add(product);
    }

    // Eliminar porducto al carrito
    public void removeProduct(Product product){
        cartItems.remove(product);
    }

    // Obtener todos los productos del carrito
    public  List<Product> getCartItems(){
        return cartItems;
    }

    // Vaciar el carrito
    public void clearCart(){
        cartItems.clear();
    }

    // Obtener el número de productos
    public int getCartSize(){
        return cartItems.size();
    }

    // Calcular el precio total
    public double getTotalPrice(){
        double total = 0;

        for (Product p : cartItems){
            total += p.getPrice();
        }

        return total;
    }
}
