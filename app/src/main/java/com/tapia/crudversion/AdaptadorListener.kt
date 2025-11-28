package com.tapia.crudversion

interface AdaptadorListener {
    fun onEditItemClick(usuario: Usuario)
    fun onDeleteItemClick(usuario: Usuario)
}