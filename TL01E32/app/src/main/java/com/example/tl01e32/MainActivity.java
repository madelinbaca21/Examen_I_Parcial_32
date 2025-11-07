package com.example.tl01e32;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class MainActivity extends AppCompatActivity {

    EditText etPais, etNombre, etTelefono, etNota;
    ImageView ivImagen;
    Button btnGuardar, btnVerLista;
    String selectedImageUri = "";
    ContactosDBHelper db;

    ActivityResultLauncher<Intent> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etPais = findViewById(R.id.etPais);
        etNombre = findViewById(R.id.etNombre);
        etTelefono = findViewById(R.id.etTelefono);
        etNota = findViewById(R.id.etNota);
        ivImagen = findViewById(R.id.ivImagen);
        btnGuardar = findViewById(R.id.btnGuardar);
        btnVerLista = findViewById(R.id.btnVerLista);

        db = new ContactosDBHelper(this);

        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        if (uri != null) {
                            selectedImageUri = uri.toString();
                            ivImagen.setImageURI(uri);
                        }
                    }
                });

        ivImagen.setOnClickListener(v -> {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 100);
            } else {
                pickImage();
            }
        });

        btnGuardar.setOnClickListener(v -> guardarContacto());
        btnVerLista.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, ContactosActivity.class)));
    }

    private void pickImage() {
        Intent i = new Intent(Intent.ACTION_PICK);
        i.setType("image/*");
        pickImageLauncher.launch(i);
    }

    private void guardarContacto() {
        String pais = etPais.getText().toString().trim();
        String nombre = etNombre.getText().toString().trim();
        String telefono = etTelefono.getText().toString().trim();
        String nota = etNota.getText().toString().trim();

        if (pais.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Campos faltantes")
                    .setMessage("Pais, Nombre y Teléfono son obligatorios.")
                    .setPositiveButton("OK", null)
                    .show();
            return;
        }

        if (!nombre.matches("^[A-Za-zÁÉÍÓÚáéíóúñÑ ]{2,50}$")) {
            etNombre.setError("Nombre inválido");
            return;
        }

        if (!telefono.matches("^[0-9]{8}$")) {
            etTelefono.setError("Teléfono debe tener 8 dígitos.");
            return;
        }

        Contacto c = new Contacto(pais, nombre, telefono, nota, selectedImageUri);
        long id = db.addContacto(c);
        if (id > 0) {
            Toast.makeText(this, "Contacto guardado", Toast.LENGTH_SHORT).show();
            limpiarCampos();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    private void limpiarCampos() {
        etPais.setText("");
        etNombre.setText("");
        etTelefono.setText("");
        etNota.setText("");
        ivImagen.setImageResource(R.drawable.ic_person_placeholder);
        selectedImageUri = "";
    }
}
