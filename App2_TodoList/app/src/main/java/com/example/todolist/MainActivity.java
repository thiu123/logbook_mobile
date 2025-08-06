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

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        initViews();
        setupListView();
        loadSampleData();
        setupClickListeners();
    }

    private void initViews() {
        listViewTodos = findViewById(R.id.listViewTodos);
        editTextTodo = findViewById(R.id.editTextTodo);
        buttonAdd = findViewById(R.id.buttonAdd);
    }

    private void setupListView() {
        todoList = new ArrayList<>();
        adapter = new TodoAdapter(this, todoList);
        listViewTodos.setAdapter(adapter);
    }

    private void loadSampleData() {
        todoList.add(new TodoItem("Buy groceries for dinner", false));
        todoList.add(new TodoItem("Complete project presentation", false));
        todoList.add(new TodoItem("Call dentist for appointment", false));
        todoList.add(new TodoItem("Read 20 pages of book", true));
        todoList.add(new TodoItem("Exercise for 30 minutes", false));

        adapter.notifyDataSetChanged();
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

        todoList.add(0, new TodoItem(todoText, false));
        adapter.notifyDataSetChanged();
        editTextTodo.setText("");

        Toast.makeText(this, "Todo added successfully!", Toast.LENGTH_SHORT).show();
    }

    private void toggleTodoStatus(int position) {
        TodoItem todo = todoList.get(position);
        todo.setCompleted(!todo.isCompleted());
        adapter.notifyDataSetChanged();

        String message = todo.isCompleted() ? "Todo completed!" : "Todo marked as pending";
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    public void deleteTodo(int position) {
        todoList.remove(position);
        adapter.notifyDataSetChanged();
        Toast.makeText(this, "Todo deleted", Toast.LENGTH_SHORT).show();
    }
}