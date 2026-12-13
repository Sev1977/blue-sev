package android.personal.fixtures.utils;

import android.app.Activity;
import android.os.AsyncTask;
import android.personal.fixtures.database.Database;

import java.lang.ref.WeakReference;

public class DataImporter extends AsyncTask<Void, Void, Void> {
    private final String TAG = DataImporter.class.getSimpleName();
    private final WeakReference<Activity> mActivityWeakReference;
    private final String mDirectoryName;
    private final Database mDatabase;

    public DataImporter(final Activity callingActivity, String dirName) {
        mActivityWeakReference = new WeakReference<>(callingActivity);
        mDatabase = Database.getInstance(callingActivity.getApplicationContext());
        mDirectoryName = dirName;
    }

    @Override
    protected Void doInBackground(Void... voids) {
        /* TODO */

        return null;
    }
}
