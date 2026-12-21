package com.cumple;

import android.app.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    LinearLayout lista;
    static final int MORADO = 0xFF6B3FC9;

    GradientDrawable fondo(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(36);
        return g;
    }

    LinearLayout.LayoutParams margen() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.topMargin = 24;
        return p;
    }

    Button boton(String texto, int color, int letra) {
        Button b = new Button(this);
        b.setText(texto);
        b.setAllCaps(false);
        b.setTextColor(letra);
        b.setBackground(fondo(color));
        b.setLayoutParams(margen());
        return b;
    }

    void ponerHora(Button b) {
        b.setText(String.format("⏰ Avisarme a las %02d:%02d (cambiar)",
                Avisos.ajustes(this).getInt("hora", 9), Avisos.ajustes(this).getInt("min", 0)));
    }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setPadding(48, 48, 48, 48);

        TextView titulo = new TextView(this);
        titulo.setText("🎂 Cumples");
        titulo.setTextSize(32);
        titulo.setTextColor(MORADO);
        titulo.setPadding(0, 0, 0, 32);
        EditText nombre = new EditText(this);
        nombre.setHint("Nombre");
        nombre.setSingleLine();
        Button agregar = boton("＋ Elegir fecha y guardar", MORADO, 0xFFFFFFFF);
        Button hora = boton("", 0xFFE9DDFB, MORADO);
        ponerHora(hora);
        hora.setOnClickListener(x -> new TimePickerDialog(this, (p, h, m) -> {
            Avisos.ajustes(this).edit().putInt("hora", h).putInt("min", m).apply();
            ponerHora(hora);
            Avisos.programar(this);
        }, Avisos.ajustes(this).getInt("hora", 9), Avisos.ajustes(this).getInt("min", 0), false).show());

        lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        v.addView(titulo);
        v.addView(nombre);
        v.addView(agregar);
        v.addView(hora);
        v.addView(lista);
        ScrollView s = new ScrollView(this);
        s.setFitsSystemWindows(true);
        s.setBackgroundColor(0xFFF7F3FF);
        s.addView(v);
        setContentView(s);
        getWindow().getDecorView().setSystemUiVisibility(android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);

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
            t.setPadding(48, 36, 48, 36);
            t.setTextColor(0xFF241B35);
            t.setBackground(fondo(f <= 3 ? 0xFFFFE3A8 : 0xFFFFFFFF));
            t.setLayoutParams(margen());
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
