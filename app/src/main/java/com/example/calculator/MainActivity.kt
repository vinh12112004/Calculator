package com.example.calculator

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.calculator.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    private var currentOperand: String = "0"
    private var previousOperand: Long? = null
    private var pendingOp: Char? = null
    private var isTyping: Boolean? = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        updateDisplay()

        val numButtons = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3,
            binding.btn4, binding.btn5, binding.btn6, binding.btn7,
            binding.btn8, binding.btn9
        )
        numButtons.forEachIndexed { i, btn ->
            btn.setOnClickListener { onDigitPressed(i) }
        }

        binding.btnAdd.setOnClickListener { onOperatorPressed('+') }
        binding.btnSubtract.setOnClickListener { onOperatorPressed('-') }
        binding.btnMultiply.setOnClickListener { onOperatorPressed('x') }
        binding.btnDivide.setOnClickListener { onOperatorPressed('/') }

        binding.btnEquals.setOnClickListener { onEqualsPressed() }

        binding.btnBS.setOnClickListener { onBackspacePressed() }
        binding.btnCE.setOnClickListener { onClearEntryPressed() }
        binding.btnC.setOnClickListener { onClearAllPressed() }
        binding.btnPlusMinus.setOnClickListener { onPlusMinusPressed() }

        binding.btnDecimal.setOnClickListener {
            Toast.makeText(this, "Chỉ hỗ trợ số nguyên", Toast.LENGTH_SHORT).show()
        }

    }

    private fun updateDisplay() {
        binding.tvDisplay.text = currentOperand
    }

    private fun onDigitPressed(digit: Int) {
        if (currentOperand == "0") {
            currentOperand = digit.toString()
        } else if (currentOperand == "-0") {
            currentOperand = "-" + digit.toString()
        } else {
            currentOperand += digit.toString()
        }
        updateDisplay()
        isTyping = true
    }

    private fun onOperatorPressed(op: Char) {
        if (previousOperand != null && pendingOp != null) {
            val ok = computePending()
            if (!ok) return
        } else {
            previousOperand = currentOperand.toLongOrNull() ?: 0L
        }
        pendingOp = op
        currentOperand = "0"
    }
    private fun computePending(): Boolean {
        isTyping = false
        val a = previousOperand ?: return false
        val b = currentOperand.toLongOrNull() ?: 0L
        val result: Long = try {
            when (pendingOp) {
                '+' -> a + b
                '-' -> a - b
                'x' -> a * b
                '/' -> {
                    if (b == 0L) {
                        showError("Error: can't divide 0")
                        resetAll()
                        return false
                    } else {
                        a / b
                    }
                }
                else -> b
            }
        } catch (e: Exception) {
            showError("Math Error")
            resetAll()
            return false
        }
        currentOperand = result.toString()
        previousOperand = result
        updateDisplay()
        return true
    }
    private fun onEqualsPressed() {
        if (pendingOp == null || previousOperand == null) {
            return
        }
        computePending()
        pendingOp = null
        previousOperand = null
    }
    private fun onBackspacePressed() {
        if (isTyping==false) return
        if (currentOperand.length <= 1 || (currentOperand.startsWith("-") && currentOperand.length == 2)) {
            currentOperand = "0"
        } else {
            currentOperand = currentOperand.dropLast(1)

        }
        updateDisplay()
    }

    private fun onClearEntryPressed() {
        currentOperand = "0"
        updateDisplay()
    }

    private fun onClearAllPressed() {
        resetAll()
        updateDisplay()
    }

    private fun onPlusMinusPressed() {
        if (currentOperand == "0") return
        if (currentOperand.startsWith("-")) {
            currentOperand = currentOperand.removePrefix("-")
        } else {
            currentOperand = "-" + currentOperand
        }
        updateDisplay()
    }

    private fun resetAll() {
        currentOperand = "0"
        previousOperand = null
        pendingOp = null
    }

    private fun showError(msg: String) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
        binding.tvDisplay.text = "Error"
    }
}