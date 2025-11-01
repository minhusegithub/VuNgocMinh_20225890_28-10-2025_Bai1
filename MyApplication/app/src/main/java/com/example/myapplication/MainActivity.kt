package com.example.myapplication
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import java.text.DecimalFormat

class MainActivity : AppCompatActivity() {

    private lateinit var tvResult: TextView //
    // Thay đổi kiểu dữ liệu sang Double để xử lý số thập phân
    private var operand1: Double? = null // lưu số đầu tiên của phép toán
    private var pendingOperation = "=" //Lưu phép toán đang chờ thực hiện
    private var isNewNumber = true // Một biến cờ (flag) để xác định xem người dùng có đang bắt đầu nhập một số mới hay không (sau khi nhấn một phép toán hoặc dấu bằng).

    // Hàm để gán listener cho tất cả các nút
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvResult = findViewById(R.id.tvResult)

        // Gán listener cho các nút số 0 -> 9
        val numberButtons = listOf<Button>(
            findViewById(R.id.btn0), findViewById(R.id.btn1), findViewById(R.id.btn2),
            findViewById(R.id.btn3), findViewById(R.id.btn4), findViewById(R.id.btn5),
            findViewById(R.id.btn6), findViewById(R.id.btn7), findViewById(R.id.btn8),
            findViewById(R.id.btn9)
        )
        for (button in numberButtons) {
            button.setOnClickListener { onNumberClicked(it) }
        }

        // Gán listener cho các nút phép toán
        val operatorButtons = listOf<Button>(
            findViewById(R.id.btnAdd), findViewById(R.id.btnSubtract),
            findViewById(R.id.btnMultiply), findViewById(R.id.btnDivide)
        )
        for (button in operatorButtons) {
            button.setOnClickListener { onOperatorClicked(it) }
        }

        // Gán listener cho các nút còn lại
        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClicked() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearClicked() }
        findViewById<Button>(R.id.btnCE).setOnClickListener { onClearEntryClicked() }
        findViewById<Button>(R.id.btnBackspace).setOnClickListener { onBackspaceClicked() }

        //  Gán listener cho nút thập phân và đổi dấu
        findViewById<Button>(R.id.btnDecimal).setOnClickListener { onDecimalClicked() }
        findViewById<Button>(R.id.btnToggleSign).setOnClickListener { onToggleSignClicked() }
    }

    // Hàm xử lí khi click vào nút số
    private fun onNumberClicked(view: View) {
        val button = view as Button
        val numberString = button.text.toString()

        if (tvResult.text.toString() == "0" || isNewNumber) {
            tvResult.text = numberString
            isNewNumber = false
        } else {
            tvResult.append(numberString)
        }
    }

    // Xử lí khi bấm toán tử
    private fun onOperatorClicked(view: View) {
        val button = view as Button
        // Chuyển sang toDoubleOrNull()
        val currentNumber = tvResult.text.toString().toDoubleOrNull() ?: return

        if (operand1 != null && !isNewNumber) {
            performOperation(currentNumber)
        } else {
            operand1 = currentNumber
        }

        pendingOperation = button.text.toString()
        isNewNumber = true
    }

    // Xử lí khi bấm dấu "="
    private fun onEqualsClicked() {
        val currentNumber = tvResult.text.toString().toDoubleOrNull()
        if (currentNumber != null && operand1 != null) {
            performOperation(currentNumber)
            pendingOperation = "="
        }
    }

    //     Hàm thực hiện phép tính dựa
    //     trên operand1, pendingOperation, và
    //     số hiện tại.
    private fun performOperation(currentNumber: Double) {
        val op1 = operand1 ?: return

        val result = when (pendingOperation) {
            "+" -> op1 + currentNumber
            "-" -> op1 - currentNumber
            "x" -> op1 * currentNumber
            "/" -> {
                if (currentNumber == 0.0) {
                    Toast.makeText(this, "Không thể chia cho 0", Toast.LENGTH_SHORT).show()
                    onClearClicked()
                    return
                }
                op1 / currentNumber
            }
            else -> return
        }

        // Sử dụng DecimalFormat để hiển thị kết quả đẹp hơn
        // Bỏ ".0" nếu là số nguyên
        val df = DecimalFormat("#.##########")
        tvResult.text = df.format(result)
        operand1 = result
        isNewNumber = true
    }

    // Hàm xử lí khi bấm nút "C"
    private fun onClearClicked() {
        operand1 = null
        pendingOperation = "="
        tvResult.text = "0"
        isNewNumber = true
    }

    // Hàm xử lí khi bấm nút "CE"
    private fun onClearEntryClicked() {
        tvResult.text = "0"
        isNewNumber = true
    }

    // Xóa ký tự cuối cùng của chuỗi số trên màn hình.
    private fun onBackspaceClicked() {
        val currentText = tvResult.text.toString()
        if (currentText.length > 1) {
            tvResult.text = currentText.dropLast(1)
        } else if (currentText.length == 1 && currentText != "0") {
            tvResult.text = "0"
        }
    }

    //  Hàm xử lý nút thập phân
    private fun onDecimalClicked() {
        if (isNewNumber) {
            tvResult.text = "0."
            isNewNumber = false
        } else if (!tvResult.text.contains(".")) {
            tvResult.append(".")
        }
    }

    // Hàm xử lý nút đổi dấu
    private fun onToggleSignClicked() {
        val currentValue = tvResult.text.toString().toDoubleOrNull()
        if (currentValue != null && currentValue != 0.0) {
            val toggledValue = currentValue * -1
            val df = DecimalFormat("#.##########")
            tvResult.text = df.format(toggledValue)
        }
    }
}