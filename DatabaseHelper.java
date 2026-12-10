package com.management.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.management.models.Expense;
import com.management.models.ManualDebt;
import com.management.models.MeterImage;
import com.management.models.MonthlyReading;
import com.management.models.Payment;
import com.management.models.Purchase;
import com.management.models.Tenant;
import com.management.models.WaterSupply;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    // ==================== ثوابت قاعدة البيانات ====================
    private static final String DATABASE_NAME = "Emanage.db";
    private static final int DATABASE_VERSION = 5; // تمت الترقية إلى 5 بعد إضافة المشتريات وجداول الأسعار

    // جدول المستأجرين
    public static final String TABLE_TENANTS = "tenants";
    public static final String COL_TENANT_ID = "id";
    public static final String COL_TENANT_NAME = "name";
    public static final String COL_TENANT_PHONE = "phone";
    public static final String COL_TENANT_NUMBER = "tenant_number";
    public static final String COL_ELEC_PREV = "elec_prev";
    public static final String COL_ELEC_CURR = "elec_curr";
    public static final String COL_WATER_PREV = "water_prev";
    public static final String COL_WATER_CURR = "water_curr";
    public static final String COL_RENT_PRICE = "rent_price";
    public static final String COL_CLEAN_PRICE = "clean_price";
    public static final String COL_WHATSAPP = "whatsapp_link";
    public static final String COL_START_DATE = "start_date";

    // جدول الأسعار العامة
    public static final String TABLE_GENERAL_PRICES = "general_prices";
    public static final String COL_GEN_ID = "id";
    public static final String COL_GEN_RENT = "gen_rent";
    public static final String COL_GEN_WATER = "gen_water";
    public static final String COL_GEN_ELEC = "gen_elec";
    public static final String COL_GEN_CLEAN = "gen_clean";

    // جدول الأسعار الخاصة
    public static final String TABLE_SPECIAL_PRICES = "special_prices";
    public static final String COL_SPECIAL_TENANT_ID = "tenant_id";
    public static final String COL_SPECIAL_RENT = "spec_rent";
    public static final String COL_SPECIAL_WATER = "spec_water";
    public static final String COL_SPECIAL_ELEC = "spec_elec";
    public static final String COL_SPECIAL_CLEAN = "spec_clean";

    // جدول القراءات الشهرية
    public static final String TABLE_MONTHLY_READINGS = "monthly_readings";
    public static final String COL_READING_ID = "reading_id";
    public static final String COL_READING_TENANT_ID = "tenant_id";
    public static final String COL_READING_YEAR = "year";
    public static final String COL_READING_MONTH = "month";
    public static final String COL_READING_ELEC_PREV = "reading_elec_prev";
    public static final String COL_READING_ELEC_CURR = "reading_elec_curr";
    public static final String COL_READING_WATER_PREV = "reading_water_prev";
    public static final String COL_READING_WATER_CURR = "reading_water_curr";
    public static final String COL_READING_PAID = "paid";
    public static final String COL_READING_NOTES = "notes";

    // جدول الصور
    public static final String TABLE_METER_IMAGES = "meter_images";
    public static final String COL_IMAGE_ID = "image_id";
    public static final String COL_IMAGE_TENANT_ID = "tenant_id";
    public static final String COL_IMAGE_PATH = "image_path";
    public static final String COL_IMAGE_TYPE = "image_type";
    public static final String COL_IMAGE_DATE = "image_date";
    public static final String COL_IMAGE_NOTES = "image_notes";

    // جدول المصروفات (محدث)
    public static final String TABLE_EXPENSES = "expenses";
    public static final String COL_EXPENSE_ID = "expense_id";
    public static final String COL_EXPENSE_VALUE = "value";
    public static final String COL_EXPENSE_DESCRIPTION = "description";
    public static final String COL_EXPENSE_YEAR = "expense_year";
    public static final String COL_EXPENSE_MONTH = "expense_month";
    public static final String COL_EXPENSE_NOTES = "expense_notes";

    // جدول المدفوعات
    public static final String TABLE_PAYMENTS = "payments";
    public static final String COL_PAYMENT_ID = "payment_id";
    public static final String COL_PAYMENT_TENANT_ID = "tenant_id";
    public static final String COL_PAYMENT_YEAR = "year";
    public static final String COL_PAYMENT_MONTH = "month";
    public static final String COL_PAYMENT_AMOUNT = "amount";
    public static final String COL_PAYMENT_DATE = "payment_date";
    public static final String COL_PAYMENT_NOTES = "payment_notes";

    // جدول الإعدادات (أرقام التواصل)
    public static final String TABLE_SETTINGS = "app_settings";
    public static final String COL_SETTINGS_ID = "id";
    public static final String COL_CONTACT_COMPLAINTS = "contact_complaints";
    public static final String COL_CONTACT_MANAGER = "contact_manager";
    public static final String COL_CONTACT_GUARD = "contact_guard";

    // جدول المتأخرات اليدوية
    public static final String TABLE_MANUAL_DEBTS = "manual_debts";
    public static final String COL_DEBT_ID = "debt_id";
    public static final String COL_DEBT_TENANT_ID = "tenant_id";
    public static final String COL_DEBT_YEAR = "year";
    public static final String COL_DEBT_MONTH = "month";
    public static final String COL_DEBT_AMOUNT = "amount";
    public static final String COL_DEBT_DESCRIPTION = "description";

    // جدول إمدادات المياه (خزان المياه)
    public static final String TABLE_WATER_SUPPLY = "water_supply";
    public static final String COL_WATER_ID = "water_id";
    public static final String COL_WATER_AMOUNT = "amount";
    public static final String COL_WATER_DATE = "supply_date";
    public static final String COL_WATER_NOTES = "notes";

    // جدول أسعار المشتريات (لتتبع التغييرات)
    public static final String TABLE_PURCHASE_PRICES = "purchase_prices";
    public static final String COL_PRICE_ID = "price_id";
    public static final String COL_PRICE_WATER = "price_water";
    public static final String COL_PRICE_ELEC = "price_elec";
    public static final String COL_PRICE_DATE = "price_date";
    public static final String COL_PRICE_NOTES = "price_notes";

    // جدول المشتريات (ماء وكهرباء)
    public static final String TABLE_PURCHASES = "purchases";
    public static final String COL_PURCHASE_ID = "purchase_id";
    public static final String COL_PURCHASE_TYPE = "purchase_type";
    public static final String COL_PURCHASE_QUANTITY = "quantity";
    public static final String COL_PURCHASE_UNIT_PRICE = "unit_price";
    public static final String COL_PURCHASE_TOTAL_PRICE = "total_price";
    public static final String COL_PURCHASE_YEAR = "purchase_year";
    public static final String COL_PURCHASE_MONTH = "purchase_month";
    public static final String COL_PURCHASE_NOTES = "purchase_notes";

    // ==================== المُنشئ ====================
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    // ==================== إنشاء الجداول ====================
    @Override
    public void onCreate(SQLiteDatabase db) {
        // جدول المستأجرين
        String CREATE_TENANTS_TABLE = "CREATE TABLE " + TABLE_TENANTS + "("
                + COL_TENANT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_TENANT_NAME + " TEXT,"
                + COL_TENANT_PHONE + " TEXT,"
                + COL_TENANT_NUMBER + " TEXT,"
                + COL_ELEC_PREV + " INTEGER DEFAULT 0,"
                + COL_ELEC_CURR + " INTEGER DEFAULT 0,"
                + COL_WATER_PREV + " INTEGER DEFAULT 0,"
                + COL_WATER_CURR + " INTEGER DEFAULT 0,"
                + COL_RENT_PRICE + " INTEGER DEFAULT 0,"
                + COL_CLEAN_PRICE + " INTEGER DEFAULT 0,"
                + COL_WHATSAPP + " TEXT,"
                + COL_START_DATE + " TEXT"
                + ")";
        db.execSQL(CREATE_TENANTS_TABLE);

        // جدول الأسعار العامة
        String CREATE_GENERAL_TABLE = "CREATE TABLE " + TABLE_GENERAL_PRICES + "("
                + COL_GEN_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_GEN_RENT + " INTEGER DEFAULT 0,"
                + COL_GEN_WATER + " INTEGER DEFAULT 0,"
                + COL_GEN_ELEC + " INTEGER DEFAULT 0,"
                + COL_GEN_CLEAN + " INTEGER DEFAULT 0"
                + ")";
        db.execSQL(CREATE_GENERAL_TABLE);
        ContentValues genValues = new ContentValues();
        genValues.put(COL_GEN_RENT, 0);
        genValues.put(COL_GEN_WATER, 0);
        genValues.put(COL_GEN_ELEC, 0);
        genValues.put(COL_GEN_CLEAN, 0);
        db.insert(TABLE_GENERAL_PRICES, null, genValues);

        // جدول الأسعار الخاصة
        String CREATE_SPECIAL_TABLE = "CREATE TABLE " + TABLE_SPECIAL_PRICES + "("
                + COL_SPECIAL_TENANT_ID + " INTEGER PRIMARY KEY,"
                + COL_SPECIAL_RENT + " INTEGER,"
                + COL_SPECIAL_WATER + " INTEGER,"
                + COL_SPECIAL_ELEC + " INTEGER,"
                + COL_SPECIAL_CLEAN + " INTEGER,"
                + " FOREIGN KEY(" + COL_SPECIAL_TENANT_ID + ") REFERENCES " + TABLE_TENANTS + "(" + COL_TENANT_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_SPECIAL_TABLE);

        // جدول القراءات الشهرية
        String CREATE_READINGS_TABLE = "CREATE TABLE " + TABLE_MONTHLY_READINGS + "("
                + COL_READING_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_READING_TENANT_ID + " INTEGER,"
                + COL_READING_YEAR + " INTEGER,"
                + COL_READING_MONTH + " INTEGER,"
                + COL_READING_ELEC_PREV + " INTEGER,"
                + COL_READING_ELEC_CURR + " INTEGER,"
                + COL_READING_WATER_PREV + " INTEGER,"
                + COL_READING_WATER_CURR + " INTEGER,"
                + COL_READING_PAID + " INTEGER DEFAULT 0,"
                + COL_READING_NOTES + " TEXT,"
                + " FOREIGN KEY(" + COL_READING_TENANT_ID + ") REFERENCES " + TABLE_TENANTS + "(" + COL_TENANT_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_READINGS_TABLE);

        // جدول الصور
        String CREATE_IMAGES_TABLE = "CREATE TABLE " + TABLE_METER_IMAGES + "("
                + COL_IMAGE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_IMAGE_TENANT_ID + " INTEGER,"
                + COL_IMAGE_PATH + " TEXT,"
                + COL_IMAGE_TYPE + " TEXT,"
                + COL_IMAGE_DATE + " TEXT,"
                + COL_IMAGE_NOTES + " TEXT,"
                + " FOREIGN KEY(" + COL_IMAGE_TENANT_ID + ") REFERENCES " + TABLE_TENANTS + "(" + COL_TENANT_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_IMAGES_TABLE);

        // جدول المصروفات (محدث)
        String CREATE_EXPENSES_TABLE = "CREATE TABLE " + TABLE_EXPENSES + "("
                + COL_EXPENSE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_EXPENSE_VALUE + " INTEGER NOT NULL,"
                + COL_EXPENSE_DESCRIPTION + " TEXT,"
                + COL_EXPENSE_YEAR + " INTEGER NOT NULL,"
                + COL_EXPENSE_MONTH + " INTEGER NOT NULL,"
                + COL_EXPENSE_NOTES + " TEXT"
                + ")";
        db.execSQL(CREATE_EXPENSES_TABLE);

        // جدول المدفوعات
        String CREATE_PAYMENTS_TABLE = "CREATE TABLE " + TABLE_PAYMENTS + "("
                + COL_PAYMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PAYMENT_TENANT_ID + " INTEGER NOT NULL,"
                + COL_PAYMENT_YEAR + " INTEGER NOT NULL,"
                + COL_PAYMENT_MONTH + " INTEGER NOT NULL,"
                + COL_PAYMENT_AMOUNT + " INTEGER NOT NULL,"
                + COL_PAYMENT_DATE + " TEXT,"
                + COL_PAYMENT_NOTES + " TEXT,"
                + " FOREIGN KEY(" + COL_PAYMENT_TENANT_ID + ") REFERENCES " + TABLE_TENANTS + "(" + COL_TENANT_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_PAYMENTS_TABLE);

        // جدول الإعدادات
        String CREATE_SETTINGS_TABLE = "CREATE TABLE " + TABLE_SETTINGS + "("
                + COL_SETTINGS_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_CONTACT_COMPLAINTS + " TEXT,"
                + COL_CONTACT_MANAGER + " TEXT,"
                + COL_CONTACT_GUARD + " TEXT"
                + ")";
        db.execSQL(CREATE_SETTINGS_TABLE);
        ContentValues settingsValues = new ContentValues();
        settingsValues.put(COL_CONTACT_COMPLAINTS, "");
        settingsValues.put(COL_CONTACT_MANAGER, "");
        settingsValues.put(COL_CONTACT_GUARD, "");
        db.insert(TABLE_SETTINGS, null, settingsValues);

        // جدول المتأخرات اليدوية
        String CREATE_MANUAL_DEBTS_TABLE = "CREATE TABLE " + TABLE_MANUAL_DEBTS + "("
                + COL_DEBT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_DEBT_TENANT_ID + " INTEGER,"
                + COL_DEBT_YEAR + " INTEGER,"
                + COL_DEBT_MONTH + " INTEGER,"
                + COL_DEBT_AMOUNT + " INTEGER NOT NULL,"
                + COL_DEBT_DESCRIPTION + " TEXT,"
                + " FOREIGN KEY(" + COL_DEBT_TENANT_ID + ") REFERENCES " + TABLE_TENANTS + "(" + COL_TENANT_ID + ") ON DELETE CASCADE"
                + ")";
        db.execSQL(CREATE_MANUAL_DEBTS_TABLE);

        // جدول إمدادات المياه
        String CREATE_WATER_SUPPLY_TABLE = "CREATE TABLE " + TABLE_WATER_SUPPLY + "("
                + COL_WATER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_WATER_AMOUNT + " INTEGER NOT NULL,"
                + COL_WATER_DATE + " TEXT NOT NULL,"
                + COL_WATER_NOTES + " TEXT"
                + ")";
        db.execSQL(CREATE_WATER_SUPPLY_TABLE);

        // جدول أسعار المشتريات
        String CREATE_PURCHASE_PRICES_TABLE = "CREATE TABLE " + TABLE_PURCHASE_PRICES + "("
                + COL_PRICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PRICE_WATER + " INTEGER NOT NULL,"
                + COL_PRICE_ELEC + " INTEGER NOT NULL,"
                + COL_PRICE_DATE + " TEXT NOT NULL,"
                + COL_PRICE_NOTES + " TEXT"
                + ")";
        db.execSQL(CREATE_PURCHASE_PRICES_TABLE);
        ContentValues priceValues = new ContentValues();
        priceValues.put(COL_PRICE_WATER, 0);
        priceValues.put(COL_PRICE_ELEC, 0);
        priceValues.put(COL_PRICE_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        priceValues.put(COL_PRICE_NOTES, "افتراضي");
        db.insert(TABLE_PURCHASE_PRICES, null, priceValues);

        // جدول المشتريات
        String CREATE_PURCHASES_TABLE = "CREATE TABLE " + TABLE_PURCHASES + "("
                + COL_PURCHASE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_PURCHASE_TYPE + " TEXT NOT NULL,"
                + COL_PURCHASE_QUANTITY + " INTEGER NOT NULL,"
                + COL_PURCHASE_UNIT_PRICE + " INTEGER NOT NULL,"
                + COL_PURCHASE_TOTAL_PRICE + " INTEGER NOT NULL,"
                + COL_PURCHASE_YEAR + " INTEGER NOT NULL,"
                + COL_PURCHASE_MONTH + " INTEGER NOT NULL,"
                + COL_PURCHASE_NOTES + " TEXT"
                + ")";
        db.execSQL(CREATE_PURCHASES_TABLE);
    }

    // ==================== الترقية ====================
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_TENANTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GENERAL_PRICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SPECIAL_PRICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MONTHLY_READINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_METER_IMAGES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_EXPENSES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PAYMENTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SETTINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MANUAL_DEBTS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WATER_SUPPLY);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASE_PRICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_PURCHASES);
        onCreate(db);
    }

    // ==================== دوال المستأجرين ====================
    public long addTenant(String name, String phone, String tenantNumber, int rentPrice, int cleanPrice, String whatsapp, String startDate) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TENANT_NAME, name);
        values.put(COL_TENANT_PHONE, phone);
        values.put(COL_TENANT_NUMBER, tenantNumber);
        values.put(COL_ELEC_PREV, 0);
        values.put(COL_ELEC_CURR, 0);
        values.put(COL_WATER_PREV, 0);
        values.put(COL_WATER_CURR, 0);
        values.put(COL_RENT_PRICE, rentPrice);
        values.put(COL_CLEAN_PRICE, cleanPrice);
        values.put(COL_WHATSAPP, whatsapp);
        values.put(COL_START_DATE, startDate);
        long id = db.insert(TABLE_TENANTS, null, values);
        db.close();
        return id;
    }

    public List<Tenant> getAllTenants() {
        List<Tenant> list = new ArrayList<>();
        String query = "SELECT * FROM " + TABLE_TENANTS + " ORDER BY " + COL_TENANT_NAME;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Tenant t = new Tenant();
                t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TENANT_ID)));
                t.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_NAME)));
                t.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_PHONE)));
                t.setTenantNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_NUMBER)));
                t.setElecPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ELEC_PREV)));
                t.setElecCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ELEC_CURR)));
                t.setWaterPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_PREV)));
                t.setWaterCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_CURR)));
                t.setRentPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RENT_PRICE)));
                t.setCleanPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CLEAN_PRICE)));
                t.setWhatsapp(cursor.getString(cursor.getColumnIndexOrThrow(COL_WHATSAPP)));
                t.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_START_DATE)));
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteTenant(int tenantId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_TENANTS, COL_TENANT_ID + "=?", new String[]{String.valueOf(tenantId)});
        db.close();
    }

    public List<Tenant> searchTenantsByName(String query) {
        List<Tenant> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_TENANTS +
                        " WHERE " + COL_TENANT_NAME + " LIKE '%" + query + "%'" +
                        " ORDER BY " + COL_TENANT_NAME,
                null
        );
        if (cursor.moveToFirst()) {
            do {
                Tenant t = new Tenant();
                t.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_TENANT_ID)));
                t.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_NAME)));
                t.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_PHONE)));
                t.setTenantNumber(cursor.getString(cursor.getColumnIndexOrThrow(COL_TENANT_NUMBER)));
                t.setElecPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ELEC_PREV)));
                t.setElecCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ELEC_CURR)));
                t.setWaterPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_PREV)));
                t.setWaterCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_CURR)));
                t.setRentPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_RENT_PRICE)));
                t.setCleanPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_CLEAN_PRICE)));
                t.setWhatsapp(cursor.getString(cursor.getColumnIndexOrThrow(COL_WHATSAPP)));
                t.setStartDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_START_DATE)));
                list.add(t);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== دوال الأسعار العامة ====================
    public void updateGeneralPrices(int rent, double water, int elec, int clean) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_GEN_RENT, rent);
        values.put(COL_GEN_WATER, water);
        values.put(COL_GEN_ELEC, elec);
        values.put(COL_GEN_CLEAN, clean);
        db.update(TABLE_GENERAL_PRICES, values, COL_GEN_ID + "=1", null);
        db.close();
    }

    public double[] getGeneralPrices() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_GENERAL_PRICES + " WHERE " + COL_GEN_ID + "=1", null);
        double[] prices = new double[4];
        if (cursor.moveToFirst()) {
            prices[0] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GEN_RENT));
            prices[1] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GEN_WATER));
            prices[2] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GEN_ELEC));
            prices[3] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_GEN_CLEAN));
        }
        cursor.close();
        db.close();
        return prices;
    }

    // ==================== دوال الأسعار الخاصة ====================
    public void setSpecialPrices(int tenantId, Double rent, Double water, Double elec, Double clean) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SPECIAL_PRICES, COL_SPECIAL_TENANT_ID + "=?", new String[]{String.valueOf(tenantId)});
        ContentValues values = new ContentValues();
        values.put(COL_SPECIAL_TENANT_ID, tenantId);
        if (rent != null) values.put(COL_SPECIAL_RENT, rent);
        if (water != null) values.put(COL_SPECIAL_WATER, water);
        if (elec != null) values.put(COL_SPECIAL_ELEC, elec);
        if (clean != null) values.put(COL_SPECIAL_CLEAN, clean);
        db.insert(TABLE_SPECIAL_PRICES, null, values);
        db.close();
    }

    public double[] getSpecialPrices(int tenantId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SPECIAL_PRICES + " WHERE " + COL_SPECIAL_TENANT_ID + "=" + tenantId, null);
        double[] prices = null;
        if (cursor.moveToFirst()) {
            prices = new double[4];
            prices[0] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SPECIAL_RENT));
            prices[1] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SPECIAL_WATER));
            prices[2] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SPECIAL_ELEC));
            prices[3] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_SPECIAL_CLEAN));
        }
        cursor.close();
        db.close();
        return prices;
    }

    // ==================== دوال القراءات الشهرية ====================
    public long addMonthlyReading(int tenantId, int year, int month, int elecPrev, int elecCurr, int waterPrev, int waterCurr, int paid, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_READING_TENANT_ID, tenantId);
        values.put(COL_READING_YEAR, year);
        values.put(COL_READING_MONTH, month);
        values.put(COL_READING_ELEC_PREV, elecPrev);
        values.put(COL_READING_ELEC_CURR, elecCurr);
        values.put(COL_READING_WATER_PREV, waterPrev);
        values.put(COL_READING_WATER_CURR, waterCurr);
        values.put(COL_READING_PAID, paid);
        values.put(COL_READING_NOTES, notes);
        long id = db.insert(TABLE_MONTHLY_READINGS, null, values);
        db.close();
        return id;
    }

    public boolean isReadingExists(int tenantId, int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MONTHLY_READINGS +
                        " WHERE " + COL_READING_TENANT_ID + "=" + tenantId +
                        " AND " + COL_READING_YEAR + "=" + year +
                        " AND " + COL_READING_MONTH + "=" + month,
                null
        );
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        db.close();
        return exists;
    }

    public MonthlyReading getMonthlyReading(int tenantId, int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MONTHLY_READINGS +
                        " WHERE " + COL_READING_TENANT_ID + "=" + tenantId +
                        " AND " + COL_READING_YEAR + "=" + year +
                        " AND " + COL_READING_MONTH + "=" + month,
                null
        );
        MonthlyReading reading = null;
        if (cursor.moveToFirst()) {
            reading = new MonthlyReading();
            reading.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ID)));
            reading.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_TENANT_ID)));
            reading.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_YEAR)));
            reading.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_MONTH)));
            reading.setElecPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_PREV)));
            reading.setElecCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_CURR)));
            reading.setWaterPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_PREV)));
            reading.setWaterCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_CURR)));
            reading.setPaid(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_PAID)) == 1);
            reading.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_READING_NOTES)));
        }
        cursor.close();
        db.close();
        return reading;
    }

    public void updateMonthlyReading(int readingId, int elecPrev, int elecCurr, int waterPrev, int waterCurr, int paid, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_READING_ELEC_PREV, elecPrev);
        values.put(COL_READING_ELEC_CURR, elecCurr);
        values.put(COL_READING_WATER_PREV, waterPrev);
        values.put(COL_READING_WATER_CURR, waterCurr);
        values.put(COL_READING_PAID, paid);
        values.put(COL_READING_NOTES, notes);
        db.update(TABLE_MONTHLY_READINGS, values, COL_READING_ID + "=?", new String[]{String.valueOf(readingId)});
        db.close();
    }

    public List<Integer> getAvailableYearsForTenant(int tenantId) {
        List<Integer> years = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT DISTINCT " + COL_READING_YEAR + " FROM " + TABLE_MONTHLY_READINGS +
                        " WHERE " + COL_READING_TENANT_ID + "=" + tenantId +
                        " ORDER BY " + COL_READING_YEAR + " DESC",
                null
        );
        if (cursor.moveToFirst()) {
            do {
                years.add(cursor.getInt(0));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return years;
    }

    public List<MonthlyReading> getAllReadingsForTenant(int tenantId) {
        List<MonthlyReading> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MONTHLY_READINGS +
                        " WHERE " + COL_READING_TENANT_ID + "=" + tenantId +
                        " ORDER BY " + COL_READING_YEAR + " DESC, " + COL_READING_MONTH + " DESC",
                null
        );
        if (cursor.moveToFirst()) {
            do {
                MonthlyReading reading = new MonthlyReading();
                reading.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ID)));
                reading.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_TENANT_ID)));
                reading.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_YEAR)));
                reading.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_MONTH)));
                reading.setElecPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_PREV)));
                reading.setElecCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_CURR)));
                reading.setWaterPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_PREV)));
                reading.setWaterCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_CURR)));
                reading.setPaid(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_PAID)) == 1);
                reading.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_READING_NOTES)));
                list.add(reading);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== دوال الصور ====================
    public long addMeterImage(int tenantId, String imagePath, String type, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_IMAGE_TENANT_ID, tenantId);
        values.put(COL_IMAGE_PATH, imagePath);
        values.put(COL_IMAGE_TYPE, type);
        values.put(COL_IMAGE_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        values.put(COL_IMAGE_NOTES, notes);
        long id = db.insert(TABLE_METER_IMAGES, null, values);
        db.close();
        return id;
    }

    public List<MeterImage> getImagesForTenant(int tenantId) {
        List<MeterImage> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_METER_IMAGES + " WHERE " + COL_IMAGE_TENANT_ID + "=" + tenantId + " ORDER BY " + COL_IMAGE_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                MeterImage img = new MeterImage();
                img.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IMAGE_ID)));
                img.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_IMAGE_TENANT_ID)));
                img.setImagePath(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_PATH)));
                img.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_TYPE)));
                img.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_DATE)));
                img.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMAGE_NOTES)));
                list.add(img);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteMeterImage(int imageId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_METER_IMAGES, COL_IMAGE_ID + "=?", new String[]{String.valueOf(imageId)});
        db.close();
    }

    // ==================== دوال المصروفات (محدثة) ====================
    public long addExpense(int value, String description, int year, int month, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXPENSE_VALUE, value);
        values.put(COL_EXPENSE_DESCRIPTION, description);
        values.put(COL_EXPENSE_YEAR, year);
        values.put(COL_EXPENSE_MONTH, month);
        values.put(COL_EXPENSE_NOTES, notes != null ? notes : "");
        long id = db.insert(TABLE_EXPENSES, null, values);
        db.close();
        return id;
    }

    public List<Expense> getAllExpenses() {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " ORDER BY " + COL_EXPENSE_YEAR + " DESC, " + COL_EXPENSE_MONTH + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Expense e = new Expense();
                e.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_ID)));
                e.setValue(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_VALUE)));
                e.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_DESCRIPTION)));
                e.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_YEAR)));
                e.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_MONTH)));
                e.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_NOTES)));
                list.add(e);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Expense> getExpensesForMonth(int year, int month) {
        List<Expense> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EXPENSES +
                " WHERE " + COL_EXPENSE_YEAR + "=" + year +
                " AND " + COL_EXPENSE_MONTH + "=" + month +
                " ORDER BY " + COL_EXPENSE_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Expense e = new Expense();
                e.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_ID)));
                e.setValue(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_VALUE)));
                e.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_DESCRIPTION)));
                e.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_YEAR)));
                e.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_MONTH)));
                e.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_NOTES)));
                list.add(e);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Expense getExpenseById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_EXPENSES + " WHERE " + COL_EXPENSE_ID + "=?", new String[]{String.valueOf(id)});
        Expense e = null;
        if (cursor.moveToFirst()) {
            e = new Expense();
            e.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_ID)));
            e.setValue(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_VALUE)));
            e.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_DESCRIPTION)));
            e.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_YEAR)));
            e.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_EXPENSE_MONTH)));
            e.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_EXPENSE_NOTES)));
        }
        cursor.close();
        db.close();
        return e;
    }

    public void updateExpense(int id, int value, String description, int year, int month, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_EXPENSE_VALUE, value);
        values.put(COL_EXPENSE_DESCRIPTION, description);
        values.put(COL_EXPENSE_YEAR, year);
        values.put(COL_EXPENSE_MONTH, month);
        values.put(COL_EXPENSE_NOTES, notes != null ? notes : "");
        db.update(TABLE_EXPENSES, values, COL_EXPENSE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deleteExpense(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_EXPENSES, COL_EXPENSE_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getTotalExpensesForMonth(int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_EXPENSE_VALUE + ") FROM " + TABLE_EXPENSES +
                " WHERE " + COL_EXPENSE_YEAR + "=" + year +
                " AND " + COL_EXPENSE_MONTH + "=" + month, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // ==================== دوال المدفوعات ====================
    public long addPayment(int tenantId, int year, int month, int amount, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PAYMENT_TENANT_ID, tenantId);
        values.put(COL_PAYMENT_YEAR, year);
        values.put(COL_PAYMENT_MONTH, month);
        values.put(COL_PAYMENT_AMOUNT, amount);
        values.put(COL_PAYMENT_DATE, date != null ? date : "");
        values.put(COL_PAYMENT_NOTES, notes != null ? notes : "");
        long id = db.insert(TABLE_PAYMENTS, null, values);
        db.close();
        return id;
    }

    public List<Payment> getPaymentsForTenant(int tenantId) {
        List<Payment> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PAYMENTS + " WHERE " + COL_PAYMENT_TENANT_ID + "=" + tenantId + " ORDER BY " + COL_PAYMENT_YEAR + " DESC, " + COL_PAYMENT_MONTH + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Payment p = new Payment();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_ID)));
                p.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_TENANT_ID)));
                p.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_YEAR)));
                p.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_MONTH)));
                p.setAmount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_AMOUNT)));
                p.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_DATE)));
                p.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_NOTES)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public Payment getPayment(int tenantId, int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PAYMENTS + " WHERE " + COL_PAYMENT_TENANT_ID + "=" + tenantId + " AND " + COL_PAYMENT_YEAR + "=" + year + " AND " + COL_PAYMENT_MONTH + "=" + month, null);
        Payment p = null;
        if (cursor.moveToFirst()) {
            p = new Payment();
            p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_ID)));
            p.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_TENANT_ID)));
            p.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_YEAR)));
            p.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_MONTH)));
            p.setAmount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PAYMENT_AMOUNT)));
            p.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_DATE)));
            p.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_PAYMENT_NOTES)));
        }
        cursor.close();
        db.close();
        return p;
    }

    public void updatePayment(int id, int amount, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PAYMENT_AMOUNT, amount);
        values.put(COL_PAYMENT_DATE, date != null ? date : "");
        values.put(COL_PAYMENT_NOTES, notes != null ? notes : "");
        db.update(TABLE_PAYMENTS, values, COL_PAYMENT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public void deletePayment(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PAYMENTS, COL_PAYMENT_ID + "=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int getTotalPaidForTenantMonth(int tenantId, int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PAYMENT_AMOUNT + ") FROM " + TABLE_PAYMENTS +
                " WHERE " + COL_PAYMENT_TENANT_ID + "=" + tenantId +
                " AND " + COL_PAYMENT_YEAR + "=" + year +
                " AND " + COL_PAYMENT_MONTH + "=" + month, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // ==================== دوال الإعدادات (أرقام التواصل) ====================
    public void updateContactNumbers(String complaints, String manager, String guard) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_CONTACT_COMPLAINTS, complaints != null ? complaints : "");
        values.put(COL_CONTACT_MANAGER, manager != null ? manager : "");
        values.put(COL_CONTACT_GUARD, guard != null ? guard : "");
        db.update(TABLE_SETTINGS, values, COL_SETTINGS_ID + "=1", null);
        db.close();
    }

    public String[] getContactNumbers() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_SETTINGS + " WHERE " + COL_SETTINGS_ID + "=1", null);
        String[] contacts = new String[3];
        if (cursor.moveToFirst()) {
            contacts[0] = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_COMPLAINTS));
            contacts[1] = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_MANAGER));
            contacts[2] = cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTACT_GUARD));
        } else {
            contacts[0] = "";
            contacts[1] = "";
            contacts[2] = "";
        }
        cursor.close();
        db.close();
        return contacts;
    }

    // ==================== دوال المتأخرات اليدوية ====================
    public long addManualDebt(int tenantId, int year, int month, int amount, String description) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_DEBT_TENANT_ID, tenantId);
        values.put(COL_DEBT_YEAR, year);
        values.put(COL_DEBT_MONTH, month);
        values.put(COL_DEBT_AMOUNT, amount);
        values.put(COL_DEBT_DESCRIPTION, description != null ? description : "");
        long id = db.insert(TABLE_MANUAL_DEBTS, null, values);
        db.close();
        return id;
    }

    public List<ManualDebt> getAllManualDebtsForTenant(int tenantId) {
        List<ManualDebt> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_MANUAL_DEBTS + " WHERE " + COL_DEBT_TENANT_ID + "=" + tenantId + " ORDER BY " + COL_DEBT_YEAR + " DESC, " + COL_DEBT_MONTH + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                ManualDebt d = new ManualDebt();
                d.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DEBT_ID)));
                d.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DEBT_TENANT_ID)));
                d.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DEBT_YEAR)));
                d.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DEBT_MONTH)));
                d.setAmount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_DEBT_AMOUNT)));
                d.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(COL_DEBT_DESCRIPTION)));
                list.add(d);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public void deleteManualDebt(int debtId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_MANUAL_DEBTS, COL_DEBT_ID + "=?", new String[]{String.valueOf(debtId)});
        db.close();
    }

    public int getTotalManualDebtsForTenant(int tenantId) {
        int total = 0;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_DEBT_AMOUNT + ") FROM " + TABLE_MANUAL_DEBTS + " WHERE " + COL_DEBT_TENANT_ID + "=" + tenantId, null);
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // ==================== دوال المياه (خزان المياه) ====================
    public long addWaterSupply(int amount, String date, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_WATER_AMOUNT, amount);
        values.put(COL_WATER_DATE, date);
        values.put(COL_WATER_NOTES, notes != null ? notes : "");
        long id = db.insert(TABLE_WATER_SUPPLY, null, values);
        db.close();
        return id;
    }

    public List<WaterSupply> getAllWaterSupplies() {
        List<WaterSupply> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WATER_SUPPLY + " ORDER BY " + COL_WATER_DATE + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                WaterSupply w = new WaterSupply();
                w.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_ID)));
                w.setAmount(cursor.getInt(cursor.getColumnIndexOrThrow(COL_WATER_AMOUNT)));
                w.setDate(cursor.getString(cursor.getColumnIndexOrThrow(COL_WATER_DATE)));
                w.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_WATER_NOTES)));
                list.add(w);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int getTotalWaterSupplyForMonth(int year, int month) {
        String monthStr = (month < 10) ? "0" + month : String.valueOf(month);
        String startDate = year + "-" + monthStr + "-01";
        int lastDay = getLastDayOfMonth(year, month);
        String endDate = year + "-" + monthStr + "-" + lastDay;
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_WATER_AMOUNT + ") FROM " + TABLE_WATER_SUPPLY +
                " WHERE " + COL_WATER_DATE + " BETWEEN ? AND ?", new String[]{startDate, endDate});
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    // ==================== دوال أسعار المشتريات ====================
    public void updatePurchasePrices(double waterPrice, double elecPrice, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PRICE_WATER, waterPrice);
        values.put(COL_PRICE_ELEC, elecPrice);
        values.put(COL_PRICE_DATE, new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(new Date()));
        values.put(COL_PRICE_NOTES, notes != null ? notes : "");
        db.insert(TABLE_PURCHASE_PRICES, null, values);
        db.close();
    }

    public double[] getLatestPurchasePrices() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PURCHASE_PRICES + " ORDER BY " + COL_PRICE_ID + " DESC LIMIT 1", null);
        double[] prices = new double[2];
        if (cursor.moveToFirst()) {
            prices[0] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE_WATER));
            prices[1] = cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRICE_ELEC));
        }
        cursor.close();
        db.close();
        return prices;
    }

    // ==================== دوال المشتريات ====================
    public long addPurchase(String type, int quantity, int unitPrice, int totalPrice, int year, int month, String notes) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_PURCHASE_TYPE, type);
        values.put(COL_PURCHASE_QUANTITY, quantity);
        values.put(COL_PURCHASE_UNIT_PRICE, unitPrice);
        values.put(COL_PURCHASE_TOTAL_PRICE, totalPrice);
        values.put(COL_PURCHASE_YEAR, year);
        values.put(COL_PURCHASE_MONTH, month);
        values.put(COL_PURCHASE_NOTES, notes != null ? notes : "");
        long id = db.insert(TABLE_PURCHASES, null, values);
        db.close();
        return id;
    }

    public List<Purchase> getAllPurchases() {
        List<Purchase> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PURCHASES + " ORDER BY " + COL_PURCHASE_YEAR + " DESC, " + COL_PURCHASE_MONTH + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Purchase p = new Purchase();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_ID)));
                p.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_PURCHASE_TYPE)));
                p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_QUANTITY)));
                p.setUnitPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_UNIT_PRICE)));
                p.setTotalPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_TOTAL_PRICE)));
                p.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_YEAR)));
                p.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_MONTH)));
                p.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_PURCHASE_NOTES)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public List<Purchase> getPurchasesForMonth(int year, int month) {
        List<Purchase> list = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_PURCHASES +
                " WHERE " + COL_PURCHASE_YEAR + "=" + year +
                " AND " + COL_PURCHASE_MONTH + "=" + month +
                " ORDER BY " + COL_PURCHASE_ID + " DESC", null);
        if (cursor.moveToFirst()) {
            do {
                Purchase p = new Purchase();
                p.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_ID)));
                p.setType(cursor.getString(cursor.getColumnIndexOrThrow(COL_PURCHASE_TYPE)));
                p.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_QUANTITY)));
                p.setUnitPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_UNIT_PRICE)));
                p.setTotalPrice(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_TOTAL_PRICE)));
                p.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_YEAR)));
                p.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_PURCHASE_MONTH)));
                p.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_PURCHASE_NOTES)));
                list.add(p);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    public int getTotalWaterPurchaseForMonth(int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PURCHASE_QUANTITY + ") FROM " + TABLE_PURCHASES +
                " WHERE " + COL_PURCHASE_TYPE + "='water' AND " + COL_PURCHASE_YEAR + "=" + year +
                " AND " + COL_PURCHASE_MONTH + "=" + month, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public int getTotalElecPurchaseForMonth(int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PURCHASE_QUANTITY + ") FROM " + TABLE_PURCHASES +
                " WHERE " + COL_PURCHASE_TYPE + "='elec' AND " + COL_PURCHASE_YEAR + "=" + year +
                " AND " + COL_PURCHASE_MONTH + "=" + month, null);
        int total = 0;
        if (cursor.moveToFirst()) {
            total = cursor.getInt(0);
        }
        cursor.close();
        db.close();
        return total;
    }

    public double getTotalWaterPurchaseCostForMonth(int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PURCHASE_TOTAL_PRICE + ") FROM " + TABLE_PURCHASES +
                " WHERE " + COL_PURCHASE_TYPE + "='water' AND " + COL_PURCHASE_YEAR + "=" + year +
                " AND " + COL_PURCHASE_MONTH + "=" + month, null);
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        db.close();
        return total;
    }

    public double getTotalElecPurchaseCostForMonth(int year, int month) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT SUM(" + COL_PURCHASE_TOTAL_PRICE + ") FROM " + TABLE_PURCHASES +
                " WHERE " + COL_PURCHASE_TYPE + "='elec' AND " + COL_PURCHASE_YEAR + "=" + year +
                " AND " + COL_PURCHASE_MONTH + "=" + month, null);
        double total = 0;
        if (cursor.moveToFirst()) total = cursor.getDouble(0);
        cursor.close();
        db.close();
        return total;
    }

    // ==================== دوال الاستهلاك والإيرادات ====================
    public int getTotalElectricityConsumptionForMonth(int year, int month) {
        List<Tenant> tenants = getAllTenants();
        int total = 0;
        for (Tenant t : tenants) {
            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            if (reading != null) {
                total += reading.getElecConsumption();
            }
        }
        return total;
    }

    public int getTotalWaterConsumptionForMonth(int year, int month) {
        List<Tenant> tenants = getAllTenants();
        int total = 0;
        for (Tenant t : tenants) {
            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            if (reading != null) {
                total += reading.getWaterConsumption();
            }
        }
        return total;
    }

    public double getTotalElectricityCostForMonth(int year, int month) {
        List<Tenant> tenants = getAllTenants();
        double total = 0;
        for (Tenant t : tenants) {
            double rate = getEffectiveElecRate(t.getId());
            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            if (reading != null) {
                total += reading.getElecConsumption() * rate;
            }
        }
        return total;
    }

    public double getTotalWaterCostForMonth(int year, int month) {
        List<Tenant> tenants = getAllTenants();
        double total = 0;
        for (Tenant t : tenants) {
            double rate = getEffectiveWaterRate(t.getId());
            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            if (reading != null) {
                total += reading.getWaterConsumption() * rate;
            }
        }
        return total;
    }

    // ==================== دوال الأسعار الفعلية ====================
    public double getEffectiveRentPrice(int tenantId) {
        double[] special = getSpecialPrices(tenantId);
        if (special != null) return special[0];
        double[] general = getGeneralPrices();
        return general[0];
    }

    public double getEffectiveCleanPrice(int tenantId) {
        double[] special = getSpecialPrices(tenantId);
        if (special != null) return special[3];
        double[] general = getGeneralPrices();
        return general[3];
    }

    public double getEffectiveWaterRate(int tenantId) {
        double[] special = getSpecialPrices(tenantId);
        if (special != null) return special[1];
        double[] general = getGeneralPrices();
        return general[1];
    }

    public double getEffectiveElecRate(int tenantId) {
        double[] special = getSpecialPrices(tenantId);
        if (special != null) return special[2];
        double[] general = getGeneralPrices();
        return general[2];
    }

    // ==================== دوال الديون ====================
    public double getTotalDebtForTenant(int tenantId) {
        List<MonthlyReading> unpaid = getUnpaidReadingsForTenant(tenantId);
        double total = 0;
        Tenant tenant = null;
        for (Tenant t : getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null) return 0;

        for (MonthlyReading r : unpaid) {
            double waterRate = getEffectiveWaterRate(tenantId);
            double elecRate = getEffectiveElecRate(tenantId);
            double waterCost = r.getWaterConsumption() * waterRate;
            double elecCost = r.getElecConsumption() * elecRate;
            double monthDue = getEffectiveRentPrice(tenantId) + getEffectiveCleanPrice(tenantId) + waterCost + elecCost;
            int paid = getTotalPaidForTenantMonth(tenantId, r.getYear(), r.getMonth());
            total += (monthDue - paid);
        }
        return total;
    }

    public double getTotalDebtForTenantExcludingMonth(int tenantId, int year, int month) {
        List<MonthlyReading> allReadings = getAllReadingsForTenant(tenantId);
        Tenant tenant = null;
        for (Tenant t : getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null) return 0;

        double total = 0;
        for (MonthlyReading r : allReadings) {
            if (r.getYear() == year && r.getMonth() == month) continue;
            double waterRate = getEffectiveWaterRate(tenantId);
            double elecRate = getEffectiveElecRate(tenantId);
            double waterCost = r.getWaterConsumption() * waterRate;
            double elecCost = r.getElecConsumption() * elecRate;
            double monthDue = getEffectiveRentPrice(tenantId) + getEffectiveCleanPrice(tenantId) + waterCost + elecCost;
            int paid = getTotalPaidForTenantMonth(tenantId, r.getYear(), r.getMonth());
            double remaining = monthDue - paid;
            if (remaining > 0) total += remaining;
        }

        double manualDebts = getTotalManualDebtsForTenant(tenantId);
        total += manualDebts;
        return total;
    }

    public List<MonthlyReading> getUnpaidReadingsForTenant(int tenantId) {
        List<MonthlyReading> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_MONTHLY_READINGS +
                        " WHERE " + COL_READING_TENANT_ID + "=" + tenantId,
                null
        );
        if (cursor.moveToFirst()) {
            do {
                MonthlyReading r = new MonthlyReading();
                r.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ID)));
                r.setTenantId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_TENANT_ID)));
                r.setYear(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_YEAR)));
                r.setMonth(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_MONTH)));
                r.setElecPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_PREV)));
                r.setElecCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_ELEC_CURR)));
                r.setWaterPrev(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_PREV)));
                r.setWaterCurr(cursor.getInt(cursor.getColumnIndexOrThrow(COL_READING_WATER_CURR)));
                r.setPaid(false);
                r.setNotes(cursor.getString(cursor.getColumnIndexOrThrow(COL_READING_NOTES)));
                list.add(r);
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }

    // ==================== دوال الفواتير ====================
    public static class InvoiceData {
        public String tenantName;
        public String tenantNumber;
        public String tenantPhone;
        public int year;
        public int month;
        public int elecPrev, elecCurr, elecConsumption;
        public int waterPrev, waterCurr, waterConsumption;
        public double rentPrice, cleanPrice;
        public double waterRate, elecRate;
        public double waterCost, elecCost, rentCost, cleanCost, total;
        public boolean paid;
        public int paidAmount;
        public String notes;
    }

    public InvoiceData getInvoiceData(int tenantId, int year, int month) {
        InvoiceData data = new InvoiceData();
        Tenant tenant = null;
        List<Tenant> tenants = getAllTenants();
        for (Tenant t : tenants) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null) return null;

        data.tenantName = tenant.getName();
        data.tenantNumber = tenant.getTenantNumber();
        data.tenantPhone = tenant.getPhone();

        data.rentPrice = getEffectiveRentPrice(tenantId);
        data.cleanPrice = getEffectiveCleanPrice(tenantId);
        data.waterRate = getEffectiveWaterRate(tenantId);
        data.elecRate = getEffectiveElecRate(tenantId);

        MonthlyReading reading = getMonthlyReading(tenantId, year, month);
        if (reading == null) return null;

        data.year = reading.getYear();
        data.month = reading.getMonth();
        data.elecPrev = reading.getElecPrev();
        data.elecCurr = reading.getElecCurr();
        data.elecConsumption = reading.getElecConsumption();
        data.waterPrev = reading.getWaterPrev();
        data.waterCurr = reading.getWaterCurr();
        data.waterConsumption = reading.getWaterConsumption();
        data.paid = reading.isPaid();
        data.notes = reading.getNotes();

        data.waterCost = data.waterConsumption * data.waterRate;
        data.elecCost = data.elecConsumption * data.elecRate;
        data.rentCost = data.rentPrice;
        data.cleanCost = data.cleanPrice;
        data.total = data.waterCost + data.elecCost + data.rentCost + data.cleanCost;
        data.paidAmount = getTotalPaidForTenantMonth(tenantId, year, month);

        return data;
    }

    // ==================== دوال الملخص الشهري ====================
    public static class MonthlySummary {
        public int year, month;
        public int totalRent, totalClean, totalWater, totalElectric, totalPaid, totalDue;
        public int tenantCount, paidCount, partialCount;
    }

    public MonthlySummary getMonthlySummary(int year, int month) {
        MonthlySummary summary = new MonthlySummary();
        summary.year = year;
        summary.month = month;

        List<Tenant> tenants = getAllTenants();
        summary.tenantCount = tenants.size();
        summary.paidCount = 0;
        summary.partialCount = 0;

        int totalRent = 0, totalClean = 0, totalWater = 0, totalElectric = 0;
        int totalPaid = 0, totalDue = 0;

        for (Tenant t : tenants) {
            int rentPrice = (int) getEffectiveRentPrice(t.getId());
            int cleanPrice = (int) getEffectiveCleanPrice(t.getId());
            double waterRate = getEffectiveWaterRate(t.getId());
            double elecRate = getEffectiveElecRate(t.getId());

            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            double waterCost = 0, elecCost = 0;
            if (reading != null) {
                waterCost = reading.getWaterConsumption() * waterRate;
                elecCost = reading.getElecConsumption() * elecRate;
            }

            double monthDue = rentPrice + cleanPrice + waterCost + elecCost;
            int paid = getTotalPaidForTenantMonth(t.getId(), year, month);

            totalRent += rentPrice;
            totalClean += cleanPrice;
            totalWater += (int) waterCost;
            totalElectric += (int) elecCost;
            totalPaid += paid;
            totalDue += (int) (monthDue - paid);

            if (paid >= monthDue) {
                summary.paidCount++;
            } else {
                summary.partialCount++;
            }
        }

        summary.totalRent = totalRent;
        summary.totalClean = totalClean;
        summary.totalWater = totalWater;
        summary.totalElectric = totalElectric;
        summary.totalPaid = totalPaid;
        summary.totalDue = totalDue;

        return summary;
    }

    // ==================== دوال تفاصيل الديون ====================
    public static class TenantDebtDetails {
        public int tenantId;
        public String tenantName;
        public String tenantNumber;
        public int totalDueForMonth;
        public int paidForMonth;
        public int debtFromPrevious;
        public int totalDebt;
        public boolean isPaid;
    }

    public List<TenantDebtDetails> getAllTenantsDebtDetails(int year, int month) {
        List<TenantDebtDetails> list = new ArrayList<>();
        List<Tenant> tenants = getAllTenants();

        for (Tenant t : tenants) {
            TenantDebtDetails details = new TenantDebtDetails();
            details.tenantId = t.getId();
            details.tenantName = t.getName();
            details.tenantNumber = t.getTenantNumber();

            int rentPrice = (int) getEffectiveRentPrice(t.getId());
            int cleanPrice = (int) getEffectiveCleanPrice(t.getId());
            double waterRate = getEffectiveWaterRate(t.getId());
            double elecRate = getEffectiveElecRate(t.getId());

            MonthlyReading reading = getMonthlyReading(t.getId(), year, month);
            double waterCost = 0, elecCost = 0;
            if (reading != null) {
                waterCost = reading.getWaterConsumption() * waterRate;
                elecCost = reading.getElecConsumption() * elecRate;
            }

            double monthDue = rentPrice + cleanPrice + waterCost + elecCost;
            details.totalDueForMonth = (int) monthDue;

            int paid = getTotalPaidForTenantMonth(t.getId(), year, month);
            details.paidForMonth = paid;

            double previousDebt = getTotalDebtForTenantExcludingMonth(t.getId(), year, month);
            details.debtFromPrevious = (int) previousDebt;

            details.totalDebt = (int) ((monthDue - paid) + previousDebt);
            details.isPaid = (details.totalDebt <= 0);

            list.add(details);
        }
        return list;
    }

    // ==================== دوال مساعدة ====================
    private int getLastDayOfMonth(int year, int month) {
        if (month == 2) {
            if (year % 4 == 0) return 29; else return 28;
        } else if (month == 4 || month == 6 || month == 9 || month == 11) {
            return 30;
        } else {
            return 31;
        }
    }

    // ==================== دوال الإجماليات للمستأجر (لجميع الشهور) ====================
    public int getTotalDueForTenantAllTime(int tenantId) {
        List<MonthlyReading> readings = getAllReadingsForTenant(tenantId);
        int total = 0;
        Tenant tenant = null;
        for (Tenant t : getAllTenants()) {
            if (t.getId() == tenantId) {
                tenant = t;
                break;
            }
        }
        if (tenant == null) return 0;

        for (MonthlyReading r : readings) {
            double waterRate = getEffectiveWaterRate(tenantId);
            double elecRate = getEffectiveElecRate(tenantId);
            double rentPrice = getEffectiveRentPrice(tenantId);
            double cleanPrice = getEffectiveCleanPrice(tenantId);
            double waterCost = r.getWaterConsumption() * waterRate;
            double elecCost = r.getElecConsumption() * elecRate;
            total += (int) (rentPrice + cleanPrice + waterCost + elecCost);
        }
        return total;
    }

    public int getTotalPaidForTenantAllTime(int tenantId) {
        List<Payment> payments = getPaymentsForTenant(tenantId);
        int total = 0;
        for (Payment p : payments) {
            total += p.getAmount();
        }
        return total;
    }

    public int getTotalDebtForTenantAllTime(int tenantId) {
        int due = getTotalDueForTenantAllTime(tenantId);
        int paid = getTotalPaidForTenantAllTime(tenantId);
        int manualDebts = getTotalManualDebtsForTenant(tenantId);
        return (due - paid) + manualDebts;
    }

    // ==================== تحديث بيانات المستأجر ====================
    public void updateTenant(int tenantId, String name, String phone, String whatsapp) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TENANT_NAME, name);
        values.put(COL_TENANT_PHONE, phone);
        values.put(COL_WHATSAPP, whatsapp);
        db.update(TABLE_TENANTS, values, COL_TENANT_ID + "=?", new String[]{String.valueOf(tenantId)});
        db.close();
    }


}