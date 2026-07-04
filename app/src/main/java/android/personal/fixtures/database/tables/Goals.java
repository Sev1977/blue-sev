package android.personal.fixtures.database.tables;

import android.database.sqlite.SQLiteDatabase;
import android.provider.BaseColumns;

/**
 *
 */
public class Goals
{
    public static final String TABLE_NAME = "goals";

    public static final String COL_NAME_FIXTURE_ID = "fixture_id";
    public static final String COL_NAME_PLAYER_ID = "player_id";
    public static final String COL_NAME_IS_PENALTY = "penalty";
    public static final String COL_NAME_IS_ET_GOAL = "is_ET_goal";

    public static final int COL_ID_FIXTURE_ID = 1;
    public static final int COL_ID_PLAYER_ID = 2;
    public static final int COL_ID_PENALTY = 3;

    public static void createTable(final SQLiteDatabase database)
    {
        final String createTable = "CREATE TABLE " + TABLE_NAME + "(" +
                BaseColumns._ID + " INTEGER PRIMARY KEY, " +
                COL_NAME_FIXTURE_ID + " INTEGER NOT NULL, " +
                COL_NAME_PLAYER_ID + " INTEGER NOT NULL, " +
                COL_NAME_IS_PENALTY + " INTEGER DEFAULT 0, " +
                COL_NAME_IS_ET_GOAL + " INTEGER DEFAULT 0, " +
                "FOREIGN KEY (" + COL_NAME_FIXTURE_ID + ")" +
                "REFERENCES " + Fixtures.TABLE_NAME + " (" + BaseColumns._ID + "), " +
                "FOREIGN KEY (" + COL_NAME_PLAYER_ID + ")" +
                "REFERENCES " + Players.TABLE_NAME + " (" + BaseColumns._ID + "))";

        database.execSQL(createTable);
    }
}
