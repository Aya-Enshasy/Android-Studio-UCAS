package edu.ucas.store;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

import androidx.activity.ComponentActivity;
import androidx.lifecycle.*;
import java.security.SecureRandom;
import java.security.MessageDigest;
import java.util.concurrent.Executors;
import java.util.concurrent.ExecutorService;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import android.database.sqlite.SQLiteDatabase;
import com.bumptech.glide.Glide;
import java.util.*;
import retrofit2.*;
import retrofit2.http.GET;
import retrofit2.converter.gson.GsonConverterFactory;

public class MainActivity extends ComponentActivity {
    static class Product implements java.io.Serializable {
        int id;
        String title, thumbnail, description;
        double price;
        public String toString() { return title + "  $" + price; }
    }
    static class Page { List<Product> products; }
    interface Api { @GET("products") Call<Page> products(); }
    public static class Shop extends AndroidViewModel {
        final SQLiteDatabase db;
        final MutableLiveData<List<Product>> items = new MutableLiveData<>();
        final MutableLiveData<String> status = new MutableLiveData<>();
        String user;
        final ExecutorService worker = Executors.newSingleThreadExecutor();
        final MutableLiveData<String> active = new MutableLiveData<>();
        private byte[] derive(char[] password, byte[] salt) throws Exception {
            PBEKeySpec spec = new PBEKeySpec(password,salt,600000,256);
            try {
                return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            } finally { spec.clearPassword(); }
        }
        void authenticate(String name,char[] password,boolean create) {
            status.setValue("Checking local account…");
            worker.execute(() -> {
                try {
                    if (create) {
                        byte[] salt = new byte[16];
                        new SecureRandom().nextBytes(salt);
                        db.execSQL("INSERT INTO accounts VALUES(?,?,?)",new Object[]{name,salt,derive(password,salt)});
                    } else {
                        try (android.database.Cursor c = db.rawQuery("SELECT salt,verifier FROM accounts WHERE name=?",new String[]{name})) {
                            if (!c.moveToFirst() || !MessageDigest.isEqual(c.getBlob(1),derive(password,c.getBlob(0)))) {
                                status.postValue("Incorrect local account or password");
                                return;
                            }
                        }
                    }
                    active.postValue(name);
                } catch (android.database.sqlite.SQLiteConstraintException duplicate) {
                    status.postValue("This account exists. Use Sign in.");
                } catch (Exception error) {
                    status.postValue("Unable to open local account: "+error.getClass().getSimpleName());
                } finally { Arrays.fill(password,(char)0); }
            });
        }
        public Shop(android.app.Application app) {
            super(app);
            db = app.openOrCreateDatabase("shop",0,null);
            db.execSQL("CREATE TABLE IF NOT EXISTS saved(user TEXT, kind TEXT, product INTEGER, PRIMARY KEY(user,kind,product))");
            db.execSQL("CREATE TABLE IF NOT EXISTS accounts(name TEXT PRIMARY KEY,salt BLOB NOT NULL,verifier BLOB NOT NULL)");
        }
        void fetch() {
            status.setValue("Loading…");
            new Retrofit.Builder().baseUrl("https://dummyjson.com/").addConverterFactory(GsonConverterFactory.create())
                .build().create(Api.class).products().enqueue(new Callback<Page>() {
                    public void onFailure(Call<Page> c,Throwable t) { status.setValue(t.getMessage()); }
                    public void onResponse(Call<Page> c,Response<Page> r) {
                        if (r.body()==null) { status.setValue("HTTP "+r.code()); return; }
                        items.setValue(r.body().products);
                        status.setValue("Signed in as "+user);
                    }
                });
        }
        boolean contains(String kind,int id) {
            try (android.database.Cursor c=db.rawQuery("SELECT product FROM saved WHERE user=? AND kind=? AND product=?",
                new String[]{user,kind,String.valueOf(id)})) { return c.moveToFirst(); }
        }
        void toggle(String kind,int id) {
            if (contains(kind,id)) db.execSQL("DELETE FROM saved WHERE user=? AND kind=? AND product=?",new Object[]{user,kind,id});
            else db.execSQL("INSERT INTO saved VALUES(?,?,?)",new Object[]{user,kind,id});
        }
        @Override protected void onCleared() { worker.execute(db::close); worker.shutdown(); }
    }
    Shop shop;
    ListView list;
    EditText input;
    String mode = "";
    void display() {
        if (shop.user==null || shop.items.getValue()==null) return;
        List<Product> shown = new ArrayList<>();
        for(Product p:shop.items.getValue()) {
            if (!mode.isEmpty() && !shop.contains(mode,p.id)) continue;
            if (p.title.toLowerCase(Locale.ROOT).contains(input.getText().toString().toLowerCase(Locale.ROOT))) shown.add(p);
        }
        list.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_list_item_1,shown));
    }
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        shop = new ViewModelProvider(this).get(Shop.class);
        TextView status = findViewById(R.id.status);
        input = findViewById(R.id.query);
        list = findViewById(R.id.list);
        shop.items.observe(this,rows -> display());
        shop.status.observe(this,status::setText);
        EditText password = findViewById(R.id.password);
        android.view.View login = findViewById(R.id.credentials);
        android.view.View filters = findViewById(R.id.filters);
        shop.active.observe(this,name -> {
            if (shop.user == null) {
                shop.user=name;
                input.setText("");
                shop.fetch();
            }
            password.setText("");
            password.setVisibility(android.view.View.GONE);
            login.setVisibility(android.view.View.GONE);
            filters.setVisibility(android.view.View.VISIBLE);
            input.setHint("Search products");
        });
        for(int button:new int[]{R.id.register,R.id.login}) findViewById(button).setOnClickListener(v -> {
            String name = input.getText().toString().trim();
            if(name.isEmpty() || password.length()<8) {
                status.setText("Enter a name and at least eight password characters");
                return;
            }
            char[] chars = new char[password.length()];
            password.getText().getChars(0,chars.length,chars,0);
            password.setText("");
            shop.authenticate(name,chars,button==R.id.register);
        });
        for(int button:new int[]{R.id.search,R.id.cart,R.id.favorites}) findViewById(button).setOnClickListener(v -> {
            mode=button==R.id.search?"":button==R.id.cart?"cart":"favorites";
            display();
        });
        list.setOnItemClickListener((parent,v,pos,id) -> {
            Product p=(Product)parent.getItemAtPosition(pos);
            LinearLayout box=new LinearLayout(this);
            box.setOrientation(LinearLayout.VERTICAL);
            ImageView art=new ImageView(this);
            box.addView(art,-1,320);
            Glide.with(this).load(p.thumbnail).into(art);
            TextView description=new TextView(this);
            description.setText(p.description);
            box.addView(description);
            new android.app.AlertDialog.Builder(this).setTitle(p.toString()).setView(box)
                .setPositiveButton(shop.contains("cart",p.id)?"Remove from cart":"Add to cart",(d,i)->{shop.toggle("cart",p.id);display();})
                .setNeutralButton(shop.contains("favorites",p.id)?"Unfavorite":"Favorite",(d,i)->{shop.toggle("favorites",p.id);display();})
                .setNegativeButton("Back",null).show();
        });
    }
}
