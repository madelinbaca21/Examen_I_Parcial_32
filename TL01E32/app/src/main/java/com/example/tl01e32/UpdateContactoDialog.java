package com.example.tl01e32;

import android.app.Dialog;
import android.content.Context;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import androidx.annotation.NonNull;

public class UpdateContactoDialog extends Dialog {

    public interface UpdateCallback {
        void onUpdated(Contacto contacto);
    }

    UpdateCallback callback;
    Contacto contacto;

    EditText etPais, etNombre, etTelefono, etNota;
    ImageView ivImagen;
    Button btnSave, btnCancel;

    public UpdateContactoDialog(@NonNull Context context, Contacto c, UpdateCallback callback) {
        super(context);
        this.contacto = c;
        this.callback = callback;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_update_contact);

        etPais = findViewById(R.id.etUpPais);
        etNombre = findViewById(R.id.etUpNombre);
        etTelefono = findViewById(R.id.etUpTelefono);
        etNota = findViewById(R.id.etUpNota);
        ivImagen = findViewById(R.id.ivUpImagen);
        btnSave = findViewById(R.id.btnUpSave);
        btnCancel = findViewById(R.id.btnUpCancel);

        etPais.setText(contacto.getPais());
        etNombre.setText(contacto.getNombre());
        etTelefono.setText(contacto.getTelefono());
        etNota.setText(contacto.getNota());
        if (contacto.getImagenUri() != null && !contacto.getImagenUri().isEmpty()) {
            ivImagen.setImageURI(Uri.parse(contacto.getImagenUri()));
        }

        btnSave.setOnClickListener(v -> {
            String pais = etPais.getText().toString().trim();
            String nombre = etNombre.getText().toString().trim();
            String telefono = etTelefono.getText().toString().trim();
            String nota = etNota.getText().toString().trim();

            if (pais.isEmpty() || nombre.isEmpty() || telefono.isEmpty()) {
                return;
            }
            contacto.setPais(pais);
            contacto.setNombre(nombre);
            contacto.setTelefono(telefono);
            contacto.setNota(nota);

            callback.onUpdated(contacto);
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());
    }
}
