package es.ugr.dss.dsshop.api;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Header;

public interface AdminApi {

    @GET("api/admin/check")
    Call<ResponseBody> checkAdmin(
            @Header("Authorization") String authorization
    );
}