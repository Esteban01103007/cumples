package com.cumple;

import android.app.*;
import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.os.*;
import android.view.*;
import android.widget.*;
import java.time.*;
import java.util.*;

public class MainActivity extends Activity {
    static final int AZUL = 0xFF33408F, FONDO = 0xFF303030, VERDE = 0xFF4CAF50;
    static final String[] MESES = {"Enero","Febrero","Marzo","Abril","Mayo","Junio","Julio",
            "Agosto","Septiembre","Octubre","Noviembre","Diciembre"};
    static final String[] ICONOS = {"🎈","🌷","🎁"};
    int anio = LocalDate.now().getYear();
    boolean agregando;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if (Build.VERSION.SDK_INT >= 33)
            requestPermissions(new String[]{"android.permission.POST_NOTIFICATIONS"}, 1);
        Avisos.programar(this);
        inicio();
    }

    @Override
    public void onBackPressed() {
        if (agregando) inicio(); else super.onBackPressed();
    }

    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density); }

    TextView texto(String s, int tam) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(tam);
        t.setTextColor(Color.WHITE);
        t.setPadding(dp(16), dp(14), dp(16), dp(14));
        return t;
    }

    LinearLayout pantalla() {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setBackgroundColor(FONDO);
        v.setFitsSystemWindows(true);
        getWindow().setStatusBarColor(0xFF252E6A);
        setContentView(v);
        return v;
    }

    LinearLayout barra(LinearLayout v) {
        LinearLayout h = new LinearLayout(this);
        h.setBackgroundColor(AZUL);
        h.setGravity(Gravity.CENTER_VERTICAL);
        v.addView(h, -1, dp(60));
        return h;
    }

    void inicio() {
        agregando = false;
        LinearLayout v = pantalla();
        LinearLayout h = barra(v);
        TextView lista = texto("☰", 24), titulo = texto("" + anio, 24),
                mas = texto("＋", 24), menu = texto("⋮", 24);
        titulo.setGravity(Gravity.CENTER);
        h.addView(lista);
        h.addView(titulo, new LinearLayout.LayoutParams(0, -2, 1));
        h.addView(mas);
        h.addView(menu);
        v.addView(new Anual(this), -1, -1);
        lista.setOnClickListener(x -> listado("Todos los cumpleaños", 0));
        mas.setOnClickListener(x -> agregar(LocalDate.now().getMonthValue()));
        menu.setOnClickListener(x -> new TimePickerDialog(this, (p, hora, min) -> {
            Avisos.ajustes(this).edit().putInt("hora", hora).putInt("min", min).apply();
            Avisos.programar(this);
            Toast.makeText(this, "Hora del aviso guardada", Toast.LENGTH_SHORT).show();
        }, Avisos.ajustes(this).getInt("hora", 9), Avisos.ajustes(this).getInt("min", 0), false).show());
    }

    // mes 0 = todos, ordenados por el más cercano
    void listado(String titulo, int mes) {
        LinearLayout v = new LinearLayout(this);
        v.setOrientation(LinearLayout.VERTICAL);
        v.setBackgroundColor(0xFF222222);
        TextView t = texto(titulo, 22);
        t.setBackgroundColor(AZUL);
        v.addView(t);
        ScrollView s = new ScrollView(this);
        s.addView(v);
        AlertDialog d = new AlertDialog.Builder(this).setView(s).create();
        if (mes > 0) {
            TextView nuevo = texto("➕  Añadir Cumpleaños", 19);
            nuevo.setTextColor(VERDE);
            nuevo.setOnClickListener(x -> { d.dismiss(); agregar(mes); });
            v.addView(nuevo);
        }
        List<Map.Entry<String, ?>> todos = new ArrayList<>(Avisos.datos(this).getAll().entrySet());
        todos.sort(Comparator.comparingLong(e -> Avisos.faltan((String) e.getValue())));
        for (Map.Entry<String, ?> e : todos) {
            String[] p = ((String) e.getValue()).split("-");
            if (mes > 0 && Integer.parseInt(p[0]) != mes) continue;
            long f = Avisos.faltan((String) e.getValue());
            String edad = "";
            if (p.length > 2 && !p[2].equals("0"))
                edad = " · cumple " + (LocalDate.now().plusDays(f).getYear() - Integer.parseInt(p[2]));
            TextView fila = texto(ICONOS[p.length > 3 ? Integer.parseInt(p[3]) : 0] + "  " + e.getKey()
                    + "\n" + p[1] + " de " + MESES[Integer.parseInt(p[0]) - 1] + edad
                    + (f == 0 ? " · ¡Es hoy!" : " · faltan " + f + " días"), 17);
            fila.setOnClickListener(x -> new AlertDialog.Builder(this)
                    .setMessage("¿Borrar a " + e.getKey() + "?")
                    .setPositiveButton("Borrar", (a, w) -> {
                        Avisos.datos(this).edit().remove(e.getKey()).apply();
                        d.dismiss();
                        inicio();
                    })
                    .setNegativeButton("No", null).show());
            v.addView(fila);
        }
        d.show();
    }

    NumberPicker rueda(LinearLayout fila, int min, int max, int valor) {
        NumberPicker n = new NumberPicker(this);
        n.setMinValue(min);
        n.setMaxValue(max);
        n.setValue(valor);
        n.setDescendantFocusability(ViewGroup.FOCUS_BLOCK_DESCENDANTS);
        fila.addView(n, new LinearLayout.LayoutParams(0, -2, 1));
        return n;
    }

    void agregar(int mesInicial) {
        agregando = true;
        LinearLayout v = pantalla();
        LinearLayout h = barra(v);
        TextView atras = texto("←", 24);
        atras.setOnClickListener(x -> inicio());
        h.addView(atras);
        h.addView(texto("Añadir cumpleaños", 20));

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setBackgroundColor(0xFF424242);
        tarjeta.setPadding(dp(12), dp(12), dp(12), dp(12));
        v.addView(tarjeta);
        EditText nombre = new EditText(this);
        nombre.setHint("Nombre");
        nombre.setSingleLine();
        tarjeta.addView(nombre);

        LinearLayout fila = new LinearLayout(this);
        tarjeta.addView(fila);
        int actual = LocalDate.now().getYear();
        NumberPicker dia = rueda(fila, 1, 31, LocalDate.now().getDayOfMonth());
        NumberPicker mes = rueda(fila, 1, 12, mesInicial);
        mes.setDisplayedValues(MESES);
        // el valor siguiente al año actual significa "sin año"
        NumberPicker year = rueda(fila, 1920, actual + 1, actual + 1);
        String[] anios = new String[actual + 2 - 1920];
        for (int i = 0; i < anios.length; i++) anios[i] = 1920 + i > actual ? "sin año" : "" + (1920 + i);
        year.setDisplayedValues(anios);
        dia.setMaxValue(Month.of(mesInicial).maxLength());
        mes.setOnValueChangedListener((n, a, m) -> dia.setMaxValue(Month.of(m).maxLength()));

        int[] icono = {0};
        TextView elegir = texto("Icono: 🎈 (toca para cambiar)", 17);
        elegir.setOnClickListener(x -> {
            icono[0] = (icono[0] + 1) % ICONOS.length;
            elegir.setText("Icono: " + ICONOS[icono[0]] + " (toca para cambiar)");
        });
        tarjeta.addView(elegir);

        TextView ok = texto("✓", 30);
        ok.setGravity(Gravity.CENTER);
        ok.setPadding(0, 0, 0, 0);
        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(VERDE);
        ok.setBackground(circulo);
        FrameLayout abajo = new FrameLayout(this);
        FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(dp(64), dp(64), Gravity.BOTTOM | Gravity.END);
        lp.setMargins(0, 0, dp(24), dp(24));
        abajo.addView(ok, lp);
        v.addView(abajo, new LinearLayout.LayoutParams(-1, 0, 1));
        ok.setOnClickListener(x -> {
            String n = nombre.getText().toString().trim();
            if (n.isEmpty()) { nombre.setError("Escribe un nombre"); return; }
            int y = year.getValue() > actual ? 0 : year.getValue();
            Avisos.datos(this).edit().putString(n,
                    mes.getValue() + "-" + dia.getValue() + "-" + y + "-" + icono[0]).apply();
            Avisos.programar(this);
            inicio();
        });
    }

    // calendario de 12 meses dibujado a mano
    class Anual extends View {
        final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        final GestureDetector gestos;

        Anual(Context c) {
            super(c);
            gestos = new GestureDetector(c, new GestureDetector.SimpleOnGestureListener() {
                @Override public boolean onDown(MotionEvent e) { return true; }

                @Override public boolean onSingleTapUp(MotionEvent e) {
                    int col = Math.min(2, (int) (e.getX() * 3 / getWidth()));
                    int ren = Math.min(3, (int) (e.getY() * 4 / getHeight()));
                    int m = ren * 3 + col + 1;
                    listado(MESES[m - 1] + " " + anio, m);
                    return true;
                }

                @Override public boolean onFling(MotionEvent a, MotionEvent b, float vx, float vy) {
                    if (Math.abs(vx) < Math.abs(vy)) return false;
                    anio += vx < 0 ? 1 : -1;
                    inicio();
                    return true;
                }
            });
        }

        @Override public boolean onTouchEvent(MotionEvent e) { return gestos.onTouchEvent(e); }

        @Override protected void onDraw(Canvas c) {
            float w = getWidth() / 3f, h = getHeight() / 4f, cw = w / 7.8f, ch = h / 8.2f;
            Map<String, Integer> marcas = new HashMap<>();
            for (Object o : Avisos.datos(getContext()).getAll().values()) {
                String[] s = ((String) o).split("-");
                marcas.put(s[0] + "-" + s[1], s.length > 3 ? Integer.parseInt(s[3]) : 0);
            }
            LocalDate hoy = LocalDate.now();
            for (int m = 1; m <= 12; m++) {
                float x0 = (m - 1) % 3 * w + cw * .4f, y0 = (m - 1) / 3 * h;
                p.setColor(Color.WHITE);
                p.setTextAlign(Paint.Align.LEFT);
                p.setTextSize(ch * 1.1f);
                c.drawText(MESES[m - 1], x0, y0 + ch * 1.3f, p);
                p.setTextAlign(Paint.Align.CENTER);
                p.setTextSize(cw * .6f);
                p.setColor(Color.GRAY);
                String[] sem = {"Lu","Ma","Mi","Ju","Vi","Sá","Do"};
                for (int i = 0; i < 7; i++) c.drawText(sem[i], x0 + cw * (i + .5f), y0 + ch * 2.3f, p);
                YearMonth ym = YearMonth.of(anio, m);
                int ini = ym.atDay(1).getDayOfWeek().getValue() - 1;
                for (int d = 1; d <= ym.lengthOfMonth(); d++) {
                    int pos = ini + d - 1;
                    float x = x0 + cw * (pos % 7 + .5f), y = y0 + ch * (3.3f + pos / 7);
                    Integer ic = marcas.get(m + "-" + d);
                    if (hoy.equals(ym.atDay(d))) {
                        p.setColor(0xFFF44336);
                        c.drawCircle(x, y - cw * .22f, cw * .5f, p);
                    }
                    p.setColor(Color.WHITE);
                    if (ic == null) {
                        c.drawText("" + d, x, y, p);
                    } else if (ic == 0) {
                        p.setStrokeWidth(2);
                        c.drawLine(x - cw * .18f, y - cw * .2f, x, y + cw * .25f, p);
                        c.drawLine(x + cw * .18f, y - cw * .2f, x, y + cw * .25f, p);
                        p.setColor(0xFFD500F9);
                        c.drawCircle(x - cw * .2f, y - cw * .35f, cw * .27f, p);
                        c.drawCircle(x + cw * .2f, y - cw * .35f, cw * .27f, p);
                    } else {
                        c.drawText(ICONOS[ic], x, y, p);
                    }
                }
            }
        }
    }
}
