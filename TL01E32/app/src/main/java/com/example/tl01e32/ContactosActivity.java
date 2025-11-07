package com.example.tl01e32;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ContactosActivity extends AppCompatActivity {

    ListView listView;
    ContactosDBHelper db;
    ContactAdapter adapter;
    List<Contacto> contactos;
    SearchView searchView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contactos);

        listView = findViewById(R.id.listView);
        searchView = findViewById(R.id.searchView);

        db = new ContactosDBHelper(this);
        contactos = db.getAllContactos();
        adapter = new ContactAdapter(this, contactos);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener((parent, view, position, id) -> {
            Contacto c = (Contacto) adapter.getItem(position);
            mostrarOpciones(c);
        });

        setupSearch();
    }

    private void setupSearch() {
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                filter(newText);
                return true;
            }
        });
    }

    private void filter(String q) {
        if (q == null || q.trim().isEmpty()) {
            adapter.updateList(db.getAllContactos());
            return;
        }
        q = q.toLowerCase();
        List<Contacto> all = db.getAllContactos();
        List<Contacto> filtered = new ArrayList<>();
        for (Contacto c: all) {
            if (c.getNombre().toLowerCase().contains(q) || c.getPais().toLowerCase().contains(q) || c.getTelefono().contains(q)) {
                filtered.add(c);
            }
        }
        adapter.updateList(filtered);
    }

    private void mostrarOpciones(Contacto c) {
        String[] opciones = {"Llamar", "Actualizar", "Eliminar", "Compartir", "Ver imagen"};
        new AlertDialog.Builder(this)
                .setTitle(c.getNombre())
                .setItems(opciones, (dialog, which) -> {
                    switch (which) {
                        case 0:
                            Intent i = new Intent(ContactosActivity.this, LlamarActivity.class);
                            i.putExtra("telefono", c.getTelefono());
                            i.putExtra("nombre", c.getNombre());
                            startActivity(i);
                            break;
                        case 1:
                            mostrarDialogActualizar(c);
                            break;
                        case 2:
                            confirmarYEliminar(c);
                            break;
                        case 3:
                            compartirContacto(c);
                            break;
                        case 4:
                            verImagen(c);
                            break;
                    }
                }).show();
    }

    private void compartirContacto(Contacto c) {
        String texto = "Contacto:\nNombre: " + c.getNombre() + "\nTel: " + c.getTelefono() + "\nPais: " + c.getPais() + "\nNota: " + c.getNota();
        Intent send = new Intent(Intent.ACTION_SEND);
        send.setType("text/plain");
        send.putExtra(Intent.EXTRA_TEXT, texto);
        startActivity(Intent.createChooser(send, "Compartir contacto"));
    }

    private void verImagen(Contacto c) {
        if (c.getImagenUri() == null || c.getImagenUri().isEmpty()) {
            Toast.makeText(this, "No hay imagen", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent i = new Intent();
        i.setAction(Intent.ACTION_VIEW);
        i.setDataAndType(Uri.parse(c.getImagenUri()), "image/*");
        startActivity(i);
    }

    private void confirmarYEliminar(Contacto c) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar")
                .setMessage("¿Eliminar contacto " + c.getNombre() + "?")
                .setPositiveButton("Sí", (dialog, which) -> {
                    db.deleteContacto(c.getId());
                    refreshList();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void mostrarDialogActualizar(Contacto c) {
        UpdateContactoDialog dialog = new UpdateContactoDialog(this, c, updated -> {
            db.updateContacto(updated);
            refreshList();
        });
        dialog.show();
    }

    private void refreshList() {
        contactos = db.getAllContactos();
        adapter.updateList(contactos);
    }
}
