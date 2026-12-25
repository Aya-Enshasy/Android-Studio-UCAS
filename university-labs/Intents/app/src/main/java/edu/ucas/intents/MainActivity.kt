package edu.ucas.intents

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.*

class MainActivity : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContentView(R.layout.activity_main)
        findViewById<Button>(R.id.send).setOnClickListener {
            val text = findViewById<EditText>(R.id.message).text.toString()
            startActivity(Intent(this, Details::class.java).putExtra("message", text))
        }
    }
}
class Details : Activity() {
    override fun onCreate(state: Bundle?) {
        super.onCreate(state)
        setContentView(TextView(this).apply {
            text = intent.getStringExtra("message")
            gravity = android.view.Gravity.CENTER
        })
    }
}
