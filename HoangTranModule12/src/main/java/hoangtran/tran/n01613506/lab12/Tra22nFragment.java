// Hoang Tran Tran - N01613506
package hoangtran.tran.n01613506.lab12;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;
import android.media.RingtoneManager;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.maps.CameraUpdateFactory;
import com.google.android.gms.maps.GoogleMap;
import com.google.android.gms.maps.OnMapReadyCallback;
import com.google.android.gms.maps.SupportMapFragment;
import com.google.android.gms.maps.model.LatLng;
import com.google.android.gms.maps.model.Marker;
import com.google.android.gms.maps.model.MarkerOptions;
import com.google.android.material.snackbar.Snackbar;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class Tra22nFragment extends Fragment {
    private GoogleMap mMap;
    private TextView infoTextView;
    private final LatLng initialLocation = new LatLng(43.7285, -79.6087);
    private ActivityResultLauncher<String> notificationPermissionLauncher;
    private final OnMapReadyCallback callback = new OnMapReadyCallback() {
        @Override
        public void onMapReady(@NonNull GoogleMap googleMap) {
            mMap = googleMap;
            MarkerOptions markerOptions = new MarkerOptions()
                    .position(initialLocation)
                    .title(getString(R.string.humber_college))
                    .snippet(getString(R.string.brampton_chi));

            Marker initialMarker = mMap.addMarker(markerOptions);

            mMap.moveCamera(CameraUpdateFactory.newLatLngZoom(initialLocation, 15));
            mMap.getUiSettings().setZoomControlsEnabled(true);

            if (initialMarker != null) {
                initialMarker.showInfoWindow();
            }

            if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED) {
                mMap.setMyLocationEnabled(true);
            } else {
                ActivityCompat.requestPermissions(requireActivity(),
                        new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, 100);
            }

            mMap.setOnMapClickListener(latLng -> {
                Geocoder geocoder = new Geocoder(requireContext(), Locale.getDefault());
                try {
                    List<Address> addresses = geocoder.getFromLocation(latLng.latitude, latLng.longitude, 1);
                    if (!Objects.requireNonNull(addresses).isEmpty()) {
                        Address address = addresses.get(0);
                        String location = address.getAddressLine(0);

                        mMap.clear();

                        Marker marker = mMap.addMarker(new MarkerOptions()
                                .position(latLng)
                                .title(getString(R.string.full_name))
                                .snippet(location));

                        if (marker != null) {
                            marker.showInfoWindow();
                        }

                        mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, 16));

                        infoTextView.setText(location);

                        Snackbar.make(requireView(), location, Snackbar.LENGTH_INDEFINITE)
                                .setAction(R.string.dismiss, v -> {})
                                .show();

                        sendNotification(location);
                    }
                } catch (IOException e) {
                    Log.e(getString(R.string.tr22anFragment), getString(R.string.geocoder_failed), e);
                }
            });
        }
    };

    private void sendNotification(String address) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {

            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            Toast.makeText(getContext(), R.string.notification_permission_required_to_show_address_updates, Toast.LENGTH_SHORT).show();
            return;
        }

        NotificationManager notificationManager = (NotificationManager) requireContext().getSystemService(Context.NOTIFICATION_SERVICE);
        String channelId = getString(R.string.location_channel);

        NotificationChannel channel = new NotificationChannel(channelId, getString(R.string.location_updates), NotificationManager.IMPORTANCE_HIGH);
        channel.enableVibration(true);
        notificationManager.createNotificationChannel(channel);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(requireContext(), channelId)
                .setSmallIcon(R.drawable.ic_location)
                .setContentTitle(getString(R.string.address_change))
                .setContentText(address)
                .setAutoCancel(true)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setVibrate(new long[]{0, 500, 1000})
                .setSound(RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION));

        notificationManager.notify(1, builder.build());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.tra22n_fragment, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        infoTextView = view.findViewById(R.id.hoa_infoTextView);

        notificationPermissionLauncher = registerForActivityResult(
                new ActivityResultContracts.RequestPermission(),
                isGranted -> {
                    if (isGranted) {
                        Toast.makeText(getContext(), R.string.notification_permission_granted, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(getContext(), R.string.notification_permission_denied, Toast.LENGTH_SHORT).show();
                    }
                }
        );

        SupportMapFragment mapFragment = (SupportMapFragment) getChildFragmentManager().findFragmentById(R.id.hoa_map);
        if (mapFragment != null) {
            mapFragment.getMapAsync(callback);
        }
    }
}