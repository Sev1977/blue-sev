package android.personal.fixtures.utils;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.net.Uri;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.Iterator;
import java.util.List;

public class DataImporter {
    private final String TAG = DataImporter.class.getSimpleName();

    public DataImporter() {
    }

    private String extractTableName(Uri uri) {
        String PREFIX = "Efstat-export-";
        String tableName = null;
        List<String> segments = uri.getPathSegments();
        for (String segment : segments) {
            int index = segment.indexOf(PREFIX);
            if (index > -1) {
                int lastIndex = segment.lastIndexOf("-");
                tableName = segment.substring(index + PREFIX.length(), lastIndex);
                Log.v(TAG, "Table name found: " + tableName);
                break;
            }
        }

        return tableName;
    }

    public void importFile(final Context context, SQLiteDatabase db, Uri uri) {
        try {
            String json = readJsonFile(context, uri);
            String tableName = extractTableName(uri);
            importJson(db, tableName, json);
        } catch (IOException | JSONException e) {
            throw new RuntimeException(e);
        }
    }

    private String readJsonFile(Context context, Uri uri)
            throws IOException {
        StringBuilder sb = new StringBuilder();

        try (InputStream is = context.getContentResolver().openInputStream(uri);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is))) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }

        return sb.toString();
    }

    private void importJson(SQLiteDatabase db, String tableName, String jsonString)
            throws JSONException {

        JSONArray array = new JSONArray(jsonString);

        db.beginTransaction();

        try {
            for (int i = 0; i < array.length(); i++) {

                JSONObject obj = array.getJSONObject(i);

                ContentValues values = new ContentValues();

                Iterator<String> keys = obj.keys();
                while (keys.hasNext()) {
                    String key = keys.next();
                    values.put(key, obj.getString(key));
                }

                db.insert(tableName, null, values);
            }

            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }
}
