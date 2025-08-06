package com.example.todolist;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class TodoDatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "todolist.db";
    private static final int DATABASE_VERSION = 1;

    // Table name and column names
    private static final String TABLE_TODOS = "todos";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_TITLE = "title";
    private static final String COLUMN_COMPLETED = "completed";

    // Create table SQL query
    private static final String CREATE_TABLE_TODOS = 
        "CREATE TABLE " + TABLE_TODOS + "(" +
        COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT," +
        COLUMN_TITLE + " TEXT NOT NULL," +
        COLUMN_COMPLETED + " INTEGER DEFAULT 0" +
        ")";

    public TodoDatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_TODOS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODOS);
        onCreate(db);
    }

    // Add a new todo
    public long addTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TITLE, todo.getTitle());
        values.put(COLUMN_COMPLETED, todo.isCompleted() ? 1 : 0);
        
        long id = db.insert(TABLE_TODOS, null, values);
        db.close();
        
        return id;
    }

    // Get all todos
    public ArrayList<TodoItem> getAllTodos() {
        ArrayList<TodoItem> todoList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_TODOS + " ORDER BY " + COLUMN_ID + " DESC";
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TITLE));
                boolean completed = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_COMPLETED)) == 1;
                
                TodoItem todo = new TodoItem(title, completed);
                todo.setId(id);
                todoList.add(todo);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        
        return todoList;
    }

    // Update a todo
    public int updateTodo(TodoItem todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_TITLE, todo.getTitle());
        values.put(COLUMN_COMPLETED, todo.isCompleted() ? 1 : 0);
        
        int rowsAffected = db.update(TABLE_TODOS, values, 
            COLUMN_ID + " = ?", new String[]{String.valueOf(todo.getId())});
        
        db.close();
        
        return rowsAffected;
    }

    // Delete a todo
    public void deleteTodo(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TODOS, COLUMN_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    // Get todo count
    public int getTodoCount() {
        String countQuery = "SELECT * FROM " + TABLE_TODOS;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(countQuery, null);
        int count = cursor.getCount();
        cursor.close();
        db.close();
        return count;
    }

    // Delete all todos
    public void deleteAllTodos() {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TODOS, null, null);
        db.close();
    }
}
