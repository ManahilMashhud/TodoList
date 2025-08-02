package com.example.todolist;

import androidx.appcompat.app.AppCompatActivity;

import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText editTextTask;
    Button buttonAdd;
    ListView listViewTasks;

    DBHelper dbHelper;
    ArrayList<String> taskList;
    ArrayList<Integer> taskIdList;  // To keep IDs for update/delete
    ArrayAdapter<String> adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextTask = findViewById(R.id.editTextTask);
        buttonAdd = findViewById(R.id.buttonAdd);
        listViewTasks = findViewById(R.id.listViewTasks);

        dbHelper = new DBHelper(this);

        loadTasks();

        buttonAdd.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String task = editTextTask.getText().toString().trim();
                if (!task.isEmpty()) {
                    boolean inserted = dbHelper.insertTask(task);
                    if (inserted) {
                        Toast.makeText(MainActivity.this, "Task added", Toast.LENGTH_SHORT).show();
                        editTextTask.setText("");
                        loadTasks();
                    } else {
                        Toast.makeText(MainActivity.this, "Failed to add task", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(MainActivity.this, "Please enter a task", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Long click to delete task
        listViewTasks.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> parent, View view, int position, long id) {
                int taskId = taskIdList.get(position);
                boolean deleted = dbHelper.deleteTask(taskId);
                if (deleted) {
                    Toast.makeText(MainActivity.this, "Task deleted", Toast.LENGTH_SHORT).show();
                    loadTasks();
                } else {
                    Toast.makeText(MainActivity.this, "Delete failed", Toast.LENGTH_SHORT).show();
                }
                return true;
            }
        });

        // Click to mark done/pending
        listViewTasks.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                int taskId = taskIdList.get(position);
                // We'll toggle status here: 0->1 or 1->0
                Cursor cursor = dbHelper.getTasks();
                cursor.moveToPosition(position);
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_STATUS));
                int newStatus = (status == 0) ? 1 : 0;
                boolean updated = dbHelper.updateStatus(taskId, newStatus);
                if (updated) {
                    loadTasks();
                }
            }
        });
    }

    void loadTasks() {
        taskList = new ArrayList<>();
        taskIdList = new ArrayList<>();

        Cursor cursor = dbHelper.getTasks();

        if (cursor.getCount() == 0) {
            taskList.add("No tasks found");
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_ID));
                String task = cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_TASK));
                int status = cursor.getInt(cursor.getColumnIndexOrThrow(DBHelper.COL_STATUS));

                taskIdList.add(id);

                String display = task;
                if (status == 1) display += " (Done)";
                taskList.add(display);
            }
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, taskList);
        listViewTasks.setAdapter(adapter);
    }
}
