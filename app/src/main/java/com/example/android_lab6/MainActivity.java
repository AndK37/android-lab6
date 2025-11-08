package com.example.android_lab6;

import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.SimpleAdapter;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;

public class MainActivity extends AppCompatActivity {
    private ListView listView;
    private LinearLayout buttonsLL;
    private DBHelper helper;
    private SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        listView = findViewById(R.id.mainLV);
        buttonsLL = findViewById(R.id.buttonsLL);

        helper = new DBHelper(MainActivity.this);
        try {
            database = helper.getWritableDatabase();
        } catch (Exception e) {
            e.printStackTrace();
        }

        Cursor cursor = database.rawQuery("SELECT * FROM categories", null);
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            Button b = new Button(this);
            b.setText(cursor.getString(1));
            int category_id = cursor.getInt(0);
            b.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    updateListView(category_id);
                }
            });
            buttonsLL.addView(b, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            cursor.moveToNext();
        }
        cursor.close();
    }
    private void updateListView(int categoryId) {
        ArrayList<HashMap<String, String>> products = new ArrayList<>();
        HashMap<String, String> product;

        Cursor cursor = database.rawQuery("SELECT * FROM products WHERE category_id = ?", new String[]{Integer.toString(categoryId)});
        cursor.moveToFirst();
        while (!cursor.isAfterLast()) {
            product = new HashMap<>();
            product.put("name", cursor.getString(1));
            product.put("desc", cursor.getString(2));
            product.put("price", cursor.getString(3));
            products.add(product);
            cursor.moveToNext();
        }
        cursor.close();

        SimpleAdapter adapter = new SimpleAdapter(
                MainActivity.this,
                products, R.layout.listview_item,
                new String[] {"name", "desc", "price"},
                new int[] {R.id.name, R.id.desc, R.id.price}
        );
        listView.setAdapter(adapter);
    }
}