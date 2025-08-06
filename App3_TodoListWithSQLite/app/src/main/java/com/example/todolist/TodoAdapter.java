package com.example.todolist;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;

import java.util.ArrayList;

public class TodoAdapter extends BaseAdapter {

    private Context context;
    private ArrayList<TodoItem> todoList;
    private LayoutInflater inflater;
    private TodoDatabaseHelper dbHelper;

    public TodoAdapter(Context context, ArrayList<TodoItem> todoList) {
        this.context = context;
        this.todoList = todoList;
        this.inflater = LayoutInflater.from(context);
        this.dbHelper = new TodoDatabaseHelper(context);
    }

    @Override
    public int getCount() {
        return todoList.size();
    }

    @Override
    public Object getItem(int position) {
        return todoList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_todo, parent, false);
            holder = new ViewHolder();
            holder.checkBox = convertView.findViewById(R.id.checkBoxTodo);
            holder.textTitle = convertView.findViewById(R.id.textTodoTitle);
            holder.btnDelete = convertView.findViewById(R.id.btnDelete);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        TodoItem todo = todoList.get(position);

        holder.textTitle.setText(todo.getTitle());
        holder.checkBox.setChecked(todo.isCompleted());

        // Style completed todos
        if (todo.isCompleted()) {
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textTitle.setTextColor(context.getResources().getColor(android.R.color.darker_gray));
        } else {
            holder.textTitle.setPaintFlags(holder.textTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.textTitle.setTextColor(context.getResources().getColor(android.R.color.black));
        }

        holder.checkBox.setOnClickListener(v -> {
            todo.setCompleted(!todo.isCompleted());
            // Update in database
            dbHelper.updateTodo(todo);
            notifyDataSetChanged();
        });

        holder.btnDelete.setOnClickListener(v -> {
            if (context instanceof MainActivity) {
                ((MainActivity) context).deleteTodo(position);
            }
        });

        return convertView;
    }

    private static class ViewHolder {
        CheckBox checkBox;
        TextView textTitle;
        Button btnDelete;
    }
}