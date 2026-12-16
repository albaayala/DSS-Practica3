package es.ugr.dss.dsshop;

import android.content.Intent;
import android.os.Bundle;
import android.util.Base64;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.nio.charset.StandardCharsets;

import es.ugr.dss.dsshop.api.ApiClient;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etUsername;
    private EditText etPassword;
    private TextView tvLoginMessage;
    private Button btnLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_login);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        tvLoginMessage = findViewById(R.id.tvLoginMessage);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> iniciarSesion());
    }

    private void iniciarSesion() {

        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (username.isEmpty() || password.isEmpty()) {
            tvLoginMessage.setText("Introduce usuario y contraseña");
            return;
        }

        String credentials = username + ":" + password;

        String encodedCredentials = Base64.encodeToString(
                credentials.getBytes(StandardCharsets.UTF_8),
                Base64.NO_WRAP
        );

        String authorization = "Basic " + encodedCredentials;

        btnLogin.setEnabled(false);

        ApiClient.getAdminApi().checkAdmin(authorization)
                .enqueue(new Callback<ResponseBody>() {

                    @Override
                    public void onResponse(
                            Call<ResponseBody> call,
                            Response<ResponseBody> response) {

                        btnLogin.setEnabled(true);

                        if (response.isSuccessful()) {

                            Toast.makeText(
                                    AdminLoginActivity.this,
                                    "¡Bienvenido, administrador!",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent = new Intent(
                                    AdminLoginActivity.this,
                                    AdminProductsActivity.class
                            );

                            intent.putExtra("authorization", authorization);

                            startActivity(intent);
                            finish();

                        } else if (response.code() == 401) {

                            tvLoginMessage.setText(
                                    "Usuario o contraseña incorrectos"
                            );

                        } else if (response.code() == 403) {

                            tvLoginMessage.setText(
                                    "No tienes permisos de administrador"
                            );

                        } else {

                            tvLoginMessage.setText(
                                    "Error del servidor: " + response.code()
                            );
                        }
                    }

                    @Override
                    public void onFailure(
                            Call<ResponseBody> call,
                            Throwable t) {

                        btnLogin.setEnabled(true);

                        tvLoginMessage.setText(
                                "Error de conexión con el servidor"
                        );
                    }
                });
    }
}