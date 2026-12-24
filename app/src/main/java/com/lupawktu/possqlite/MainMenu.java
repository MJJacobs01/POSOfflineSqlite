package com.lupawktu.possqlite;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import android.view.View;
import android.widget.RelativeLayout;

import com.lupawktu.possqlite.PublicMethod.SetDefaultStore;

/**
 * Created by Mind on 6/2/2017.
 */
public class MainMenu extends AppCompatActivity implements View.OnClickListener {
    RelativeLayout product;
    RelativeLayout order;
    RelativeLayout setting;
    RelativeLayout report;
    RelativeLayout member;
    RelativeLayout other;

    SetDefaultStore setDefaultStore;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main_menu);
        product = findViewById(R.id.product);
        order = findViewById(R.id.order);
        setting = findViewById(R.id.setting);
        report = findViewById(R.id.report);
        member = findViewById(R.id.member);
        other = findViewById(R.id.other);
        setDefaultStore = new SetDefaultStore(this);

        getSupportActionBar().setTitle(setDefaultStore.getDefaultStore().get(SetDefaultStore.KEY_NAME));

        product.setOnClickListener(this);
        order.setOnClickListener(this);
        setting.setOnClickListener(this);
        report.setOnClickListener(this);
        member.setOnClickListener(this);
        other.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        // if/else instead of switch(R.id.*): AGP 9 generates non-final R
        // fields (the android.nonFinalResIds opt-out is deprecated), so
        // R.id.* is not a compile-time constant for case labels.
        int id = view.getId();
        if (id == R.id.product) {
            Intent a1 = new Intent(MainMenu.this, ProductCategory.class);
            startActivity(a1);
        } else if (id == R.id.order) {
            // not implemented yet
        } else if (id == R.id.setting) {
            // not implemented yet
        } else if (id == R.id.report) {
            // not implemented yet
        } else if (id == R.id.member) {
            // not implemented yet
        } else if (id == R.id.other) {
            Intent a6 = new Intent(MainMenu.this, DisplayStore.class);
            startActivity(a6);
        }
    }
}
