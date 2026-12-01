package com.example.studentexam44858

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.util.UUID

class MainActivity : AppCompatActivity() {

    private lateinit var edDishName: EditText
    private lateinit var edDishDescription: EditText
    private lateinit var edDishPrice: EditText
    private lateinit var tvValidationError: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        edDishName = findViewById(R.id.edDishName)
        edDishDescription = findViewById(R.id.edDishDescription)
        edDishPrice = findViewById(R.id.edDishPrice)
        tvValidationError = findViewById(R.id.tvValidationError)

        for (input in listOf(edDishName, edDishDescription, edDishPrice)) {
            input.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
                override fun afterTextChanged(s: Editable?) {
                    if (!DishValidator.isMissing(s?.toString().orEmpty())) {
                        input.error = null
                    }
                    tvValidationError.text = ""
                }
            })
        }

        findViewById<Button>(R.id.btnSubmit).setOnClickListener {
            submitDish()
        }
    }

    // Câu 2a: Kiểm tra nhập đầy đủ và kiểm tra Giá là số trước khi gửi sang Cửa sổ 02
    private fun submitDish() {
        val rawName = edDishName.text.toString()
        val rawDescription = edDishDescription.text.toString()
        val rawPrice = edDishPrice.text.toString()

        var hasMissing = false
        var firstInvalid: View? = null

        for (input in listOf(edDishName, edDishDescription, edDishPrice)) {
            if (DishValidator.isMissing(input.text.toString())) {
                input.error = getString(R.string.error_required_field)
                hasMissing = true
                if (firstInvalid == null) firstInvalid = input
            } else {
                input.error = null
            }
        }

        if (hasMissing) {
            tvValidationError.text = getString(R.string.error_required_summary)
            firstInvalid?.requestFocus()
            return
        }

        if (!DishValidator.isValidPrice(rawPrice)) {
            edDishPrice.error = getString(R.string.error_price_field)
            tvValidationError.text = getString(R.string.error_price_summary)
            edDishPrice.requestFocus()
            return
        }

        tvValidationError.text = ""
        val cleanName = rawName.trim()
        val cleanDescription = rawDescription.trim()
        val normalizedPrice = DishValidator.normalizeDigits(rawPrice)

        val intent = Intent(this, DishListActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            putExtra(DishListActivity.EXTRA_SUBMISSION_ID, UUID.randomUUID().toString())
            putExtra(DishListActivity.EXTRA_DISH_NAME, cleanName)
            putExtra(DishListActivity.EXTRA_DISH_DESCRIPTION, cleanDescription)
            putExtra(DishListActivity.EXTRA_DISH_PRICE, normalizedPrice)
        }

        edDishName.text.clear()
        edDishDescription.text.clear()
        edDishPrice.text.clear()
        startActivity(intent)
    }
}
