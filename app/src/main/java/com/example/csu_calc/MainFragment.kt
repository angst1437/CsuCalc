package com.example.csu_calc

import android.annotation.SuppressLint
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.csu_calc.databinding.FragmentMainBinding
import java.util.ArrayDeque


class MainFragment : Fragment(R.layout.fragment_main) {

    private var _binding: FragmentMainBinding? = null
    private val binding get() = _binding!!

    private var resultDisplayed = false

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        _binding = FragmentMainBinding.bind(view)


        val result = binding.result
        val buttonIds = listOf(
            binding.btn0, binding.btn1, binding.btn2, binding.btn3, binding.btn4,
            binding.btn5, binding.btn6, binding.btn7, binding.btn8, binding.btn9,
            binding.btnPlus, binding.btnMinus, binding.btnDivide, binding.btnMultiply,
            binding.btnPoint
        )

        buttonIds.forEach { button ->
            button.setOnClickListener {
                val buttonVal = button.tag.toString()

                onCalcButtonClicked(buttonVal, result)
            }
        }

        val commandIds = listOf(
            binding.btnClean,
            binding.btnBack,
            binding.btnEqual
        )

        commandIds.forEach { button ->
            button.setOnClickListener {
                when (button) {
                    binding.btnEqual -> onEqualButtonClicked(result)
                    binding.btnClean -> result.text = "0"
                    binding.btnBack -> {
                        if (result.text.length != 1) result.text = result.text.dropLast(1)
                        else result.text = "0"
                        }
                    }

                }
            }
        }

    @SuppressLint("SetTextI18n")
    private fun onCalcButtonClicked(buttonVal: String, textView: TextView) {
        val currentText = textView.text.toString()

        if (resultDisplayed && buttonVal !in arrayOf("+", "-", "/", "*", ".")) {
            textView.text = buttonVal
            resultDisplayed = false
            return
        }
        if (resultDisplayed && buttonVal in listOf("+", "-", "/", "*")) {
            resultDisplayed = false
        }
        if (resultDisplayed && buttonVal == ".") {
            textView.text = "0."
            resultDisplayed = false
            return
        }
        if (currentText == "0" && buttonVal !in listOf("+", "-", "*", "/", ".")) {
            textView.text = buttonVal
        } else if (currentText == "0" && buttonVal == ".") {
            textView.text = "0."
        } else if (buttonVal == "." && "." in currentText) doNothing()
        else {
            textView.text = currentText + buttonVal
        }
    }

    @SuppressLint("SetTextI18n")
    private fun onEqualButtonClicked(textView: TextView) {
        val input = textView.text.toString().trim()
        if (input.isEmpty()) return

        val nums = ArrayDeque<Double>()
        val ops = ArrayDeque<String>()
        val regex = Regex("(?<=[-+*/])|(?=[-+*/])")
        val tokens = regex.split(input)

        try {
            for (token in tokens) {
                when {
                    token in listOf("+", "-", "*", "/") -> {
                        while (ops.isNotEmpty() && getPrecedence(ops.peek()) >= getPrecedence(token)) {
                            evaluateTop(nums, ops)
                        }
                        ops.push(token)
                    }
                    token.isNotEmpty() -> {
                        nums.push(token.toDouble())
                    }
                }
            }

            while (ops.isNotEmpty()) {
                evaluateTop(nums, ops)
            }

            if (nums.size == 1) {
                textView.text = nums.pop().toString()
                resultDisplayed = true
            } else {
                textView.text = "Error"
            }
        } catch (e: Exception) {
            textView.text = "Error"
        }
    }



    private fun evaluateTop(nums: ArrayDeque<Double>, ops: ArrayDeque<String>) {
        if (nums.size < 2) return
        val right = nums.pop()
        val left = nums.pop()
        val result = when (val op = ops.pop()) {
            "+" -> left + right
            "-" -> left - right
            "*" -> left * right
            "/" -> if (right != 0.0) left / right else throw ArithmeticException()
            else -> throw IllegalArgumentException("Unknown operator: $op")
        }
        nums.push(result)
    }

    private fun getPrecedence(op: String): Int = when (op) {
        "*", "/" -> 2
        "+", "-" -> 1
        else -> 0
    }
}


private fun doNothing() {
    return
}
