/*
 * blue-sev
 * DataExporter
 * 14/08/2023
 */

package android.personal.fixtures.utils;

import android.app.Activity;
import android.app.ProgressDialog;
import android.database.Cursor;
import android.net.Uri;
import android.os.AsyncTask;
import android.personal.fixtures.database.Database;
import android.personal.fixtures.database.tables.Fixtures;
import android.support.v4.provider.DocumentFile;
import android.util.Base64;
import android.util.Log;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.IOException;
import java.io.OutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;

public class DataExporter extends AsyncTask<Void, Void, Void> {
    private final String TAG = DataExporter.class.getSimpleName();

    private final WeakReference<Activity> mActivityWeakReference;
    private final Database mDatabase;
    private final Uri mChosenUri;
    private ProgressDialog mProgressDialog;
    private long mShowTime;

    public DataExporter(final Activity callingActivity, Uri uri) {
        mActivityWeakReference = new WeakReference<>(callingActivity);
        mDatabase = Database.getInstance(callingActivity.getApplicationContext());
        mChosenUri = uri;
    }

    @Override
    protected void onPreExecute() {
        super.onPreExecute();
        showProgressDialog();
    }

    @Override
    protected Void doInBackground(final Void... voids) {
        for (String tableName : Database.ALL_TABLE_NAMES) {
            // Create the JSON from the Cursor for this table.
            Cursor records = mDatabase.getAllRecords(tableName, "");
            String json = cursorToJson(tableName, records);

            // Create a JSON file and write the strings to it.
            String fileName =
                    "Efstat-export-" + tableName + "-" + (System.currentTimeMillis() / 1000) + ".json";
            DocumentFile file = createFileInDirectory(fileName);
            if (file != null) {
                writeTextToFile(file.getUri(), json);
            } else {
                Log.e(TAG, "File: " + fileName + " failed");
            }

            // Check the file exists
            if (file != null && file.exists()) {
                Log.v(TAG, "File: " + file.getName() + " created");
            }
        }
        return null;
    }

    @Override
    protected void onPostExecute(final Void param) {
        super.onPostExecute(param);
        hideProgressDialog();
    }

    private void showProgressDialog() {
        mShowTime = System.currentTimeMillis();
        mProgressDialog = new ProgressDialog(mActivityWeakReference.get());
        mProgressDialog.setIndeterminate(true);
        mProgressDialog.setMessage("Exporting...");
        mProgressDialog.show();
    }

    private void hideProgressDialog() {
        if (mProgressDialog != null) {
            while (System.currentTimeMillis() < (mShowTime + 1000)) {
            }
            mProgressDialog.dismiss();
            mProgressDialog = null;
        }
    }

    private static String cursorToJson(final String tableName, Cursor cursor) {
        JSONArray jsonArray = new JSONArray();
        try {
            if (cursor != null && cursor.moveToFirst()) {
                do {
                    JSONObject jsonObject = new JSONObject();

                    for (int i = 0; i < cursor.getColumnCount(); i++) {
                        String columnName = cursor.getColumnName(i);

                        // Replace 'name' for 'timestamp' in the Fixtures table.
                        if (tableName.equals(Fixtures.TABLE_NAME)
                                && columnName.equals(Fixtures.COL_NAME_DATE)) {
                            columnName = Fixtures.COL_NAME_TIMESTAMP;
                        }

                        switch (cursor.getType(i)) {
                            case Cursor.FIELD_TYPE_NULL:
                                jsonObject.put(columnName, JSONObject.NULL);
                                break;

                            case Cursor.FIELD_TYPE_INTEGER:
                                jsonObject.put(columnName, cursor.getLong(i));
                                break;

                            case Cursor.FIELD_TYPE_FLOAT:
                                jsonObject.put(columnName, cursor.getDouble(i));
                                break;

                            case Cursor.FIELD_TYPE_STRING:
                                jsonObject.put(columnName, cursor.getString(i));
                                break;

                            case Cursor.FIELD_TYPE_BLOB:
                                jsonObject.put(columnName,
                                        Base64.encodeToString(cursor.getBlob(i), Base64.NO_WRAP));
                                break;
                        }
                    }

                    jsonArray.put(jsonObject);
                } while (cursor.moveToNext());
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return jsonArray.toString();
    }

    private DocumentFile createFileInDirectory(String fileName) {
        DocumentFile directory =
                DocumentFile.fromTreeUri(mActivityWeakReference.get(), mChosenUri);

        if (directory == null) {
            return null;
        }

        return directory.createFile("application/json", fileName);
    }

    private void writeTextToFile(Uri fileUri, String text) {
        try (OutputStream os =
                     mActivityWeakReference.get().getContentResolver().openOutputStream(fileUri)) {

            if (os != null) {
                os.write(text.getBytes(StandardCharsets.UTF_8));
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
