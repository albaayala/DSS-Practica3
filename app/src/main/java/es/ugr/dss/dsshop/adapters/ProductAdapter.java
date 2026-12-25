package es.ugr.dss.dsshop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dsshop.R;
import es.ugr.dss.dsshop.cart.CartManager;
import es.ugr.dss.dsshop.models.Product;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private final List<Product> productList;
    private final Runnable onCartUpdated;

    public ProductAdapter(List<Product> productList, Runnable onCartUpdated) {
        this.productList = productList;
        this.onCartUpdated = onCartUpdated;
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);

        holder.txtProductName.setText(product.getName());

        holder.txtProductPrice.setText(String.format(
                Locale.getDefault(), "Precio: %.2f €", product.getPrice()));

        holder.btnAddToCart.setOnClickListener(v -> {
            CartManager.getInstance().addProduct(product);
            onCartUpdated.run();
            Toast.makeText(
                    v.getContext(),
                    product.getName() + " añadido al carrito",
                    Toast.LENGTH_SHORT
            ).show();
        });
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView txtProductName;
        TextView txtProductPrice;
        Button btnAddToCart;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
            btnAddToCart = itemView.findViewById(R.id.btnAddToCart);
        }
    }
}