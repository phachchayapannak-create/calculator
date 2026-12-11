package com.example.myapplication

import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {
    private lateinit var display: TextView // แสดงผลตัวเลขบนหน้าจอ
    private var current = "" // ค่าที่กำลังพิมพ์อยู่
    private var operator = "" // เอาไว้เก็บเครื่องหมายที่ทำการเลือกแล้ว + - * / %
    private var firstNumber = 0.0 // เก็บตัวเลข ตัวที่ 1
    private var secondNumber = 0.0 // เก็บตัวเลข ตัวที่ 2
    private var result = 0.0 // เก็บค่าคำตอบ
    private var isNewOperation = true // เอาไว้เช็กในการเริ่มการคำนวนใหม่

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // เชื่อมโยงตัวแปร display เข้ากับ Layout
        display = findViewById(R.id.txtDisplay)

        // กลุ่มปุ่มตัวเลข
        val numberButtons = listOf(
            R.id.btn0, R.id.btn1, R.id.btn2, R.id.btn3, R.id.btn4,
            R.id.btn5, R.id.btn6, R.id.btn7, R.id.btn8, R.id.btn9
        )

        // กำหนดอีเวนต์ให้กับปุ่มทุกปุ่ม โดยใช้ loop
        for (id in numberButtons) {
            findViewById<Button>(id).setOnClickListener {
                numberClicked((it as Button).text.toString())
            }
        }

        // เชื่อมโยงปุ่มเครื่องหมายพื้นฐาน
        findViewById<Button>(R.id.btnPlus).setOnClickListener { operatorClicked("+") }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { operatorClicked("-") }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { operatorClicked("*") }
        findViewById<Button>(R.id.btnDiv).setOnClickListener { operatorClicked("/") }
        findViewById<Button>(R.id.btnMod).setOnClickListener { operatorClicked("%") }

        // เชื่อมโยงปุ่มพิเศษ
        findViewById<Button>(R.id.btnEqual).setOnClickListener { calculateResult() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { clearAll() }
        findViewById<Button>(R.id.btnDot).setOnClickListener { addDot() }
        findViewById<Button>(R.id.btnSign).setOnClickListener { toggleSign() }
        findViewById<Button>(R.id.btnDel).setOnClickListener { deleteLast() }
    }

    // เมื่อกดปุ่มตัวเลข
    private fun numberClicked(value: String) {
        if (isNewOperation) {
            current = ""
            display.text = ""
            isNewOperation = false
        }
        current += value
        display.text = current
    }

    // เมื่อกดปุ่มเครื่องหมาย (+ - * / %)
    private fun operatorClicked(op: String) {
        firstNumber = current.toDoubleOrNull() ?: 0.0
        operator = op
        isNewOperation = true
    }

    // คำนวณผลลัพธ์
    private fun calculateResult() {
        if (operator.isEmpty()) return
        secondNumber = current.toDoubleOrNull() ?: 0.0
        result = when (operator) {
            "+" -> firstNumber + secondNumber
            "-" -> firstNumber - secondNumber
            "*" -> firstNumber * secondNumber
            "/" -> if (secondNumber != 0.0) firstNumber / secondNumber else Double.NaN
            "%" -> firstNumber % secondNumber
            else -> 0.0
        }

        val resultString = if (result.isNaN()) {
            "Error"
        } else if (result % 1.0 == 0.0 && result <= Long.MAX_VALUE && result >= Long.MIN_VALUE) {
            result.toLong().toString()
        } else {
            result.toString()
        }

        display.text = resultString
        current = resultString
        operator = ""
        isNewOperation = true
    }

    // ล้างค่าทั้งหมด (AC)
    private fun clearAll() {
        current = ""
        firstNumber = 0.0
        secondNumber = 0.0
        result = 0.0
        operator = ""
        isNewOperation = true
        display.text = "0"
    }

    // เพิ่มจุดทศนิยม (.)
    private fun addDot() {
        if (isNewOperation) {
            current = "0"
            isNewOperation = false
        }
        if (!current.contains(".")) {
            current += "."
            display.text = current
        }
    }

    // สลับเครื่องหมายบวก/ลบ (+/-)
    private fun toggleSign() {
        if (current.isNotEmpty() && current != "0") {
            current = if (current.startsWith("-")) {
                current.substring(1)
            } else {
                "-$current"
            }
            display.text = current
        }
    }

    // ลบตัวเลขอักขระสุดท้าย (DEL)
    private fun deleteLast() {
        if (current.isNotEmpty()) {
            current = current.dropLast(1)
            display.text = if (current.isEmpty()) "0" else current
        }
    }
}
