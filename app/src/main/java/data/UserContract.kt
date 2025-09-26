package com.triptide3.app.data

import android.provider.BaseColumns

object UserContract {

    object UserEntry : BaseColumns {
        const val TABLE_NAME = "users"
        const val COLUMN_ID = BaseColumns._ID
        const val COLUMN_NAME = "name"
        const val COLUMN_EMAIL = "email"
        const val COLUMN_PASSWORD_HASH = "password_hash"
        const val COLUMN_CREATED_AT = "created_at"

        // Table creation SQL (email must be unique)
        const val SQL_CREATE_TABLE = """
            CREATE TABLE $TABLE_NAME (
                $COLUMN_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COLUMN_NAME TEXT NOT NULL,
                $COLUMN_EMAIL TEXT NOT NULL UNIQUE,
                $COLUMN_PASSWORD_HASH TEXT NOT NULL,
                $COLUMN_CREATED_AT INTEGER NOT NULL
            );
        """

        // Helpful index on email for quick lookups
        const val SQL_CREATE_INDEX_EMAIL = """
            CREATE INDEX IF NOT EXISTS idx_${TABLE_NAME}_email
            ON $TABLE_NAME($COLUMN_EMAIL);
        """

        const val SQL_DROP_TABLE = "DROP TABLE IF EXISTS $TABLE_NAME"
    }
}
