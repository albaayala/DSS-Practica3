package es.ugr.dss.dsshop;

import android.os.Bundle;
import android.Manifest;
import android.graphics.drawable.Drawable;
import android.content.pm.PackageManager;
import android.location.Location;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Color;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.ScaleBarOverlay;
import org.osmdroid.views.overlay.Marker;
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider;
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay;

public class MapActivity extends AppCompatActivity {
    private MapView mapView;
    private MyLocationNewOverlay myLocationOverlay;
    private static final int LOCATION_PERMISSION_REQUEST = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Configuration.getInstance().setUserAgentValue(getPackageName());

        setContentView(R.layout.activity_map);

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
        Marker marker = new Marker(mapView);
        marker.setPosition(granada);
        marker.setTitle("DSSHOP");
        marker.setSnippet("Ubicación de nuestra tienda");
        // añadir marcador al mapa
        mapView.getOverlays().add(marker);
        // mostrar la info al puslas el marcador
        marker.setOnMarkerClickListener((m, map)->{
            m.showInfoWindow();
            return true;
        });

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

        // Crear un icono circular azul con borde blanco
        int size = 48;
        Bitmap bitmap = Bitmap.createBitmap(
                size, size, Bitmap.Config.ARGB_8888);

        Canvas canvas = new Canvas(bitmap);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // Borde blanco
        paint.setColor(Color.WHITE);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawCircle(24, 24, 12, paint);

        // Centro azul
        paint.setColor(Color.rgb(25, 118, 210));
        canvas.drawCircle(24, 24, 9, paint);

        // Aplicar el icono al indicador
        myLocationOverlay.setPersonIcon(bitmap);
        myLocationOverlay.setPersonAnchor(0.5f, 0.5f);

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
}