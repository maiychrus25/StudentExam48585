package com.example.studentexam44858

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

// Câu 3a: Cơ sở dữ liệu SQLite lưu thông tin về Món ăn.
class DishDatabase(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        val sql = """
            CREATE TABLE $TABLE_DISHES (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                price TEXT NOT NULL,
                image_res_id INTEGER NOT NULL
            )
        """.trimIndent()
        db.execSQL(sql)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_DISHES")
        onCreate(db)
    }

    fun insertDish(dish: Dish): Long {
        val values = ContentValues().apply {
            put("name", dish.name)
            put("description", dish.description)
            put("price", dish.price)
            put("image_res_id", dish.imageResId)
        }
        return writableDatabase.insert(TABLE_DISHES, null, values)
    }

    fun getAllDishes(): List<Dish> {
        val result = mutableListOf<Dish>()
        readableDatabase.rawQuery("SELECT * FROM $TABLE_DISHES ORDER BY id ASC", null).use { cursor ->
            while (cursor.moveToNext()) {
                result.add(
                    Dish(
                        id = cursor.getInt(0),
                        name = cursor.getString(1),
                        description = cursor.getString(2),
                        price = cursor.getString(3),
                        imageResId = cursor.getInt(4)
                    )
                )
            }
        }
        return result
    }

    companion object {
        const val DATABASE_NAME = "dish_catalog.db"
        private const val DATABASE_VERSION = 1
        private const val TABLE_DISHES = "dishes"
    }
}
