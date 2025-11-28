package com.tapia.crudversion

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.Room


@Database(entities = [Usuario::class], version = 1, exportSchema = false)
abstract class DBusuario: RoomDatabase() {
    abstract fun daoUsuario(): DaoUsuario
}
