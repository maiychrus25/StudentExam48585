package com.example.studentexam44858

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class DishListActivity : AppCompatActivity() {

    private lateinit var database: DishDatabase
    private lateinit var rvDishes: RecyclerView
    private lateinit var dishAdapter: DishAdapter
    private val handledSubmissionIds = linkedSetOf<String>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dish_list)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        savedInstanceState?.getStringArrayList(STATE_HANDLED_SUBMISSION_IDS)?.let {
            handledSubmissionIds.addAll(it)
        }

        database = DishDatabase(this)
        rvDishes = findViewById(R.id.rvDishes)
        dishAdapter = DishAdapter { dish ->
            Toast.makeText(
                this,
                getString(R.string.added_to_cart_format, dish.name),
                Toast.LENGTH_SHORT
            ).show()
        }
        rvDishes.layoutManager = LinearLayoutManager(this)
        rvDishes.adapter = dishAdapter

        if (savedInstanceState == null) {
            handleIncomingIntent(intent)
        } else {
            dishAdapter.submitList(database.getAllDishes())
        }

        // Câu 2b: Quay lại Cửa sổ 01 mà KHÔNG HỦY Cửa sổ 02 (không gọi finish())
        findViewById<Button>(R.id.btnBack).setOnClickListener {
            val backIntent = Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            }
            startActivity(backIntent)
        }
    }

    // Khi Cửa sổ 02 đang nằm chờ dưới Back Stack nhận món ăn mới từ Cửa sổ 01
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putStringArrayList(STATE_HANDLED_SUBMISSION_IDS, ArrayList(handledSubmissionIds))
    }

    override fun onDestroy() {
        database.close()
        super.onDestroy()
    }

    // Câu 3c: Lưu thông tin Món ăn nhận từ Cửa sổ 01 vào SQLite và hiển thị trong danh sách
    private fun handleIncomingIntent(incomingIntent: Intent) {
        val submissionId = incomingIntent.getStringExtra(EXTRA_SUBMISSION_ID).orEmpty()
        val name = incomingIntent.getStringExtra(EXTRA_DISH_NAME).orEmpty()
        val description = incomingIntent.getStringExtra(EXTRA_DISH_DESCRIPTION).orEmpty()
        val price = incomingIntent.getStringExtra(EXTRA_DISH_PRICE).orEmpty()

        var insertedNewDish = false
        if (submissionId.isNotEmpty() &&
            handledSubmissionIds.add(submissionId) &&
            name.isNotBlank() &&
            DishValidator.isValidPrice(price)
        ) {
            database.insertDish(
                Dish(
                    name = name,
                    description = description,
                    price = price,
                    imageResId = R.drawable.ic_cupcake
                )
            )
            insertedNewDish = true
        }

        val allDishes = database.getAllDishes()
        dishAdapter.submitList(allDishes) {
            if (insertedNewDish && allDishes.isNotEmpty()) {
                rvDishes.scrollToPosition(allDishes.size - 1)
            }
        }
    }

    companion object {
        const val EXTRA_SUBMISSION_ID = "extra_submission_id"
        const val EXTRA_DISH_NAME = "extra_dish_name"
        const val EXTRA_DISH_DESCRIPTION = "extra_dish_description"
        const val EXTRA_DISH_PRICE = "extra_dish_price"
        private const val STATE_HANDLED_SUBMISSION_IDS = "state_handled_submission_ids"
    }
}
