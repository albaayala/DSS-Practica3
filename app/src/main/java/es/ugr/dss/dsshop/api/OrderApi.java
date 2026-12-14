package es.ugr.dss.dsshop.api;

import es.ugr.dss.dsshop.models.Order;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.POST;

public interface OrderApi {

    @POST("api/orders")
    Call<Order> createOrder(@Body Order order);

}