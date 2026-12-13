/*package es.ugr.dss.dsshop;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
    }
}*/

package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.widget.Toast;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dsshop.api.ApiClient;
import es.ugr.dss.dsshop.models.Product;
import es.ugr.dss.dsshop.models.ProductAdapter;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    //private TextView txtProducts;
    private RecyclerView recyclerProducts;
    private ProductAdapter productAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        //txtProducts = findViewById(R.id.txtProducts);

        recyclerProducts = findViewById(R.id.recyclerProducts);

        recyclerProducts.setLayoutManager(
                new LinearLayoutManager(this)
        );

        loadProducts();
    }

    private void loadProducts() {

        ApiClient.getProductApi()
                .getProducts()
                .enqueue(new Callback<List<Product>>() {

                    @Override
                    public void onResponse(
                            Call<List<Product>> call,
                            Response<List<Product>> response) {

                        /*if (!response.isSuccessful()) {
                            txtProducts.setText(
                                    "HTTP error: " + response.code());
                            return;
                        }

                        List<Product> products = response.body();

                        if (products == null || products.isEmpty()) {
                            txtProducts.setText("No products found");
                            return;
                        }

                        StringBuilder result = new StringBuilder();
                        result.append("PRODUCT CATALOG\n\n");

                        for (Product p : products) {
                            result.append(p.getName())
                                    .append("\n")
                                    .append(String.format(
                                            Locale.getDefault(),
                                            "%.2f EUR\n\n",
                                            p.getPrice()));
                        }

                        txtProducts.setText(result.toString());

                         */
                        if (response.isSuccessful() && response.body() != null) {

                            List<Product> productos = response.body();

                            productAdapter = new ProductAdapter(productos);

                            recyclerProducts.setAdapter(productAdapter);

                        } else {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Error HTTP: " + response.code(),
                                    Toast.LENGTH_LONG
                            ).show();
                        }

                    }

                    @Override
                    public void onFailure(Call<List<Product>> call,  Throwable t) {

                        //txtProducts.setText("Connection error: " + t.getMessage());

                        Toast.makeText(MainActivity.this, "Error de conexión " + t.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }
}