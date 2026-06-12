package com.example.lab8b_farhah;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.bumptech.glide.Glide;

import org.json.JSONObject;

public class PlaceDetailActivity extends AppCompatActivity {

    private ImageView imagePlace;
    private TextView txtName, txtAddress, txtPhone,
            txtRating, txtWebsite, txtOpenNow;

    private String placeId;

    private static final String API_KEY =
            "AIzaSyDr64tr-Y3YopYDi7PmbUou96Q0o3wSYlI";

    private double lat = 0;
    private double lng = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_place_detail);

        imagePlace = findViewById(R.id.imagePlace);
        txtName = findViewById(R.id.txtName);
        txtAddress = findViewById(R.id.txtAddress);
        txtPhone = findViewById(R.id.txtPhone);
        txtRating = findViewById(R.id.txtRating);
        txtWebsite = findViewById(R.id.txtWebsite);
        txtOpenNow = findViewById(R.id.txtOpenNow);

        placeId = getIntent().getStringExtra("place_id");

        Toast.makeText(this,
                "Place ID: " + placeId,
                Toast.LENGTH_SHORT).show();

        setupClickableItems();
        loadPlaceDetails();
    }

    private void setupClickableItems() {

        txtPhone.setOnClickListener(v -> {

            String phone = txtPhone.getText().toString();

            if (!phone.isEmpty()) {

                Intent intent =
                        new Intent(Intent.ACTION_DIAL);

                intent.setData(
                        Uri.parse("tel:" + phone));

                startActivity(intent);
            }
        });

        txtWebsite.setOnClickListener(v -> {

            String url =
                    txtWebsite.getText().toString();

            if (url.isEmpty()) return;

            if (!url.startsWith("http")) {
                url = "https://" + url;
            }

            Intent browser =
                    new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(url));

            startActivity(browser);
        });

        txtAddress.setOnClickListener(v -> {

            if (lat == 0 && lng == 0) return;

            String navigation =
                    "google.navigation:q="
                            + lat + "," + lng;

            Intent intent =
                    new Intent(
                            Intent.ACTION_VIEW,
                            Uri.parse(navigation));

            intent.setPackage(
                    "com.google.android.apps.maps");

            startActivity(intent);
        });
    }

    private void loadPlaceDetails() {

        if (placeId == null) {

            Toast.makeText(
                    this,
                    "Place ID not found",
                    Toast.LENGTH_SHORT).show();

            return;
        }

        String url =
                "https://maps.googleapis.com/maps/api/place/details/json?"
                        + "place_id=" + placeId
                        + "&fields=name,"
                        + "formatted_address,"
                        + "formatted_phone_number,"
                        + "rating,"
                        + "website,"
                        + "opening_hours,"
                        + "geometry,"
                        + "photos"
                        + "&key=" + API_KEY;

        RequestQueue queue =
                Volley.newRequestQueue(this);

        JsonObjectRequest request =
                new JsonObjectRequest(
                        Request.Method.GET,
                        url,
                        null,
                        response -> {

                            try {

                                JSONObject result =
                                        response.getJSONObject("result");

                                txtName.setText(
                                        result.optString("name",
                                                "No Name"));

                                txtAddress.setText(
                                        result.optString(
                                                "formatted_address",
                                                "No Address"));

                                txtPhone.setText(
                                        result.optString(
                                                "formatted_phone_number",
                                                "No Phone"));

                                txtWebsite.setText(
                                        result.optString(
                                                "website",
                                                "No Website"));

                                txtRating.setText(
                                        "Rating: "
                                                + result.optDouble(
                                                "rating", 0));

                                if (result.has("opening_hours")) {

                                    boolean openNow =
                                            result.getJSONObject(
                                                            "opening_hours")
                                                    .optBoolean(
                                                            "open_now");

                                    txtOpenNow.setText(
                                            openNow ?
                                                    "Open Now"
                                                    :
                                                    "Closed");
                                }

                                if (result.has("geometry")) {

                                    JSONObject location =
                                            result.getJSONObject("geometry")
                                                    .getJSONObject("location");

                                    lat =
                                            location.getDouble("lat");

                                    lng =
                                            location.getDouble("lng");
                                }

                                if (result.has("photos")) {

                                    String photoReference =
                                            result.getJSONArray("photos")
                                                    .getJSONObject(0)
                                                    .getString(
                                                            "photo_reference");

                                    String photoUrl =
                                            "https://maps.googleapis.com/maps/api/place/photo"
                                                    + "?maxwidth=800"
                                                    + "&photo_reference="
                                                    + photoReference
                                                    + "&key="
                                                    + API_KEY;

                                    Glide.with(
                                                    PlaceDetailActivity.this)
                                            .load(photoUrl)
                                            .into(imagePlace);
                                }

                            } catch (Exception e) {

                                e.printStackTrace();

                                Toast.makeText(
                                        PlaceDetailActivity.this,
                                        "Error loading details",
                                        Toast.LENGTH_SHORT).show();
                            }

                        },
                        error -> {

                            Log.e(
                                    "DETAIL_ERROR",
                                    error.toString());

                            Toast.makeText(
                                    PlaceDetailActivity.this,
                                    "Request Failed",
                                    Toast.LENGTH_SHORT).show();
                        });

        queue.add(request);
    }
}