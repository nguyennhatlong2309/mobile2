package com.example.myproject.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.myproject.data.model.User;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "myproject.db";
    private static final int DB_VERSION = 1;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_AVATAR = "avatar_path";

    // Todos table
    private static final String TABLE_TODOS = "todos";
    private static final String COL_TODO_ID = "id";
    private static final String COL_TODO_USER_ID = "user_id";
    private static final String COL_TODO_CATEGORY = "category";
    private static final String COL_TODO_TITLE = "title";
    private static final String COL_TODO_DESCRIPTION = "description";
    private static final String COL_TODO_DATE_TIME = "date_time";
    private static final String COL_TODO_PRIORITY = "priority";
    private static final String COL_TODO_IS_DONE = "is_done";
    private static final String COL_TODO_DATE = "date";

    private static DatabaseHelper instance;

    public static synchronized DatabaseHelper getInstance(Context context) {
        if (instance == null) {
            instance = new DatabaseHelper(context.getApplicationContext());
        }
        return instance;
    }

    private DatabaseHelper(@Nullable Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsers = "CREATE TABLE " + TABLE_USERS + " (" +
                COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                COL_USER_PASSWORD + " TEXT NOT NULL, " +
                COL_USER_NAME + " TEXT, " +
                COL_USER_AVATAR + " TEXT)";
        db.execSQL(createUsers);

        String createTodos = "CREATE TABLE " + TABLE_TODOS + " (" +
                COL_TODO_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TODO_USER_ID + " INTEGER NOT NULL, " +
                COL_TODO_CATEGORY + " TEXT, " +
                COL_TODO_TITLE + " TEXT NOT NULL, " +
                COL_TODO_DESCRIPTION + " TEXT, " +
                COL_TODO_DATE_TIME + " TEXT, " +
                COL_TODO_PRIORITY + " INTEGER DEFAULT 1, " +
                COL_TODO_IS_DONE + " INTEGER DEFAULT 0, " +
                COL_TODO_DATE + " TEXT, " +
                "FOREIGN KEY (" + COL_TODO_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COL_USER_ID + "))";
        db.execSQL(createTodos);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TODOS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // --- User Auth ---
    public long insertUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_EMAIL, user.getEmail());
        cv.put(COL_USER_PASSWORD, user.getPassword());
        cv.put(COL_USER_NAME, user.getName());
        return db.insert(TABLE_USERS, null, cv);
    }

    public User getUserByEmail(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_USER_EMAIL + " = ?", new String[]{email}, null, null, null);
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public User getUserById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_USER_ID + " = ?", new String[]{String.valueOf(id)}, null, null, null);
        User user = null;
        if (cursor.moveToFirst()) {
            user = cursorToUser(cursor);
        }
        cursor.close();
        return user;
    }

    public int updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, user.getName());
        cv.put(COL_USER_AVATAR, user.getAvatarPath());
        return db.update(TABLE_USERS, cv, COL_USER_ID + " = ?", new String[]{String.valueOf(user.getId())});
    }

    public int updatePassword(int userId, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_PASSWORD, newPassword);
        return db.update(TABLE_USERS, cv, COL_USER_ID + " = ?", new String[]{String.valueOf(userId)});
    }

    private User cursorToUser(Cursor cursor) {
        User user = new User();
        user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)));
        user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)));
        user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PASSWORD)));
        user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)));
        user.setAvatarPath(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_AVATAR)));
        return user;
    }

    // --- Todo CRUD ---
    public long insertTodo(com.example.myproject.data.model.ToDo todo, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TODO_USER_ID, userId);
        cv.put(COL_TODO_CATEGORY, todo.getCategory());
        cv.put(COL_TODO_TITLE, todo.getTitle());
        cv.put(COL_TODO_DESCRIPTION, todo.getDescrips());
        cv.put(COL_TODO_DATE_TIME, todo.getTime());
        cv.put(COL_TODO_PRIORITY, todo.getPriority());
        cv.put(COL_TODO_IS_DONE, todo.isDone() ? 1 : 0);
        cv.put(COL_TODO_DATE, todo.getDate());
        return db.insert(TABLE_TODOS, null, cv);
    }

    public java.util.List<com.example.myproject.data.model.ToDo> getTodosByUser(int userId) {
        return getTodosByUserAndDate(userId, null);
    }

    public java.util.List<com.example.myproject.data.model.ToDo> getTodosByUserAndDate(int userId, String date) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COL_TODO_USER_ID + " = ?";
        String[] selectionArgs = new String[]{String.valueOf(userId)};
        if (date != null && !date.isEmpty()) {
            selection += " AND " + COL_TODO_DATE + " = ?";
            selectionArgs = new String[]{String.valueOf(userId), date};
        }
        Cursor cursor = db.query(TABLE_TODOS, null, selection, selectionArgs, null, null, COL_TODO_PRIORITY + " ASC");
        java.util.List<com.example.myproject.data.model.ToDo> list = new java.util.ArrayList<>();
        while (cursor.moveToNext()) {
            list.add(cursorToTodo(cursor));
        }
        cursor.close();
        return list;
    }

    public java.util.List<com.example.myproject.data.model.ToDo> getCompletedTodos(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_TODOS, null,
                COL_TODO_USER_ID + " = ? AND " + COL_TODO_IS_DONE + " = 1",
                new String[]{String.valueOf(userId)}, null, null,
                COL_TODO_PRIORITY + " ASC");
        java.util.List<com.example.myproject.data.model.ToDo> list = new java.util.ArrayList<>();
        while (cursor.moveToNext()) {
            list.add(cursorToTodo(cursor));
        }
        cursor.close();
        return list;
    }

    public int updateTodo(com.example.myproject.data.model.ToDo todo) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TODO_CATEGORY, todo.getCategory());
        cv.put(COL_TODO_TITLE, todo.getTitle());
        cv.put(COL_TODO_DESCRIPTION, todo.getDescrips());
        cv.put(COL_TODO_DATE_TIME, todo.getTime());
        cv.put(COL_TODO_PRIORITY, todo.getPriority());
        cv.put(COL_TODO_IS_DONE, todo.isDone() ? 1 : 0);
        cv.put(COL_TODO_DATE, todo.getDate());
        return db.update(TABLE_TODOS, cv, COL_TODO_ID + " = ?", new String[]{String.valueOf(todo.getId())});
    }

    public int deleteTodo(int todoId) {
        SQLiteDatabase db = this.getWritableDatabase();
        return db.delete(TABLE_TODOS, COL_TODO_ID + " = ?", new String[]{String.valueOf(todoId)});
    }

    public int markTodoDone(int todoId, boolean done) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TODO_IS_DONE, done ? 1 : 0);
        return db.update(TABLE_TODOS, cv, COL_TODO_ID + " = ?", new String[]{String.valueOf(todoId)});
    }

    private com.example.myproject.data.model.ToDo cursorToTodo(Cursor cursor) {
        com.example.myproject.data.model.ToDo todo = new com.example.myproject.data.model.ToDo();
        todo.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TODO_ID)));
        todo.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(COL_TODO_CATEGORY)));
        todo.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(COL_TODO_TITLE)));
        todo.setDescrips(cursor.getString(cursor.getColumnIndexOrThrow(COL_TODO_DESCRIPTION)));
        todo.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_TODO_DATE_TIME)));
        todo.setPriority(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TODO_PRIORITY)));
        todo.setDone(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TODO_IS_DONE)) == 1);
        todo.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_TODO_DATE)));
        return todo;
    }
}
