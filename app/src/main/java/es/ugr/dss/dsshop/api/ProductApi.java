package es.ugr.dss.dsshop.api;

import java.util.List;

import es.ugr.dss.dsshop.models.Product;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.DELETE;
import retrofit2.http.Body;
import retrofit2.http.Path;
import retrofit2.http.Header;

public interface ProductApi {

    // Obtener todos los productos
    @GET("api/products")
    Call<List<Product>> getProducts();

    // Añadir un producto
    @POST("api/products")
    Call<Product> addProduct(
            @Header("Authorization") String authorization,
            @Body Product product
    );

    // Eliminar un producto
    @DELETE("api/products/{id}")
    Call<Void> deleteProduct(
            @Header("Authorization") String authorization,
            @Path("id") Long id
    );
}