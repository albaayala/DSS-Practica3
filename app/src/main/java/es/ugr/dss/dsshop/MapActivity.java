package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.Manifest;
import android.graphics.drawable.Drawable;
import android.content.pm.PackageManager;
import android.content.Intent;
import android.location.Location;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.overlay.Polyline;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.ScaleBarOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

import java.util.List;
import java.util.ArrayList;

import es.ugr.dss.dsshop.api.ApiClient;
import es.ugr.dss.dsshop.models.Store;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.google.gson.JsonObject;
import com.google.gson.JsonArray;
import com.google.android.material.bottomnavigation.BottomNavigationView;


public class MapActivity extends AppCompatActivity {
    private MapView mapView;
    private GeoPoint currentLocation;
    private Polyline routeOverlay;
    private MyLocationNewOverlay myLocationOverlay;
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);

        BottomNavigationView bottomNavigation =
                findViewById(R.id.bottomNavigation);

        bottomNavigation.setSelectedItemId(R.id.nav_map);

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();

            if (id == R.id.nav_home) {
                startActivity(new Intent(MapActivity.this, MainActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(MapActivity.this, CartActivity.class));
                finish();
                return true;

            } else if (id == R.id.nav_map) {
                return true;

            } else if (id == R.id.nav_admin) {
                startActivity(new Intent(MapActivity.this, AdminLoginActivity.class));
                finish();
                return true;
            }

            return false;
        });

        mapView = findViewById(R.id.mapView);

        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);

        // Centrar el mapa en Granada
        GeoPoint granada = new GeoPoint(37.1773, -3.5986);

        mapView.getController().setZoom(14.0);
        mapView.getController().setCenter(granada);

        // Mostrar escala
        ScaleBarOverlay scaleBar = new ScaleBarOverlay(mapView);
        mapView.getOverlays().add(scaleBar);

        // Crear marcador
       /* Marker marker = new Marker(mapView);
        marker.setPosition(granada);
        marker.setTitle("DSSHOP");
        marker.setSnippet("Ubicación de nuestra tienda");
        // añadir marcador al mapa
        mapView.getOverlays().add(marker);
        // mostrar la info al puslas el marcador
        marker.setOnMarkerClickListener((m, map)->{
            m.showInfoWindow();
            return true;
        });*/


        cargarAlmacenes();

        //
        if (ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(this,
                        Manifest.permission.ACCESS_COARSE_LOCATION)
                        == PackageManager.PERMISSION_GRANTED) {

            activarUbicacion();

        } else {
            ActivityCompat.requestPermissions(this,
                    new String[]{
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                    },
                    LOCATION_PERMISSION_REQUEST);
        }

    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
    }

    private void activarUbicacion(){
        /*myLocationOverlay = new MyLocationNewOverlay(
                new GpsMyLocationProvider(this), mapView
        );

        myLocationOverlay.setPersonHotspot(24, 24);

        myLocationOverlay.enableFollowLocation();

        mapView.getOverlays().add(myLocationOverlay);*/

        myLocationOverlay = new MyLocationNewOverlay(
                new GpsMyLocationProvider(this), mapView);

        myLocationOverlay.runOnFirstFix(() -> {
            if (myLocationOverlay.getMyLocation() != null) {
                currentLocation = myLocationOverlay.getMyLocation();
            }
        });

        // Crear un icono circular azul con borde blanco
        int size = 96;
        Bitmap bitmap = Bitmap.createBitmap(
                size, size, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Borde blanco
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(48, 48, 24, paint);

        // Centro azul
        paint.setColor(Color.rgb(25, 118, 210));
        canvas.drawCircle(48, 48, 19, paint);

        // Aplicar el icono al indicador
        myLocationOverlay.setPersonIcon(bitmap);
        myLocationOverlay.setPersonAnchor(0.5f, 0.5f);
        myLocationOverlay.setDirectionArrow(bitmap, bitmap);

        myLocationOverlay.enableMyLocation();
        mapView.getOverlays().add(myLocationOverlay);
        mapView.invalidate();
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           String[] permissions, int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == LOCATION_PERMISSION_REQUEST) {

            if (grantResults.length > 0 &&
                    grantResults[0] == PackageManager.PERMISSION_GRANTED) {

                activarUbicacion();
            }
        }
    }

    private void cargarAlmacenes(){
        ApiClient.getStoreApi().getStores().enqueue(new Callback<List<Store>>() {
            @Override
            public void onResponse(Call<List<Store>> call, Response<List<Store>> response){
                if(response.isSuccessful() && response.body() != null){
                    for (Store store : response.body()){
                        GeoPoint position = new GeoPoint(
                                store.getLatitude(),
                                store.getLongitude()
                        );

                        Marker marker = new Marker(mapView);
                        marker.setPosition(position);
                        marker.setTitle(store.getName());
                        marker.setSnippet("Punto de venta");

                        marker.setOnMarkerClickListener((m, map) -> {

                            m.setSnippet("Pulsa aquí para obtener indicaciones");

                            m.showInfoWindow();

                            m.setOnMarkerClickListener((markerClicked, mapView) -> {
                                calcularRuta(position);
                                return true;
                            });

                            return true;
                        });

                        mapView.getOverlays().add(marker);
                    }

                    mapView.invalidate();
                }
            }

            @Override
            public void onFailure(Call<List<Store>> call, Throwable t){
                Toast.makeText(MapActivity.this, "Error al cargar los almacenes: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void calcularRuta(GeoPoint destino) {

        if (myLocationOverlay == null ||
                myLocationOverlay.getMyLocation() == null) {

            Toast.makeText(this,
                    "Todavía no se ha obtenido tu ubicación",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        GeoPoint origen = myLocationOverlay.getMyLocation();

        String coordinates =
                origen.getLongitude() + "," + origen.getLatitude() + ";" +
                        destino.getLongitude() + "," + destino.getLatitude();

        ApiClient.getRoutingApi().getRoute(
                coordinates,
                "full",
                "geojson"
        ).enqueue(new Callback<JsonObject>() {

            @Override
            public void onResponse(Call<JsonObject> call,
                                   Response<JsonObject> response) {

                if (response.isSuccessful() && response.body() != null) {

                    JsonArray routes = response.body().getAsJsonArray("routes");

                    if (routes == null || routes.size() == 0) {
                        Toast.makeText(MapActivity.this,
                                "No se ha encontrado ninguna ruta",
                                Toast.LENGTH_SHORT).show();
                        return;
                    }

                    JsonObject route = routes.get(0).getAsJsonObject();

                    JsonObject geometry = route.getAsJsonObject("geometry");
                    JsonArray coordinates =
                            geometry.getAsJsonArray("coordinates");

                    List<GeoPoint> points = new ArrayList<>();

                    for (int i = 0; i < coordinates.size(); i++) {

                        JsonArray coordinate =
                                coordinates.get(i).getAsJsonArray();

                        double longitude = coordinate.get(0).getAsDouble();
                        double latitude = coordinate.get(1).getAsDouble();

                        points.add(new GeoPoint(latitude, longitude));
                    }

                    if (routeOverlay != null) {
                        mapView.getOverlays().remove(routeOverlay);
                    }

                    routeOverlay = new Polyline();
                    routeOverlay.setPoints(points);
                    routeOverlay.setColor(Color.BLUE);
                    routeOverlay.setWidth(10f);

                    mapView.getOverlays().add(routeOverlay);
                    mapView.invalidate();

                    mapView.getController().animateTo(origen);

                } else {
                    Toast.makeText(MapActivity.this,
                            "Error al obtener la ruta",
                            Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                Toast.makeText(MapActivity.this,
                        "Error de conexión al calcular la ruta",
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}