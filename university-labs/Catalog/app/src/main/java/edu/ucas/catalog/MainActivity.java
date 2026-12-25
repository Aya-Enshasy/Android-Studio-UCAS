package edu.ucas.catalog;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

import androidx.recyclerview.widget.*;
import android.view.ViewGroup;
import retrofit2.*;
import retrofit2.http.GET;
import retrofit2.converter.gson.GsonConverterFactory;
import java.util.List;
public class MainActivity extends Activity {
    static class Post { String title; }
    interface Api { @GET("posts") Call<List<Post>> posts(); }
    static class Row extends RecyclerView.ViewHolder {
        Row(TextView v) { super(v); v.setPadding(24,24,24,24); }
    }
    Call<List<Post>> request;
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        TextView status = findViewById(R.id.status);
        RecyclerView list = findViewById(R.id.posts);
        list.setLayoutManager(new LinearLayoutManager(this));
        Api api = new Retrofit.Builder().baseUrl("https://jsonplaceholder.typicode.com/")
            .addConverterFactory(GsonConverterFactory.create()).build().create(Api.class);
        request = api.posts();
        request.enqueue(new Callback<List<Post>>() {
            public void onFailure(Call<List<Post>> call,Throwable t) { status.setText(t.getMessage()); }
            public void onResponse(Call<List<Post>> call,Response<List<Post>> response) {
                List<Post> rows = response.body();
                if (rows == null) { status.setText("HTTP "+response.code()); return; }
                status.setText("Posts: "+rows.size());
                list.setAdapter(new RecyclerView.Adapter<Row>() {
                    public int getItemCount() { return rows.size(); }
                    public Row onCreateViewHolder(ViewGroup p,int type) { return new Row(new TextView(p.getContext())); }
                    public void onBindViewHolder(Row row,int i) { ((TextView)row.itemView).setText(rows.get(i).title); }
                });
            }
        });
    }
    @Override protected void onDestroy() { request.cancel(); super.onDestroy(); }
}
