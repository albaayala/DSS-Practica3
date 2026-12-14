package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dsshop.api.ApiClient;
import es.ugr.dss.dsshop.cart.CartManager;
import es.ugr.dss.dsshop.models.Order;
import es.ugr.dss.dsshop.models.Product;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CheckoutActivity extends AppCompatActivity {

    private EditText edtCustomerName;
    private TextView txtCheckoutTotal;
    private Button btnConfirmOrder;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        edtCustomerName = findViewById(R.id.edtCustomerName);
        txtCheckoutTotal = findViewById(R.id.txtCheckoutTotal);
        btnConfirmOrder = findViewById(R.id.btnConfirmOrder);

        double total = CartManager.getInstance().getTotalPrice();

        txtCheckoutTotal.setText(
                String.format(java.util.Locale.getDefault(),
                        "Total de la compra: %.2f €", total)
        );

        btnConfirmOrder.setOnClickListener(v -> confirmarCompra());
    }

    private void confirmarCompra() {

        String customerName = edtCustomerName.getText().toString().trim();

        if (customerName.isEmpty()) {
            edtCustomerName.setError("Introduce tu nombre");
            return;
        }

        List<Product> productos = CartManager.getInstance().getCartItems();

        if (productos.isEmpty()) {
            Toast.makeText(this,
                    "El carrito está vacío",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        List<Long> productIds = new ArrayList<>();

        for (Product product : productos) {
            productIds.add(product.getId());
        }

        double total = CartManager.getInstance().getTotalPrice();

        Order order = new Order(customerName, productIds, total);

        android.util.Log.d("CHECKOUT", "Nombre: " + customerName);
        android.util.Log.d("CHECKOUT", "IDs productos: " + productIds);
        android.util.Log.d("CHECKOUT", "Total: " + total);

        btnConfirmOrder.setEnabled(false);

        ApiClient.getOrderApi().createOrder(order).enqueue(new Callback<Order>() {

            @Override
            public void onResponse(Call<Order> call, Response<Order> response) {

                btnConfirmOrder.setEnabled(true);

                if (response.isSuccessful() && response.body() != null) {

                    CartManager.getInstance().clearCart();

                    Toast.makeText(CheckoutActivity.this,
                            "¡Compra realizada correctamente!",
                            Toast.LENGTH_LONG).show();

                    finish();

                } else {

                    String error = "";

                    try {
                        if (response.errorBody() != null) {
                            error = response.errorBody().string();
                        }
                    } catch (Exception e) {
                        error = e.getMessage();
                    }

                    Toast.makeText(CheckoutActivity.this,
                            "Error al realizar la compra. Código: " + response.code() + "\n" + error,
                            Toast.LENGTH_LONG).show();
                }
            }

            /*@Override
            public void onFailure(Call<Order> call, Throwable t) {

                btnConfirmOrder.setEnabled(true);

                Toast.makeText(CheckoutActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }*/
            @Override
            public void onFailure(Call<Order> call, Throwable t) {

                btnConfirmOrder.setEnabled(true);

                Toast.makeText(CheckoutActivity.this,
                        "Fallo: " + t.getClass().getSimpleName()
                                + "\n" + t.getMessage(),
                        Toast.LENGTH_LONG).show();

                android.util.Log.e("CHECKOUT_ERROR", "Error al enviar pedido", t);
            }
        });
    }
}