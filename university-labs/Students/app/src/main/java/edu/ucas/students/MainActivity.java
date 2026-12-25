package edu.ucas.students;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

import android.database.sqlite.SQLiteDatabase;
import android.content.ContentValues;
import java.util.ArrayList;
public class MainActivity extends Activity {
    SQLiteDatabase db;
    long selected;
    ArrayList<Long> ids = new ArrayList<>();
    EditText name;
    ListView list;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        db = openOrCreateDatabase("students.db", MODE_PRIVATE, null);
        db.execSQL("CREATE TABLE IF NOT EXISTS students(id INTEGER PRIMARY KEY, name TEXT NOT NULL)");
        name = findViewById(R.id.name);
        list = findViewById(R.id.students);
        list.setOnItemClickListener((p,v,i,id) -> {
            selected = ids.get(i);
            name.setText((String)p.getItemAtPosition(i));
        });
        findViewById(R.id.add).setOnClickListener(v -> {
            String text = name.getText().toString().trim();
            if (text.isEmpty()) return;
            ContentValues row = new ContentValues();
            row.put("name",text);
            if (selected == 0) db.insertOrThrow("students", null, row);
            else db.update("students",row,"id=?",new String[]{Long.toString(selected)});
            refresh();
        });
        findViewById(R.id.remove).setOnClickListener(v -> {
            db.delete("students","id=?",new String[]{Long.toString(selected)});
            refresh();
        });
        refresh();
    }
    void refresh() {
        selected = 0;
        name.setText("");
        ids.clear();
        ArrayList<String> rows = new ArrayList<>();
        try (android.database.Cursor c = db.rawQuery("SELECT id,name FROM students ORDER BY name", null)) {
            while (c.moveToNext()) { ids.add(c.getLong(0)); rows.add(c.getString(1)); }
        }
        list.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,rows));
    }
    @Override protected void onDestroy() { db.close(); super.onDestroy(); }
}
