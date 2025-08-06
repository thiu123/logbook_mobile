package com.example.todolist;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private ListView listViewTodos;
    private TodoAdapter adapter;
    private ArrayList<TodoItem> todoList;
    private EditText editTextTodo;
    private Button buttonAdd;
    private TodoDatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        initDatabase();
        setupListView();
        loadTodosFromDatabase();
        setupClickListeners();
    }

    private void initViews() {
        listViewTodos = findViewById(R.id.listViewTodos);
        editTextTodo = findViewById(R.id.editTextTodo);
        buttonAdd = findViewById(R.id.buttonAdd);
    }

    private void initDatabase() {
        dbHelper = new TodoDatabaseHelper(this);
    }

    private void setupListView() {
        todoList = new ArrayList<>();
        adapter = new TodoAdapter(this, todoList);
        listViewTodos.setAdapter(adapter);
    }

    private void loadTodosFromDatabase() {
        todoList.clear();
        todoList.addAll(dbHelper.getAllTodos());
        
        // If database is empty, add some sample data
        if (todoList.isEmpty()) {
            loadSampleData();
        } else {
            adapter.notifyDataSetChanged();
        }
    }

    private void loadSampleData() {
        // Add sample data to database
        dbHelper.addTodo(new TodoItem("Buy groceries for dinner", false));
        dbHelper.addTodo(new TodoItem("Complete project presentation", false));
        dbHelper.addTodo(new TodoItem("Call dentist for appointment", false));
        dbHelper.addTodo(new TodoItem("Read 20 pages of book", true));
        dbHelper.addTodo(new TodoItem("Exercise for 30 minutes", false));
        dbHelper.addTodo(new TodoItem("Organize desk workspace", true));
        dbHelper.addTodo(new TodoItem("Plan weekend activities", false));

        // Reload from database to get the IDs
        loadTodosFromDatabase();
    }

    private void setupClickListeners() {
        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addTodo();
            }
        });

        listViewTodos.setOnItemClickListener((parent, view, position, id) -> {
            toggleTodoStatus(position);
        });
    }

    private void addTodo() {
        String todoText = editTextTodo.getText().toString().trim();

        if (todoText.isEmpty()) {
            Toast.makeText(this, "Please enter a todo item", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add to database
        TodoItem newTodo = new TodoItem(todoText, false);
        long id = dbHelper.addTodo(newTodo);
        
        if (id != -1) {
            newTodo.setId((int) id);
            todoList.add(0, newTodo);
            adapter.notifyDataSetChanged();
            editTextTodo.setText("");
            Toast.makeText(this, "Todo added successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to add todo", Toast.LENGTH_SHORT).show();
        }
    }

    private void toggleTodoStatus(int position) {
        TodoItem todo = todoList.get(position);
        todo.setCompleted(!todo.isCompleted());
        
        // Update in database
        dbHelper.updateTodo(todo);
        adapter.notifyDataSetChanged();

        String message = todo.isCompleted() ? "Todo completed!" : "Todo marked as pending";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    public void deleteTodo(int position) {
        TodoItem todo = todoList.get(position);
        
        // Delete from database
        dbHelper.deleteTodo(todo.getId());
        
        // Remove from list
        todoList.remove(position);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Todo deleted", Toast.LENGTH_SHORT).show();
    }
}