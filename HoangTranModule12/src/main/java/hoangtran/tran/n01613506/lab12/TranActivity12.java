package hoangtran.tran.n01613506.lab12;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;
import java.util.ArrayList;

public class TranActivity12 extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Toolbar toolbar = findViewById(R.id.hoa_toolbar);
        setSupportActionBar(toolbar);

        TabLayout tabLayout = findViewById(R.id.hoa_tabLayout);
        ViewPager2 viewPager = findViewById(R.id.hoa_viewPager);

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
                            tab.setText(R.string.nguyen1);
                            tab.setIcon(R.drawable.cart);
                            break;
                        case 2:
                            tab.setText(R.string.fragment3);
                            tab.setIcon(R.drawable.truck_icon);
                            break;
                        case 3:
                            tab.setText(R.string.cpn);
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
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(getString(R.string.content_contacts_people)));
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}