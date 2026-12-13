package es.ugr.dss.dsshop.api;

import java.util.List;
import es.ugr.dss.dsshop.models.Product;
import retrofit2.Call;
import retrofit2.http.GET;
public interface ProductApi {
    @GET("api/products")
    Call<List<Product>> getProducts();
}