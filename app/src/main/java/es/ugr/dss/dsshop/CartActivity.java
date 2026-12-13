package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import es.ugr.dss.dsshop.adapters.CartAdapter;
import es.ugr.dss.dsshop.cart.CartManager;
import es.ugr.dss.dsshop.models.Product;

public class CartActivity extends AppCompatActivity {

    private RecyclerView recyclerCart;
    private TextView txtCartTotal;
    private CartAdapter cartAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        recyclerCart = findViewById(R.id.recyclerCart);
        txtCartTotal = findViewById(R.id.txtCartTotal);
        Button btnClearCart = findViewById(R.id.btnClearCart);

        recyclerCart.setLayoutManager(new LinearLayoutManager(this));

        actualizarCarrito();

        btnClearCart.setOnClickListener(v -> {
            CartManager.getInstance().clearCart();
            actualizarCarrito();
            Toast.makeText(this, "Carrito vaciado", Toast.LENGTH_SHORT).show();
        });
    }

    private void actualizarCarrito() {
        cartAdapter = new CartAdapter(
                CartManager.getInstance().getCartItems(),
                product -> {
                    CartManager.getInstance().removeProduct(product);
                    actualizarCarrito();
                }
        );

        recyclerCart.setAdapter(cartAdapter);

        double total = CartManager.getInstance().getTotalPrice();

        txtCartTotal.setText(String.format(
                java.util.Locale.getDefault(),
                "Total: %.2f €",
                total
        ));
    }
}