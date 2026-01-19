package com.xdee.asignment.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.xdee.asignment.model.NguoiDung;
import com.xdee.asignment.model.SanPham;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    // Database information
    private static final String DATABASE_NAME = "UserDB";
    private static final int DATABASE_VERSION = 2;

    // Table information for users
    private static final String TABLE_NGUOI_DUNG = "nguoi_dung";
    private static final String COLUMN_USERNAME = "username";
    private static final String COLUMN_PASSWORD = "password";
    private static final String COLUMN_FULLNAME = "fullname";

    // Table information for products
    private static final String TABLE_SAN_PHAM = "san_pham";
    private static final String COLUMN_ID = "id";
    private static final String COLUMN_NAME = "name";
    private static final String COLUMN_PRICE = "price";
    private static final String COLUMN_QUANTITY = "quantity";

    // Create table SQL queries
    private static final String CREATE_TABLE_NGUOI_DUNG = "CREATE TABLE " + TABLE_NGUOI_DUNG + "("
            + COLUMN_USERNAME + " TEXT PRIMARY KEY,"
            + COLUMN_PASSWORD + " TEXT NOT NULL,"
            + COLUMN_FULLNAME + " TEXT NOT NULL"
            + ")";

    private static final String CREATE_TABLE_SAN_PHAM = "CREATE TABLE " + TABLE_SAN_PHAM + "("
            + COLUMN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_NAME + " TEXT NOT NULL,"
            + COLUMN_PRICE + " REAL NOT NULL,"
            + COLUMN_QUANTITY + " INTEGER NOT NULL"
            + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_NGUOI_DUNG);
        db.execSQL(CREATE_TABLE_SAN_PHAM);
        
        // Insert sample products
        insertSampleProducts(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_SAN_PHAM);
            db.execSQL(CREATE_TABLE_SAN_PHAM);
            insertSampleProducts(db);
        }
    }

    // Insert sample products
    private void insertSampleProducts(SQLiteDatabase db) {
        String[] productNames = {
            "Bánh quy bơ LU Pháp",
            "Snack mực lăn muối ớt",
            "Snack khoai tây Lays",
            "Bánh gạo One One",
            "Kẹo sữa sô cô la"
        };
        
        double[] prices = {45000, 8000, 12000, 30000, 25000};
        int[] quantities = {10, 52, 38, 11, 30};

        for (int i = 0; i < productNames.length; i++) {
            ContentValues values = new ContentValues();
            values.put(COLUMN_NAME, productNames[i]);
            values.put(COLUMN_PRICE, prices[i]);
            values.put(COLUMN_QUANTITY, quantities[i]);
            db.insert(TABLE_SAN_PHAM, null, values);
        }
    }

    // USER METHODS
    // Add new user
    public boolean addUser(NguoiDung nguoiDung) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_USERNAME, nguoiDung.getUsername());
        values.put(COLUMN_PASSWORD, nguoiDung.getPassword());
        values.put(COLUMN_FULLNAME, nguoiDung.getFullname());

        long result = db.insert(TABLE_NGUOI_DUNG, null, values);
        db.close();
        
        return result != -1;
    }

    // Check if user exists
    public boolean checkUser(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NGUOI_DUNG, new String[]{COLUMN_USERNAME},
                COLUMN_USERNAME + "=?", new String[]{username},
                null, null, null);
        
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        
        return exists;
    }

    // Authenticate user
    public NguoiDung authenticateUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NGUOI_DUNG, new String[]{COLUMN_USERNAME, COLUMN_PASSWORD, COLUMN_FULLNAME},
                COLUMN_USERNAME + "=? AND " + COLUMN_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);

        NguoiDung nguoiDung = null;
        if (cursor.moveToFirst()) {
            nguoiDung = new NguoiDung();
            nguoiDung.setUsername(cursor.getString(0));
            nguoiDung.setPassword(cursor.getString(1));
            nguoiDung.setFullname(cursor.getString(2));
        }
        
        cursor.close();
        db.close();
        
        return nguoiDung;
    }

    // Get user by username
    public NguoiDung getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_NGUOI_DUNG, new String[]{COLUMN_USERNAME, COLUMN_PASSWORD, COLUMN_FULLNAME},
                COLUMN_USERNAME + "=?", new String[]{username},
                null, null, null);

        NguoiDung nguoiDung = null;
        if (cursor.moveToFirst()) {
            nguoiDung = new NguoiDung();
            nguoiDung.setUsername(cursor.getString(0));
            nguoiDung.setPassword(cursor.getString(1));
            nguoiDung.setFullname(cursor.getString(2));
        }
        
        cursor.close();
        db.close();
        
        return nguoiDung;
    }

    // PRODUCT METHODS
    // Get all products
    public List<SanPham> getAllProducts() {
        List<SanPham> productList = new ArrayList<>();
        String selectQuery = "SELECT * FROM " + TABLE_SAN_PHAM + " ORDER BY " + COLUMN_NAME;
        
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(selectQuery, null);
        
        if (cursor.moveToFirst()) {
            do {
                SanPham sanPham = new SanPham();
                sanPham.setId(cursor.getInt(0));
                sanPham.setName(cursor.getString(1));
                sanPham.setPrice(cursor.getDouble(2));
                sanPham.setQuantity(cursor.getInt(3));
                productList.add(sanPham);
            } while (cursor.moveToNext());
        }
        
        cursor.close();
        db.close();
        return productList;
    }

    // Add new product
    public boolean addProduct(SanPham sanPham) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NAME, sanPham.getName());
        values.put(COLUMN_PRICE, sanPham.getPrice());
        values.put(COLUMN_QUANTITY, sanPham.getQuantity());
        
        long result = db.insert(TABLE_SAN_PHAM, null, values);
        db.close();
        
        return result != -1;
    }

    // Update product
    public boolean updateProduct(SanPham sanPham) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        
        values.put(COLUMN_NAME, sanPham.getName());
        values.put(COLUMN_PRICE, sanPham.getPrice());
        values.put(COLUMN_QUANTITY, sanPham.getQuantity());
        
        int result = db.update(TABLE_SAN_PHAM, values, COLUMN_ID + " = ?",
                new String[]{String.valueOf(sanPham.getId())});
        db.close();
        
        return result > 0;
    }

    // Delete product
    public boolean deleteProduct(int productId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_SAN_PHAM, COLUMN_ID + " = ?",
                new String[]{String.valueOf(productId)});
        db.close();
        
        return result > 0;
    }
}

