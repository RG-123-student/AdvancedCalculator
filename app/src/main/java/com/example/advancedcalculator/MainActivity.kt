package com.example.advancedcalculator

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import java.util.*
import kotlin.math.*

class MainActivity : AppCompatActivity() {

    private var firstValue: Double = 0.0
    private var currentOperator: String? = null
    private var isNewOp = true // Tracks if the next digit should clear the screen

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tvDisplay = findViewById<TextView>(R.id.tvDisplay)

        // Mapping digit buttons
        val digitButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9, R.id.btnDot
        )

        for (id in digitButtons) {
            findViewById<Button>(id).setOnClickListener { view ->
                val button = view as Button
                if (isNewOp) {
                    tvDisplay.text = ""
                    isNewOp = false
                }
                val currentText = tvDisplay.text.toString()
                // Prevent multiple dots
                if (button.text == "." && currentText.contains(".")) return@setOnClickListener
                tvDisplay.append(button.text)
            }
        }

        // Standard Operators
        val opButtons = mapOf(
            R.id.btnAdd to "+",
            R.id.btnSub to "-",
            R.id.btnMul to "×",
            R.id.btnDiv to "÷"
        )

        for ((id, op) in opButtons) {
            findViewById<Button>(id).setOnClickListener {
                firstValue = tvDisplay.text.toString().toDoubleOrNull() ?: 0.0
                currentOperator = op
                isNewOp = true
            }
        }

        // Equals Logic
        findViewById<Button>(R.id.btnEqual).setOnClickListener {
            val secondValue = tvDisplay.text.toString().toDoubleOrNull() ?: 0.0
            val result = when (currentOperator) {
                "+" -> firstValue + secondValue
                "-" -> firstValue - secondValue
                "×" -> firstValue * secondValue
                "÷" -> if (secondValue != 0.0) firstValue / secondValue else Double.NaN
                else -> secondValue
            }
            tvDisplay.text = formatResult(result)
            isNewOp = true
        }

        // Clear
        findViewById<Button>(R.id.btnC).setOnClickListener {
            tvDisplay.text = "0"
            firstValue = 0.0
            currentOperator = null
            isNewOp = true
        }

        // Scientific Functions
        findViewById<Button>(R.id.btnSin).setOnClickListener {
            applyScientific(tvDisplay) { sin(Math.toRadians(it)) }
        }

        findViewById<Button>(R.id.btnCos).setOnClickListener {
            applyScientific(tvDisplay) { cos(Math.toRadians(it)) }
        }

        findViewById<Button>(R.id.btnTan).setOnClickListener {
            applyScientific(tvDisplay) { tan(Math.toRadians(it)) }
        }

        findViewById<Button>(R.id.btnLog).setOnClickListener {
            applyScientific(tvDisplay) { log10(it) }
        }

        findViewById<Button>(R.id.btnSqrt).setOnClickListener {
            applyScientific(tvDisplay) { if (it >= 0) sqrt(it) else Double.NaN }
        }
    }

    private fun applyScientific(display: TextView, operation: (Double) -> Double) {
        val input = display.text.toString().toDoubleOrNull() ?: 0.0
        val result = operation(input)
        display.text = formatResult(result)
        isNewOp = true
    }

    private fun formatResult(result: Double): String {
        return if (result.isNaN()) {
            "Error"
        } else if (result == result.toLong().toDouble()) {
            result.toLong().toString() // Remove .0 for whole numbers
        } else {
            "%.4f".format(Locale.ENGLISH, result).trimEnd('0').trimEnd('.')
        }
    }
}