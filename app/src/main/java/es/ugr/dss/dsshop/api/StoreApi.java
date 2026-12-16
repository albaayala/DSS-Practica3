package es.ugr.dss.dsshop.api;

import java.util.List;

import es.ugr.dss.dsshop.models.Store;
import retrofit2.Call;
import retrofit2.http.GET;

public interface StoreApi {
    @GET("api/stores")
    Call<List<Store>> getStores();
}
