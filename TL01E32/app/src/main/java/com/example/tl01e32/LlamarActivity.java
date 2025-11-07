package com.example.tl01e32;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

public class LlamarActivity extends AppCompatActivity {

    TextView tvNombre, tvNumero;
    Button btnLlamar;
    String telefono, nombre;
    static final int REQ_CALL = 111;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_llamar);

        tvNombre = findViewById(R.id.tvNombre);
        tvNumero = findViewById(R.id.tvNumero);
        btnLlamar = findViewById(R.id.btnLlamar);

        Intent i = getIntent();
        nombre = i.getStringExtra("nombre");
        telefono = i.getStringExtra("telefono");

        tvNombre.setText(nombre);
        tvNumero.setText(telefono);

        btnLlamar.setOnClickListener(v -> {
            new AlertDialog.Builder(LlamarActivity.this)
                    .setTitle("Confirmar llamada")
                    .setMessage("¿Desea llamar a " + nombre + " (" + telefono + ")?")
                    .setPositiveButton("Sí", (dialog, which) -> iniciarLlamada())
                    .setNegativeButton("No", null)
                    .show();
        });
    }

    private void iniciarLlamada() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, REQ_CALL);
            return;
        }
        Intent call = new Intent(Intent.ACTION_CALL);
        call.setData(Uri.parse("tel:" + telefono));
        startActivity(call);
    }
}
