package hoangtran.tran.n01613506.lab12;

import android.Manifest;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import android.graphics.Color;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import androidx.fragment.app.Fragment;

import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.ArrayList;

public class TranActivity12 extends AppCompatActivity {

    private TabLayout tabLayout;
    private ViewPager2 viewPager;

    private static final int PERMISSION_REQUEST_CONTACT = 1001;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.hoa_toolbar);
        setSupportActionBar(toolbar);

        tabLayout = findViewById(R.id.hoa_tabLayout);
        viewPager = findViewById(R.id.hoa_viewPager);

        ArrayList<Fragment> fragmentList = new ArrayList<>();
        fragmentList.add(new Ho11angFragment());
        fragmentList.add(new Tra22nFragment());
        fragmentList.add(new N0133613506Fragment());
        fragmentList.add(new HT44Fragment());

        ViewPagerAdapter adapter = new ViewPagerAdapter(this, fragmentList);
        viewPager.setAdapter(adapter);

        new TabLayoutMediator(tabLayout, viewPager,
                (tab, position) -> {
                    switch (position) {
                        case 0:
                            tab.setText(R.string.Firstname);
                            tab.setIcon(R.drawable.ic_home);
                            break;
                        case 1:
                            tab.setText(R.string.tran1);
                            tab.setIcon(R.drawable.cart);
                            break;
                        case 2:
                            tab.setText(R.string.fragment3);
                            tab.setIcon(R.drawable.truck_icon);
                            break;
                        case 3:
                            tab.setText(R.string.htt);
                            tab.setIcon(R.drawable.message);
                            break;
                    }
                }).attach();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_contacts) {
            int currentTab = tabLayout.getSelectedTabPosition();

            if (currentTab != 3) {
                // Not on 4th tab, switch to it
                viewPager.setCurrentItem(3);
                return true;
            } else {
                // Already on 4th tab, show contact
                if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                        != PackageManager.PERMISSION_GRANTED) {
                    ActivityCompat.requestPermissions(this,
                            new String[]{Manifest.permission.READ_CONTACTS},
                            PERMISSION_REQUEST_CONTACT);
                } else {
                    showFirstContact();
                }
                return true;
            }
        }
        return super.onOptionsItemSelected(item);
    }

    private void showFirstContact() {
        Cursor cursor = getContentResolver().query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                null, null, null, null
        );

        if (cursor != null && cursor.moveToFirst()) {
            String name = cursor.getString(cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow(
                    ContactsContract.CommonDataKinds.Phone.NUMBER));
            cursor.close();

            AlertDialog dialog = new AlertDialog.Builder(this).create();

            TextView msg = new TextView(this);
            msg.setText(getString(R.string.Name) + name + getString(R.string.Phone) + phone);

            msg.setPadding(50, 50, 50, 50);
            msg.setTextSize(18);
            msg.setTextColor(Color.BLACK);
            msg.setBackgroundColor(Color.GREEN);

            dialog.setView(msg);
            dialog.setButton(AlertDialog.BUTTON_POSITIVE, getString(R.string.OK), (d, w) -> d.dismiss());
            dialog.show();
        } else {
            Toast.makeText(this, "No contacts found", Toast.LENGTH_SHORT).show();
        }
    }

    // Handle permission result
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CONTACT) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showFirstContact();
            } else {
                Toast.makeText(this, getString(R.string.contact_per_denied), Toast.LENGTH_SHORT).show();
            }
        }
    }
}
