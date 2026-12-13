package es.ugr.dss.dsshop.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

import es.ugr.dss.dsshop.R;
import es.ugr.dss.dsshop.models.Product;

// Administra la lista de productos
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    private List<Product> productList;

    public ProductAdapter(List<Product> productList) {
        this.productList = productList;
    }

    // crea visualemtente cada fila usando item_product
    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_product, parent, false);

        return new ProductViewHolder(view);
    }

    // introduce el nombre y el precio de cada producto
    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {

        Product product = productList.get(position);

        holder.txtProductName.setText(product.getName());

        holder.txtProductPrice.setText(
                String.format(Locale.getDefault(), "Precio: %.2f €", product.getPrice())
        );
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    // Contiene las referencias de los TextViews de cada fila
    public static class ProductViewHolder extends RecyclerView.ViewHolder {

        TextView txtProductName;
        TextView txtProductPrice;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);

            txtProductName = itemView.findViewById(R.id.txtProductName);
            txtProductPrice = itemView.findViewById(R.id.txtProductPrice);
        }
    }
}