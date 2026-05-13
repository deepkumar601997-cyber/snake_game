package com.example.simple_apps

import android.os.Bundle
import androidx.activity.ComponentActivity

class MainActivity : ComponentActivity() {

    private lateinit var snakeView: SnakeView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        snakeView = SnakeView(this)
        setContentView(snakeView)
    }

    override fun onResume() {
        super.onResume()
        snakeView.resume()
    }

    override fun onPause() {
        super.onPause()
        snakeView.pause()
    }
}