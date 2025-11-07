package com.example.tl01e32;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.List;

public class ContactAdapter extends BaseAdapter {
    private Context ctx;
    private List<Contacto> lista;
    private LayoutInflater inflater;

    public ContactAdapter(Context ctx, List<Contacto> lista) {
        this.ctx = ctx;
        this.lista = lista;
        this.inflater = LayoutInflater.from(ctx);
    }

    @Override
    public int getCount() {
        return lista.size();
    }

    @Override
    public Object getItem(int position) {
        return lista.get(position);
    }

    @Override
    public long getItemId(int position) {
        return lista.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder vh;
        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_contacto, parent, false);
            vh = new ViewHolder();
            vh.img = convertView.findViewById(R.id.item_img);
            vh.nombre = convertView.findViewById(R.id.item_nombre);
            vh.telefono = convertView.findViewById(R.id.item_telefono);
            vh.pais = convertView.findViewById(R.id.item_pais);
            convertView.setTag(vh);
        } else vh = (ViewHolder) convertView.getTag();

        Contacto c = lista.get(position);
        vh.nombre.setText(c.getNombre());
        vh.telefono.setText(c.getTelefono());
        vh.pais.setText(c.getPais());
        if (c.getImagenUri() != null && !c.getImagenUri().isEmpty()) {
            try {
                vh.img.setImageURI(Uri.parse(c.getImagenUri()));
            } catch (Exception e) {
                vh.img.setImageResource(R.drawable.ic_person_placeholder);
            }
        } else {
            vh.img.setImageResource(R.drawable.ic_person_placeholder);
        }

        return convertView;
    }

    public void updateList(List<Contacto> nueva) {
        this.lista = nueva;
        notifyDataSetChanged();
    }

    static class ViewHolder {
        ImageView img;
        TextView nombre, telefono, pais;
    }
}
