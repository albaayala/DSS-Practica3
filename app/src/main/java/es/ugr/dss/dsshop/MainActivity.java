package es.ugr.dss.dsshop;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.List;

import es.ugr.dss.dsshop.api.ApiClient;
import es.ugr.dss.dsshop.adapters.ProductAdapter;
import es.ugr.dss.dsshop.models.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerProducts;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        recyclerProducts = findViewById(R.id.recyclerProducts);
        recyclerProducts.setLayoutManager(new LinearLayoutManager(this));

        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);
        bottomNavigation.setSelectedItemId(R.id.nav_home);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(MainActivity.this, CartActivity.class));
                return true;
            } else if (id == R.id.nav_map) {
                startActivity(new Intent(MainActivity.this, MapActivity.class));
                return true;
            } else if (id == R.id.nav_admin) {
                startActivity(new Intent(MainActivity.this, AdminLoginActivity.class));
                return true;
            }

            return false;
        });

        cargarProductos();
    }

    @Override
    protected void onResume() {
        super.onResume();
        cargarProductos();
        actualizarBadgeCarrito();
    }

    private void actualizarBadgeCarrito() {
        BottomNavigationView bottomNavigation = findViewById(R.id.bottomNavigation);

        int cantidad = es.ugr.dss.dsshop.cart.CartManager
                .getInstance().getCartSize();

        com.google.android.material.badge.BadgeDrawable badge =
                bottomNavigation.getOrCreateBadge(R.id.nav_cart);

        if (cantidad > 0) {
            badge.setVisible(true);
            badge.setNumber(cantidad);
        } else {
            badge.clearNumber();
            badge.setVisible(false);
        }
    }

    private void cargarProductos() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<Product> productos = response.body();
                    ProductAdapter productAdapter = new ProductAdapter(productos, MainActivity.this::actualizarBadgeCarrito);
                    recyclerProducts.setAdapter(productAdapter);
                } else {
                    Toast.makeText(MainActivity.this,
                            "Error HTTP: " + response.code(),
                            Toast.LENGTH_LONG).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(MainActivity.this,
                        "Error de conexión: " + t.getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }
}