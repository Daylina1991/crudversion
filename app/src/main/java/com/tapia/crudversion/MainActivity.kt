package com.tapia.crudversion

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.room.Room
import com.tapia.crudversion.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), AdaptadorListener {

    private lateinit var binding: ActivityMainBinding

    private lateinit var room: DBusuario
    private lateinit var adaptador: AdaptadorUsuarios

    private var listaUsuarios: MutableList<Usuario> = mutableListOf()
    private lateinit var usuario: Usuario


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // --- RecyclerView ---
        binding.rvUsuarios.layoutManager = LinearLayoutManager(this)

        // --- ROOM ---
        room = Room.databaseBuilder(
            applicationContext,
            DBusuario::class.java,
            "DBusuario"
        ).build()

        // CARGAR DATOS
        obtenerUsuarios(room)

        // --- BOTÓN AGREGAR / ACTUALIZAR ---
        binding.btnUpdate.setOnClickListener {

            if (binding.etUsuario.text.isNullOrEmpty() ||
                binding.etPais.text.isNullOrEmpty()
            ) {
                Toast.makeText(this, "Debe completar todos los campos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val textoBoton = binding.btnUpdate.text.toString()

            if (textoBoton.equals("agregar", ignoreCase = true)) {

                val nuevoUsuario = Usuario(
                    binding.etUsuario.text.toString().trim(),
                    binding.etPais.text.toString().trim()
                )

                agregarUsuario(room, nuevoUsuario)

            } else if (textoBoton.equals("actualizar", ignoreCase = true)) {

                if (::usuario.isInitialized) {
                    usuario.pais = binding.etPais.text.toString().trim()
                    actualizarUsuario(room, usuario)
                } else {
                    Toast.makeText(this, "No hay usuario para actualizar", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    // -------------------------
    //       OBTENER LISTA
    // -------------------------
    private fun obtenerUsuarios(room: DBusuario) {
        lifecycleScope.launch {
            listaUsuarios = room.daoUsuario().obtenerUsuario()
            adaptador = AdaptadorUsuarios(listaUsuarios, this@MainActivity)
            binding.rvUsuarios.adapter = adaptador
        }
    }

    // -------------------------
    //     AGREGAR USUARIO
    // -------------------------
    private fun agregarUsuario(room: DBusuario, usuario: Usuario) {
        lifecycleScope.launch {
            room.daoUsuario().agregarUsuario(usuario)
            obtenerUsuarios(room)
            limpiarCampos()
        }
    }

    // -------------------------
    //     ACTUALIZAR USUARIO
    // -------------------------
    private fun actualizarUsuario(room: DBusuario, usuario: Usuario) {
        lifecycleScope.launch {
            room.daoUsuario().actualizarUsuario(usuario.usuario, usuario.pais)
            obtenerUsuarios(room)
            limpiarCampos()
        }
    }

    // -------------------------
    //   LIMPIAR CAMPOS
    // -------------------------
    private fun limpiarCampos() {
        binding.etUsuario.setText("")
        binding.etPais.setText("")

        if (binding.btnUpdate.text.toString().equals("actualizar", ignoreCase = true)) {
            binding.btnUpdate.text = "agregar"
            binding.etUsuario.isEnabled = true
        }
    }

    // -------------------------
    //   EDITAR CLICK
    // -------------------------
    override fun onEditItemClick(usuario: Usuario) {
        binding.btnUpdate.text = "actualizar"
        binding.etUsuario.isEnabled = false
        this.usuario = usuario

        binding.etUsuario.setText(usuario.usuario)
        binding.etPais.setText(usuario.pais)
    }

    // -------------------------
    //   BORRAR CLICK
    // -------------------------
    override fun onDeleteItemClick(usuario: Usuario) {
        lifecycleScope.launch {
            room.daoUsuario().borrarUsuario(usuario.usuario)
            obtenerUsuarios(room)
        }
    }
}
