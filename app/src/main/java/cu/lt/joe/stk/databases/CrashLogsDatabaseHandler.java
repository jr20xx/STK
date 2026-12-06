package cu.lt.joe.stk.databases;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import androidx.preference.PreferenceManager;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;
import cu.lt.joe.stk.Constants;
import cu.lt.joe.stk.R;
import cu.lt.joe.stk.interfaces.OnCrashLogItemTransactionListener;
import cu.lt.joe.stk.objects.crash_log.CrashLogItem;
import cu.lt.joe.stk.objects.crash_log.CrashLogsByDate;

public class CrashLogsDatabaseHandler extends SQLiteOpenHelper
{
    private static final String DATABASE_NAME = "crash_log.db",
            CRASH_LOGS_TABLE = "crash_logs",
            TABLE_ID_ROW = "ID",
            TABLE_ERROR_TITLE_ROW = "error_title",
            TABLE_ERROR_MESSAGE_ROW = "error_message",
            TABLE_TIMESTAMP_ROW = "timestamp";
    private static final int DATABASE_VERSION = 1;
    private final Context context;
    private OnCrashLogItemTransactionListener onCrashLogItemTransactionListener;

    public CrashLogsDatabaseHandler(Context context)
    {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase sqLiteDatabase)
    {
        sqLiteDatabase.execSQL("CREATE TABLE IF NOT EXISTS " + CRASH_LOGS_TABLE + "(" +
                TABLE_ID_ROW + " INTEGER PRIMARY KEY AUTOINCREMENT," +
                TABLE_ERROR_TITLE_ROW + " TEXT NOT NULL," +
                TABLE_ERROR_MESSAGE_ROW + " TEXT NOT NULL," +
                TABLE_TIMESTAMP_ROW + " INTEGER NOT NULL);");
    }

    @Override
    public void onUpgrade(SQLiteDatabase sqLiteDatabase, int i, int i1)
    {
    }

    public void addLog(String errorTitle, String errorMessage, long timestamp)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(TABLE_ERROR_TITLE_ROW, errorTitle);
        cv.put(TABLE_ERROR_MESSAGE_ROW, errorMessage);
        cv.put(TABLE_TIMESTAMP_ROW, timestamp);
        db.insert(CRASH_LOGS_TABLE, null, cv);
        if (onCrashLogItemTransactionListener != null)
            onCrashLogItemTransactionListener.onCrashLogItemAdded();
    }

    public void deleteLog(CrashLogItem item)
    {
        SQLiteDatabase db = this.getWritableDatabase();
        if (db.delete(CRASH_LOGS_TABLE, TABLE_ID_ROW + "=" + item.getID(), null) > 0 && onCrashLogItemTransactionListener != null)
            onCrashLogItemTransactionListener.onCrashLogItemDeleted(item);
        db.close();
    }

    public ArrayList<CrashLogsByDate> getCrashLogsGroups()
    {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + CRASH_LOGS_TABLE + " ORDER BY " + TABLE_TIMESTAMP_ROW + " DESC;", null);

        int idRowIndex = cursor.getColumnIndex(TABLE_ID_ROW);
        int errorTitleRowIndex = cursor.getColumnIndex(TABLE_ERROR_TITLE_ROW);
        int errorMessageRowIndex = cursor.getColumnIndex(TABLE_ERROR_MESSAGE_ROW);
        int timestampRowIndex = cursor.getColumnIndex(TABLE_TIMESTAMP_ROW);

        ArrayList<CrashLogsByDate> crashLogsByDates = new ArrayList<>();
        ArrayList<CrashLogItem> logs = new ArrayList<>();
        CrashLogsByDate crashLogsByDate;
        String previousFormattedDate = "";
        for (cursor.moveToFirst(); !cursor.isAfterLast(); cursor.moveToNext())
        {
            long currentTimestamp = cursor.getLong(timestampRowIndex);
            String currentFormattedDate = new SimpleDateFormat(PreferenceManager.getDefaultSharedPreferences(context).getString(Constants.SAVED_DATE_FORMAT, context.getResources().getStringArray(R.array.date_formats)[0]), Locale.getDefault()).format(new Date(currentTimestamp));
            if (!currentFormattedDate.equals(previousFormattedDate))
            {
                logs = new ArrayList<>();
                crashLogsByDate = new CrashLogsByDate(currentFormattedDate, logs);
                crashLogsByDates.add(crashLogsByDate);
            }
            logs.add(new CrashLogItem(cursor.getLong(idRowIndex), cursor.getString(errorTitleRowIndex), cursor.getString(errorMessageRowIndex), currentFormattedDate, new SimpleDateFormat("hh:mm:ss a", Locale.getDefault()).format(new Date(currentTimestamp))));
            previousFormattedDate = currentFormattedDate;
        }
        cursor.close();
        return crashLogsByDates;
    }

    public void setOnLogItemTransactionListener(OnCrashLogItemTransactionListener onCrashLogItemTransactionListener)
    {
        this.onCrashLogItemTransactionListener = onCrashLogItemTransactionListener;
    }
}