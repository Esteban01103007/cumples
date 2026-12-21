package com.cumple;

import android.app.*;
import android.os.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout lista;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setPadding(40, 40, 40, 40);
        v.setFitsSystemWindows(true);

        EditText nombre = new EditText(this);
        nombre.setHint("Nombre");
        Button agregar = new Button(this);
        agregar.setText("Elegir fecha y guardar");
        lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        v.addView(nombre);
        v.addView(agregar);
        v.addView(lista);
        ScrollView s = new ScrollView(this);
        s.addView(v);
        setContentView(s);

        agregar.setOnClickListener(x -> {
            String n = nombre.getText().toString().trim();
            if (n.isEmpty()) {
                nombre.setError("Escribe un nombre");
                return;
            }
            Calendar h = Calendar.getInstance();
            new DatePickerDialog(this, (p, año, mes, dia) -> {
                Avisos.datos(this).edit().putString(n, (mes + 1) + "-" + dia).apply();
                nombre.setText("");
                mostrar();
                Avisos.programar(this);
            }, h.get(Calendar.YEAR), h.get(Calendar.MONTH), h.get(Calendar.DAY_OF_MONTH)).show();
        });

        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        Avisos.programar(this);
        mostrar();
    }

    void mostrar() {
        lista.removeAllViews();
        List<Map.Entry<String, ?>> todos = new ArrayList<>(Avisos.datos(this).getAll().entrySet());
        todos.sort(Comparator.comparingLong(e -> Avisos.faltan((String) e.getValue())));
        for (Map.Entry<String, ?> e : todos) {
            long f = Avisos.faltan((String) e.getValue());
            String[] p = ((String) e.getValue()).split("-");
            TextView t = new TextView(this);
            t.setTextSize(18);
            t.setPadding(0, 30, 0, 30);
            t.setText(e.getKey() + "  (" + p[1] + "/" + p[0] + ")\n"
                    + (f == 0 ? "¡Es hoy! 🎂" : "Faltan " + f + " días"));
            t.setOnLongClickListener(x -> {
                new AlertDialog.Builder(this)
                        .setMessage("¿Borrar a " + e.getKey() + "?")
                        .setPositiveButton("Borrar", (d, w) -> {
                            Avisos.datos(this).edit().remove(e.getKey()).apply();
                            mostrar();
                        })
                        .setNegativeButton("No", null)
                        .show();
                return true;
            });
            lista.addView(t);
        }
    }
}
