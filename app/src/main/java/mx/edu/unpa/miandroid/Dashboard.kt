package mx.edu.unpa.miandroid

import android.content.Intent
import android.os.Bundle
import android.content.SharedPreferences
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import mx.edu.unpa.miandroid.adapter.UsuarioAdapter
import mx.edu.unpa.miandroid.client.RetrofitClient
import mx.edu.unpa.miandroid.model.Usuario
import retrofit2.Call
import retrofit2.Response

class Dashboard : AppCompatActivity() {

    lateinit var prefs: SharedPreferences
    lateinit var recycler: RecyclerView
    lateinit var adapter: UsuarioAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        prefs = getSharedPreferences("sesion", MODE_PRIVATE)
        //val usuario = prefs.getString(pO= "usuario", p1 = null)

        //val usuario = intent.getStringExtra("usuario")
        //val contrasena = intent.getStringExtra("contrasena")
        //
        recycler = findViewById(R.id.recyclerUsers)
        adapter = UsuarioAdapter(emptyList())

        recycler.layoutManager = LinearLayoutManager(this)
        recycler.adapter = adapter

        cargarUsuarios()
    }

    fun cargarUsuarios(){
        super.onResume()
        RetrofitClient.instance.getUsuario().enqueue(object : retrofit2.Callback<List<Usuario>>{
            override fun onResponse(
                call: Call<List<Usuario>?>,
                response: Response<List<Usuario>?>
            ){

                if(response.isSuccessful){
                    Log.d("RETROFIT", "Conexion exitosa!!")

                    //val lista = response.body()
                    var listaUsuarios = response.body() ?: emptyList()
                    adapter.actualizarLista(listaUsuarios)
                    Toast.makeText(this@Dashboard,
                        "Total usuarios: ${listaUsuarios.size}", Toast.LENGTH_LONG).show()
                    }


                }
            override fun onFailure(call: Call<List<Usuario>?>, t: Throwable){
                //Log.e("RETROFI", "Fallo: ${t.message}")
                Toast.makeText(this@Dashboard,
                    "Error: ${t.message}", Toast.LENGTH_LONG).show()
                t.printStackTrace()
            }

        })
    }

    override fun onStart(){
        super.onStart()
    }

    override fun onResume() {
        super.onResume()

        val usuario = prefs.getString("usuario", null)
        Toast.makeText(this, "Bienvenido: " + usuario, Toast.LENGTH_LONG).show()

    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true

        //return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId){
            R.id.action_config->{
                Toast.makeText(this, "Configuracion", Toast.LENGTH_LONG).show()
                true
            }
            R.id.action_logout->{
                //Toast.makeText(this, "Cerrar sesion", Toast.LENGTH_LONG).show()
                prefs = getSharedPreferences("sesion", MODE_PRIVATE)
                prefs.edit().clear().apply()

                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
                finish()

                true
            }

            else -> super.onOptionsItemSelected(item)
        }

        //return super.onOptionsItemSelected(item)
    }
}