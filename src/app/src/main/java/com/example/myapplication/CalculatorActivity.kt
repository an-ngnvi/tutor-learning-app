package com.example.myapplication

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView

class CalculatorActivity : BaseActivity() {

    private lateinit var tvResult: TextView
    private var currentInput = ""
    private var currentOperator = ""
    private var operand1: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_calculator)

        tvResult = findViewById(R.id.tv_result)

        // Set listeners for all buttons in the GridLayout
        val gridLayout = findViewById<android.widget.GridLayout>(R.id.calculator_grid) // You need to add an id to your GridLayout
        for (i in 0 until gridLayout.childCount) {
            val button = gridLayout.getChildAt(i) as Button
            button.setOnClickListener {
                onButtonClick(it)
            }
        }
    }

    private fun onButtonClick(view: View) {
        val button = view as Button
        val buttonText = button.text.toString()

        when (buttonText) {
            in "0".."9", "." -> appendNumber(buttonText)
            in "+", "-", "×", "÷" -> setOperator(buttonText)
            "=" -> calculateResult()
            "AC" -> clearAll()
            "+/-" -> toggleSign()
            "%" -> applyPercentage()
        }
    }

    private fun appendNumber(number: String) {
        // Prevent multiple decimals
        if (number == "." && currentInput.contains(".")) return
        currentInput += number
        updateDisplay()
    }

    private fun setOperator(operator: String) {
        if (currentInput.isNotEmpty()) {
            operand1 = currentInput.toDouble()
            currentInput = ""
        }
        currentOperator = operator
    }

    private fun calculateResult() {
        if (currentInput.isNotEmpty() && currentOperator.isNotEmpty()) {
            val operand2 = currentInput.toDouble()
            var result = 0.0

            when (currentOperator) {
                "+" -> result = operand1 + operand2
                "-" -> result = operand1 - operand2
                "×" -> result = operand1 * operand2
                "÷" -> {
                    if (operand2 == 0.0) {
                        tvResult.text = "Error"
                        return
                    }
                    result = operand1 / operand2
                }
            }
            // Format to show integer if possible
            if (result == result.toLong().toDouble()) {
                currentInput = result.toLong().toString()
            } else {
                currentInput = result.toString()
            }
            currentOperator = ""
            updateDisplay()
        }
    }

    private fun clearAll() {
        currentInput = ""
        currentOperator = ""
        operand1 = 0.0
        tvResult.text = "0"
    }

    private fun toggleSign() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDouble()
            currentInput = (-value).toString()
            if (currentInput.endsWith(".0")) {
                currentInput = currentInput.substring(0, currentInput.length - 2)
            }
            updateDisplay()
        }
    }

    private fun applyPercentage() {
        if (currentInput.isNotEmpty()) {
            val value = currentInput.toDouble() / 100
            currentInput = value.toString()
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        if (currentInput.isEmpty()) {
            tvResult.text = "0"
        } else {
            tvResult.text = currentInput
        }
    }
}
