package com.example.eatik.ui

import android.R
import android.annotation.SuppressLint
import android.net.Uri
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavController
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.navOptions
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.navigateUp
import androidx.navigation.ui.setupActionBarWithNavController
import androidx.navigation.ui.setupWithNavController
import com.bumptech.glide.Glide
import com.example.eatik.databinding.ActivityMainBinding
import com.example.eatik.databinding.AddmenudialogBinding
import com.example.eatik.retrofit.ApiConfig
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var navController: NavController
    private lateinit var appBarConfiguration: AppBarConfiguration
    private val apiService by lazy { ApiConfig.getApiService() }
    private var selectedImageUri: Uri? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setNavController()
        setupToolbar()
        setupBar()
        setupNavigationUI()
        setupDrawerHeader("https://i.pinimg.com/736x/6c/39/68/6c396835c31c6f3cb7680fedf5268a00.jpg")
        setupBottomNav()

        binding.btnFabAdd.setOnClickListener {
            showCreateMenuDialog()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showCreateMenuDialog() {
        val dialogview = AddmenudialogBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogview.root)
            .create()

        dialog.show()

//        SETUP DROPDOWN KATEGORI
        val listKategori = arrayOf("MAKANAN", "MINUMAN")
        val adapterKategori = ArrayAdapter(this, R.layout.simple_list_item_1, listKategori)
        dialogview.actvKategori.setAdapter(adapterKategori)


        val listStatus = arrayOf("HABIS", "TERSEDIA")
        val adapterStatus = ArrayAdapter(this, R.layout.simple_list_item_1, listStatus)
        dialogview.actvStatus.setAdapter(adapterStatus)

        dialogview.btnPilihFoto.setOnClickListener {
            imagePickerLauncher.launch("image/*")
            currentDialogBinding = dialogview
        }

        dialogview.btnKirim.setOnClickListener {
            val nama = dialogview.etNama.text.toString()
            val harga = dialogview.etHarga.text.toString()
            val deskripsi = dialogview.etDeskripsi.text.toString()
            val kategori = dialogview.actvKategori.text.toString()
            val status = dialogview.actvStatus.text.toString()



            when {
                nama.isEmpty() -> dialogview.etNama.error = "Masukkan Nama"
                harga.isEmpty() -> dialogview.etHarga.error = "Masukkan Harga"
                deskripsi.isEmpty() -> dialogview.etDeskripsi.error = "Masukkan Deskripsi"
                kategori.isEmpty() -> dialogview.actvKategori.error = "Pilih Kategori"
                status.isEmpty() -> dialogview.actvStatus.error = "Pilih Status"
                else -> {

                    if (selectedImageUri == null) {
                        Toast.makeText(this, "Pilh foto dulu", Toast.LENGTH_SHORT).show()
                        return@setOnClickListener
                    }

                    val file = uriToFile(selectedImageUri!!)
                    val requestFile = file.asRequestBody("image/*".toMediaTypeOrNull())

                    val fotoPart = MultipartBody.Part.createFormData(
                        "foto",
                        file.name,
                        requestFile
                    )

                    dialogview.btnKirim.isEnabled = false
                    dialogview.btnKirim.text = "Mengirim..."

                    lifecycleScope.launch {
                        try {

                            val response = apiService.createMenu(
                                nama.toRequestBody("text/plain".toMediaTypeOrNull()),
                                harga.toRequestBody("text/plain".toMediaTypeOrNull()),
                                deskripsi.toRequestBody("text/plain".toMediaTypeOrNull()),
                                kategori.toRequestBody("text/plain".toMediaTypeOrNull()),
                                status.toRequestBody("text/plain".toMediaTypeOrNull()),
                                fotoPart
                            )

                            if (response.isSuccessful) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Berhasil tambah menu",
                                    Toast.LENGTH_SHORT
                                ).show()

                                val createdMenu = response.body()
                                Toast.makeText(this@MainActivity, "Menu ${createdMenu?.nama} berhasil ditambahkan", Toast.LENGTH_SHORT).show()
                                dialog.dismiss()
                                navController.navigate(
                                    com.example.eatik.R.id.homeFragment, null,
                                    navOptions {
                                        popUpTo(com.example.eatik.R.id.homeFragment) {
                                            inclusive = true
                                        }
                                    }) //ini akan memicu home setelah si user refresh

                            } else {
                                dialogview.btnKirim.isEnabled = true
                                dialogview.btnKirim.text = "Kirim"
                                Toast.makeText(
                                    this@MainActivity,
                                    "Gagal tambah menu",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                        } catch (e: Exception) {
                            dialogview.btnKirim.isEnabled = true
                            dialogview.btnKirim.text = "Kirim"

                            Toast.makeText(this@MainActivity, e.message, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                }
            }
        }

    private val imagePickerLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            uri?.let {
                selectedImageUri = it
                currentDialogBinding?.let { binding ->
                    Glide.with(this@MainActivity)
                        .load(it)
                        .centerCrop()
                        .placeholder(com.example.eatik.R.drawable.ic_progress)
                        .into(binding.ivFoto)
                }
            }
    }

    private var currentDialogBinding: AddmenudialogBinding? = null

    private fun uriToFile(uri : Uri): File {
        val inputStream = contentResolver.openInputStream(uri)
        val file = File(cacheDir, "temp_image.jpg")
        val outputStream = file.outputStream()

        inputStream?.copyTo(outputStream)

        inputStream?.close()
        outputStream.close()

        return file
    }

    private fun setNavController() {
        val navHostFragment = supportFragmentManager
            .findFragmentById(com.example.eatik.R.id.nav_host_fragment) as NavHostFragment

        navController = navHostFragment.navController
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupBar() {
        appBarConfiguration = AppBarConfiguration(
            topLevelDestinationIds = setOf(
                com.example.eatik.R.id.homeFragment,
                com.example.eatik.R.id.profileFragment,
                com.example.eatik.R.id.logoutFragment
            ), drawerLayout = binding.drawerLayout
        )

        setupActionBarWithNavController(navController, appBarConfiguration)
    }

    private fun setupNavigationUI() {
        binding.navView.setupWithNavController(navController)
    }

    override fun onSupportNavigateUp(): Boolean {
        return navController.navigateUp(appBarConfiguration) || super.onSupportNavigateUp()
    }

    private fun setupDrawerHeader(url: String) {
        val navigationView = binding.navView
        val headerView = navigationView.getHeaderView(0)
        val ivProfile = headerView.findViewById<ImageView>(com.example.eatik.R.id.iv_profile)

        Glide.with(this)
            .load(url)
            .placeholder(com.example.eatik.R.drawable.ic_progress)
            .circleCrop()
            .into(ivProfile)
    }

    private fun setupBottomNav() {
        binding.bottomNav.setupWithNavController(navController)
    }
}