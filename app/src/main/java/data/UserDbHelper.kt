package data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.triptide3.app.data.UserContract.UserEntry

class UserDbHelper(context: Context) :
    SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(UserEntry.SQL_CREATE_TABLE)
        db.execSQL(UserEntry.SQL_CREATE_INDEX_EMAIL)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // For now, simplest strategy
        db.execSQL(UserEntry.SQL_DROP_TABLE)
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "triptide_users.db"
        private const val DATABASE_VERSION = 1
    }
}
