package edu.ucas.roomroster;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

import androidx.room.*;
import androidx.lifecycle.*;
import androidx.activity.ComponentActivity;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
public class MainActivity extends ComponentActivity {
    @Entity public static class Student {
        @PrimaryKey(autoGenerate=true) public long id;
        public String name;
        public String toString() { return name; }
    }
    @Dao public interface Students {
        @Query("SELECT * FROM Student ORDER BY name") LiveData<List<Student>> all();
        @Insert void add(Student row);
        @Update void update(Student row);
        @Delete void delete(Student row);
    }
    @Database(entities={Student.class},version=1,exportSchema=false)
    public abstract static class Roster extends RoomDatabase {
        public abstract Students students();
    }
    public static class Model extends AndroidViewModel {
        final Roster db;
        final ExecutorService writes = Executors.newSingleThreadExecutor();
        long selected;
        public Model(android.app.Application app) {
            super(app);
            db = Room.databaseBuilder(app,Roster.class,"students").build();
        }
        void save(String name,boolean delete) {
            Student row = new Student();
            row.name = name;
            row.id = selected;
            selected = 0;
            writes.execute(() -> {
                if (delete) db.students().delete(row);
                else if (row.id == 0) db.students().add(row);
                else db.students().update(row);
            });
        }
        @Override protected void onCleared() { writes.execute(db::close); writes.shutdown(); }
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        Model model = new ViewModelProvider(this).get(Model.class);
        EditText name = findViewById(R.id.name);
        ListView list = findViewById(R.id.students);
        model.db.students().all().observe(this, rows ->
            list.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,rows)));
        list.setOnItemClickListener((p,v,i,id) -> {
            Student s = (Student)p.getItemAtPosition(i);
            model.selected = s.id;
            name.setText(s.name);
        });
        findViewById(R.id.add).setOnClickListener(v -> {
            if (name.getText().toString().trim().isEmpty()) return;
            model.save(name.getText().toString(),false);
            name.setText("");
        });
        findViewById(R.id.remove).setOnClickListener(v -> {
            if (model.selected != 0) model.save("",true);
            name.setText("");
        });
    }
}
