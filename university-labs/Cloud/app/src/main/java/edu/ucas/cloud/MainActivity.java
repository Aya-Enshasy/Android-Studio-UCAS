package edu.ucas.cloud;
import android.widget.*;
import android.os.Bundle;
import android.app.Activity;

import com.google.firebase.*;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.Collections;
public class MainActivity extends Activity {
    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        TextView status = findViewById(R.id.status);
        // Use an explicitly configured test project only, with the local Firebase Emulator Suite.
        String project = getString(R.string.test_project);
        if (!project.startsWith("demo-")) {
            status.setText("Configure a demo- project in res/values/test.xml first");
            findViewById(R.id.login).setEnabled(false);
            return;
        }
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this,new FirebaseOptions.Builder()
                .setProjectId(project).setApplicationId(getString(R.string.test_app))
                .setApiKey(getString(R.string.test_key)).build());
            FirebaseAuth.getInstance().useEmulator("10.0.2.2",9099);
            FirebaseFirestore.getInstance().useEmulator("10.0.2.2",8080);
        }
        findViewById(R.id.login).setOnClickListener(v -> {
            status.setText("Connecting to local emulators…");
            FirebaseAuth.getInstance().signInAnonymously().addOnSuccessListener(result ->
                FirebaseFirestore.getInstance().collection("students").document(result.getUser().getUid())
                    .set(Collections.singletonMap("course","Android"))
                    .addOnSuccessListener(done -> status.setText("Record saved"))
                    .addOnFailureListener(e -> status.setText(e.getMessage())))
                    .addOnFailureListener(e -> status.setText(e.getMessage()));
        });
    }
}
