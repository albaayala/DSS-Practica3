package es.ugr.dss.dsshop.api;

import com.google.gson.Gson;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "http://192.168.100.140:8080/";
            //"http://10.0.2.2:8080/";
    private static final Retrofit ROUTING_RETROFIT =
            new Retrofit.Builder()
                    .baseUrl("https://router.project-osrm.org/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
    private static final Retrofit retrofit =
            new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
    public static ProductApi getProductApi() {
        return retrofit.create(ProductApi.class);
    }

    public static OrderApi getOrderApi(){
        return retrofit.create(OrderApi.class);
    }

    public static StoreApi getStoreApi(){
        return retrofit.create(StoreApi.class);
    }
    public static RoutingApi getRoutingApi() {
        return ROUTING_RETROFIT.create(RoutingApi.class);
    }

    public static AdminApi getAdminApi() {
        return retrofit.create(AdminApi.class);
    }
}