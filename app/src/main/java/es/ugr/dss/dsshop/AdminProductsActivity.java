package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.content.Intent;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import es.ugr.dss.dsshop.adapters.AdminProductAdapter;
import es.ugr.dss.dsshop.api.ApiClient;
import es.ugr.dss.dsshop.models.Product;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminProductsActivity extends AppCompatActivity {

    private EditText etProductName;
    private EditText etProductPrice;
    private Button btnAddProduct;
    private RecyclerView recyclerAdminProducts;

    private AdminProductAdapter adapter;
    private final List<Product> productList = new ArrayList<>();
    private String authorization;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_products);

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_admin);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                Intent intent = new Intent(AdminProductsActivity.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                startActivity(intent);
                finish();
                return true;

            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(AdminProductsActivity.this, CartActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_map) {
                startActivity(new Intent(AdminProductsActivity.this, MapActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_admin) {
                return true;
            }

            return false;
        });

        etProductName = findViewById(R.id.etProductName);
        etProductPrice = findViewById(R.id.etProductPrice);
        btnAddProduct = findViewById(R.id.btnAddProduct);
        recyclerAdminProducts = findViewById(R.id.recyclerAdminProducts);

        authorization = getIntent().getStringExtra("authorization");

        recyclerAdminProducts.setLayoutManager(new LinearLayoutManager(this));

        adapter = new AdminProductAdapter(productList, this::eliminarProducto);
        recyclerAdminProducts.setAdapter(adapter);

        btnAddProduct.setOnClickListener(v -> agregarProducto());

        cargarProductos();
    }

    private void cargarProductos() {
        ApiClient.getProductApi().getProducts().enqueue(new Callback<List<Product>>() {
            @Override
            public void onResponse(Call<List<Product>> call, Response<List<Product>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    productList.clear();
                    productList.addAll(response.body());
                    adapter.notifyDataSetChanged();
                } else {
                    Toast.makeText(AdminProductsActivity.this,
                            "Error al cargar productos", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<Product>> call, Throwable t) {
                Toast.makeText(AdminProductsActivity.this,
                        "Error de conexión", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void agregarProducto() {
        String name = etProductName.getText().toString().trim();
        String priceText = etProductPrice.getText().toString().trim();

        if (name.isEmpty() || priceText.isEmpty()) {
            Toast.makeText(this, "Completa todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        double price;

        try {
            price = Double.parseDouble(priceText.replace(",", "."));
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Introduce un precio válido", Toast.LENGTH_SHORT).show();
            return;
        }

        if (price < 0) {
            Toast.makeText(this, "El precio no puede ser negativo", Toast.LENGTH_SHORT).show();
            return;
        }

        Product product = new Product(name, price);

        btnAddProduct.setEnabled(false);

        ApiClient.getProductApi().addProduct(authorization, product)
                .enqueue(new Callback<Product>() {
                    @Override
                    public void onResponse(Call<Product> call, Response<Product> response) {
                        btnAddProduct.setEnabled(true);

                        if (response.isSuccessful()) {
                            etProductName.setText("");
                            etProductPrice.setText("");

                            Toast.makeText(AdminProductsActivity.this,
                                    "Producto añadido correctamente",
                                    Toast.LENGTH_SHORT).show();

                            cargarProductos();
                        } else if (response.code() == 401) {
                            Toast.makeText(AdminProductsActivity.this,
                                    "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
                        } else if (response.code() == 403) {
                            Toast.makeText(AdminProductsActivity.this,
                                    "No tienes permisos", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(AdminProductsActivity.this,
                                    "Error al añadir: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Product> call, Throwable t) {
                        btnAddProduct.setEnabled(true);
                        Toast.makeText(AdminProductsActivity.this,
                                "Error de conexión al añadir producto",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void eliminarProducto(Product product) {
        ApiClient.getProductApi().deleteProduct(authorization, product.getId())
                .enqueue(new Callback<Void>() {
                    @Override
                    public void onResponse(Call<Void> call, Response<Void> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(AdminProductsActivity.this,
                                    "Producto eliminado",
                                    Toast.LENGTH_SHORT).show();

                            cargarProductos();
                        } else if (response.code() == 401) {
                            Toast.makeText(AdminProductsActivity.this,
                                    "Debes iniciar sesión", Toast.LENGTH_SHORT).show();
                        } else if (response.code() == 403) {
                            Toast.makeText(AdminProductsActivity.this,
                                    "No tienes permisos", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(AdminProductsActivity.this,
                                    "Error al eliminar: " + response.code(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Void> call, Throwable t) {
                        Toast.makeText(AdminProductsActivity.this,
                                "Error de conexión al eliminar",
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }
}