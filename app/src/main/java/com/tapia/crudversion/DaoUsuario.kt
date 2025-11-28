package com.tapia.crudversion

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Delete
import androidx.room.Query
import androidx.room.OnConflictStrategy
import androidx.room.Update

//metodos
@Dao
interface DaoUsuario {

    @Query("SELECT * FROM usuarios")
    suspend fun obtenerUsuario():MutableList<Usuario>

    @Insert
    suspend fun agregarUsuario(usuario: Usuario)

    @Query("UPDATE usuarios SET pais = :pais WHERE usuario = :" +
            "" +
            "usuario")
    suspend fun actualizarUsuario(usuario: String, pais : String)

    @Query("DELETE FROM usuarios WHERE usuario = :usuario")
    suspend fun borrarUsuario(usuario: String)

}