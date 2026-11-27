package es.gasoilradar.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.text.InputFilter;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int GREEN = Color.rgb(21, 107, 81);
    private static final int DARK = Color.rgb(25, 45, 37);
    private static final int MUTED = Color.rgb(92, 111, 101);
    private static final int PAPER = Color.rgb(243, 247, 245);
    private static final int PALE = Color.rgb(232, 244, 238);
    private static final Locale ES = new Locale("es", "ES");
    private static final String QUOTES_KEY = "saved_quotes_v1";

    private static final Provider[] PROVIDERS = {
            new Provider("Repsol", "Consulta de gasóleo de calefacción por código postal", "https://pidetugasoleo.repsol.es/"),
            new Provider("AVIA Energías", "Pedido online con consulta por municipio", "https://compragasoleo.aviaenergias.es/"),
            new Provider("Clickgasoil", "Consulta de precio para la dirección de entrega", "https://www.clickgasoil.com/"),
            new Provider("Codisoil", "Consultar producto, cantidad y código postal", "https://gasoleodecalefaccion.es/"),
            new Provider("Premira", "Consulta de precio y disponibilidad por población", "https://premira.es/gasoil_particulares"),
            new Provider("Petrolis", "Consulta la disponibilidad local y pide presupuesto", "https://www.petrolis.es/")
    };

    private SharedPreferences prefs;
    private EditText postalInput;
    private EditText litersInput;
    private LinearLayout comparisonPanel;
    private LinearLayout providersPanel;
    private TextView resultsTitle;
    private String currentPostal;
    private int currentLiters;

    private static class Provider {
        final String name;
        final String description;
        final String url;
        Provider(String name, String description, String url) {
            this.name = name;
            this.description = description;
            this.url = url;
        }
    }

    private static class Quote {
        String provider;
        String postal;
        int liters;
        double total;
        boolean fullPrice;
        long timestamp;
        Quote(String provider, String postal, int liters, double total, boolean fullPrice, long timestamp) {
            this.provider = provider;
            this.postal = postal;
            this.liters = liters;
            this.total = total;
            this.fullPrice = fullPrice;
            this.timestamp = timestamp;
        }
    }

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("gasoilradar", MODE_PRIVATE);
        getWindow().setStatusBarColor(PAPER);
        getWindow().setNavigationBarColor(PAPER);
        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        renderHome();
    }

    private void renderHome() {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(PAPER);
        LinearLayout root = column();
        root.setPadding(dp(16), dp(20), dp(16), dp(22));
        scroll.addView(root);
        setContentView(scroll);

        LinearLayout hero = panel(GREEN, 20);
        hero.addView(text("GASOILRADAR", 12, 0xFFD3EADF, true));
        hero.addView(space(8));
        hero.addView(text("Encuentra gasóleo C\npara tu hogar", 26, Color.WHITE, true));
        hero.addView(space(8));
        hero.addView(text("Compara presupuestos por código postal en toda España.", 14, 0xFFDEEEE6, false));
        root.addView(hero, margins(0, 0, 0, 16));

        LinearLayout search = panel(Color.WHITE, 18);
        search.addView(text("¿Dónde necesitas el suministro?", 18, DARK, true));
        search.addView(space(14));
        search.addView(text("Código postal", 13, MUTED, true));
        search.addView(space(6));
        postalInput = field(prefs.getString("last_postal", "08370"), "Ej. 08370", InputType.TYPE_CLASS_NUMBER);
        postalInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(5)});
        search.addView(postalInput);
        search.addView(space(14));
        search.addView(text("Litros de gasóleo C", 13, MUTED, true));
        search.addView(space(6));
        litersInput = field(String.valueOf(prefs.getInt("last_liters", 500)), "Ej. 500", InputType.TYPE_CLASS_NUMBER);
        search.addView(litersInput);
        search.addView(space(14));
        Button findButton = action("Consultar distribuidores", GREEN, Color.WHITE);
        search.addView(findButton, new LinearLayout.LayoutParams(-1, dp(52)));
        findButton.setOnClickListener(v -> search());
        root.addView(search, margins(0, 0, 0, 16));

        LinearLayout information = panel(PALE, 15);
        information.addView(text("PRECIOS Y COBERTURA", 12, GREEN, true));
        information.addView(space(6));
        information.addView(text("La versión 0.1 no consulta tarifas en tiempo real. Puedes abrir cada proveedor, comprobar si reparte en tu código postal y guardar su presupuesto para compararlo.", 13, DARK, false));
        root.addView(information, margins(0, 0, 0, 18));

        resultsTitle = text("Proveedores", 21, DARK, true);
        root.addView(resultsTitle, margins(2, 0, 2, 10));
        comparisonPanel = column();
        root.addView(comparisonPanel);
        providersPanel = column();
        root.addView(providersPanel);
        root.addView(space(12));
        root.addView(text("Solo gasóleo C · Los enlaces llevan a páginas externas · No realizamos ventas", 12, MUTED, false));
        root.addView(space(5));
        root.addView(text("GasoilRadar v0.1 · Datos guardados únicamente en este móvil", 11, MUTED, false));
        search();
    }

    private void search() {
        String postal = postalInput.getText().toString().trim();
        String litersText = litersInput.getText().toString().trim();
        if (!postal.matches("[0-5][0-9]{4}") || Integer.parseInt(postal.substring(0, 2)) < 1
                || Integer.parseInt(postal.substring(0, 2)) > 52) {
            postalInput.setError("Introduce un código postal español de cinco cifras");
            return;
        }
        int liters;
        try {
            liters = Integer.parseInt(litersText);
        } catch (NumberFormatException e) {
            litersInput.setError("Introduce una cantidad válida");
            return;
        }
        if (liters < 50 || liters > 30000) {
            litersInput.setError("Indica entre 50 y 30.000 litros");
            return;
        }
        currentPostal = postal;
        currentLiters = liters;
        prefs.edit().putString("last_postal", postal).putInt("last_liters", liters).apply();
        ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE))
                .hideSoftInputFromWindow(postalInput.getWindowToken(), 0);
        drawResults();
    }

    private void drawResults() {
        resultsTitle.setText("Proveedores · " + currentPostal);
        comparisonPanel.removeAllViews();
        providersPanel.removeAllViews();
        List<Quote> quotes = new ArrayList<>();
        for (Quote q : readQuotes()) {
            if (q.postal.equals(currentPostal) && q.liters == currentLiters) quotes.add(q);
        }
        Collections.sort(quotes, new Comparator<Quote>() {
            @Override public int compare(Quote a, Quote b) {
                if (a.fullPrice != b.fullPrice) return a.fullPrice ? -1 : 1;
                return Double.compare(a.total, b.total);
            }
        });
        if (quotes.isEmpty()) {
            LinearLayout empty = panel(Color.WHITE, 15);
            empty.addView(text("Aún no tienes presupuestos guardados", 15, DARK, true));
            empty.addView(space(6));
            empty.addView(text("Consulta las webs de abajo y guarda el precio final para comparar ofertas de "
                    + currentLiters + " litros en el CP " + currentPostal + ".", 13, MUTED, false));
            comparisonPanel.addView(empty, margins(0, 0, 0, 14));
        } else {
            comparisonPanel.addView(text("Tus presupuestos guardados", 16, DARK, true), margins(2, 0, 2, 10));
            for (int i = 0; i < quotes.size(); i++) {
                Quote q = quotes.get(i);
                LinearLayout card = panel(Color.WHITE, 15);
                card.addView(text(q.provider, 16, DARK, true));
                card.addView(space(6));
                card.addView(text(euros(q.total) + " · " + unitPrice(q.total, q.liters) + " €/L", 19, GREEN, true));
                card.addView(space(6));
                card.addView(text((q.fullPrice ? "IVA y transporte incluidos según tus datos" : "Precio parcial: no comparable")
                        + " · " + new SimpleDateFormat("dd/MM/yyyy", ES).format(new Date(q.timestamp)), 12, MUTED, false));
                Button remove = action("Eliminar este presupuesto", PALE, GREEN);
                card.addView(remove, margins(0, 10, 0, 0));
                remove.setOnClickListener(v -> confirmDelete(q));
                comparisonPanel.addView(card, margins(0, 0, 0, 10));
            }
            comparisonPanel.addView(space(7));
        }
        providersPanel.addView(text("Consulta estas empresas", 16, DARK, true), margins(2, 0, 2, 8));
        providersPanel.addView(text("Cobertura y precio por confirmar directamente para el CP " + currentPostal + ".",
                12, MUTED, false), margins(2, 0, 2, 12));
        for (Provider provider : PROVIDERS) {
            LinearLayout card = panel(Color.WHITE, 16);
            card.addView(text(provider.name, 18, DARK, true));
            card.addView(space(6));
            card.addView(text(provider.description, 13, MUTED, false));
            card.addView(space(5));
            card.addView(text("Disponibilidad sin verificar · Precio no disponible", 12, 0xFF876826, true));
            Button visit = action("Consultar web", GREEN, Color.WHITE);
            card.addView(visit, margins(0, 12, 0, 0));
            visit.setOnClickListener(v -> visit(provider.url));
            Button save = action("Guardar presupuesto recibido", PALE, GREEN);
            card.addView(save, margins(0, 8, 0, 0));
            save.setOnClickListener(v -> addQuote(provider));
            providersPanel.addView(card, margins(0, 0, 0, 12));
        }
    }

    private void addQuote(Provider provider) {
        LinearLayout layout = column();
        layout.setPadding(dp(22), dp(8), dp(22), dp(4));
        layout.addView(text("Introduce el importe presupuestado para " + currentLiters + " L en el código postal " + currentPostal + ".", 14, DARK, false));
        layout.addView(space(12));
        layout.addView(text("Precio total (€)", 13, MUTED, true));
        layout.addView(space(5));
        EditText amount = field("", "Ej. 750,50", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(amount);
        layout.addView(space(10));
        CheckBox fullPrice = new CheckBox(this);
        fullPrice.setText("Incluye IVA y transporte");
        fullPrice.setTextSize(13);
        fullPrice.setChecked(true);
        layout.addView(fullPrice);
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("Presupuesto · " + provider.name)
                .setView(layout)
                .setNegativeButton("Cancelar", (d, w) -> {})
                .setPositiveButton("Guardar", null)
                .create();
        dialog.setOnShowListener(ignored -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String raw = amount.getText().toString().trim().replace(" ", "").replace(',', '.');
            double total;
            try {
                total = Double.parseDouble(raw);
            } catch (NumberFormatException e) {
                amount.setError("Introduce un importe válido");
                return;
            }
            if (Double.isNaN(total) || Double.isInfinite(total) || total <= 0 || total > 1000000) {
                amount.setError("Introduce un importe válido");
                return;
            }
            List<Quote> values = readQuotes();
            values.removeIf(q -> q.provider.equals(provider.name)
                    && q.postal.equals(currentPostal) && q.liters == currentLiters);
            values.add(new Quote(provider.name, currentPostal, currentLiters, total,
                    fullPrice.isChecked(), System.currentTimeMillis()));
            saveQuotes(values);
            dialog.dismiss();
            Toast.makeText(this, "Presupuesto guardado en tu móvil", Toast.LENGTH_SHORT).show();
            drawResults();
        }));
        dialog.show();
    }

    private void confirmDelete(Quote quote) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar presupuesto")
                .setMessage("¿Quieres borrar el presupuesto de " + quote.provider + " para " + quote.postal + "?")
                .setNegativeButton("Cancelar", (dialog, which) -> {})
                .setPositiveButton("Eliminar", (dialog, which) -> {
                    List<Quote> quotes = readQuotes();
                    quotes.removeIf(q -> q.provider.equals(quote.provider) && q.postal.equals(quote.postal)
                            && q.liters == quote.liters);
                    saveQuotes(quotes);
                    drawResults();
                }).show();
    }

    private List<Quote> readQuotes() {
        List<Quote> list = new ArrayList<>();
        try {
            JSONArray array = new JSONArray(prefs.getString(QUOTES_KEY, "[]"));
            for (int i = 0; i < array.length(); i++) {
                JSONObject item = array.getJSONObject(i);
                list.add(new Quote(item.getString("provider"), item.getString("postal"),
                        item.getInt("liters"), item.getDouble("total"),
                        item.optBoolean("fullPrice", false), item.getLong("timestamp")));
            }
        } catch (JSONException e) {
            Toast.makeText(this, "No se pudo leer el historial", Toast.LENGTH_SHORT).show();
        }
        return list;
    }

    private void saveQuotes(List<Quote> quotes) {
        JSONArray array = new JSONArray();
        try {
            for (Quote q : quotes) {
                JSONObject object = new JSONObject();
                object.put("provider", q.provider);
                object.put("postal", q.postal);
                object.put("liters", q.liters);
                object.put("total", q.total);
                object.put("fullPrice", q.fullPrice);
                object.put("timestamp", q.timestamp);
                array.put(object);
            }
            prefs.edit().putString(QUOTES_KEY, array.toString()).apply();
        } catch (JSONException e) {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    private void visit(String url) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (Exception e) {
            Toast.makeText(this, "No se pudo abrir la web", Toast.LENGTH_SHORT).show();
        }
    }

    private String euros(double value) {
        return NumberFormat.getCurrencyInstance(ES).format(value);
    }

    private String unitPrice(double amount, int liters) {
        return String.format(ES, "%.3f", amount / liters);
    }

    private LinearLayout column() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        return layout;
    }

    private LinearLayout panel(int color, int radius) {
        LinearLayout view = column();
        view.setBackground(shape(color, radius));
        view.setPadding(dp(16), dp(17), dp(16), dp(17));
        return view;
    }

    private TextView text(String value, int sp, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        view.setLineSpacing(dp(2), 1f);
        if (bold) view.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return view;
    }

    private EditText field(String value, String hint, int inputType) {
        EditText view = new EditText(this);
        view.setSingleLine(true);
        view.setText(value);
        view.setHint(hint);
        view.setTextSize(16);
        view.setTextColor(DARK);
        view.setInputType(inputType);
        view.setPadding(dp(13), 0, dp(13), 0);
        view.setBackground(shape(PAPER, 10));
        view.setMinHeight(dp(52));
        return view;
    }

    private Button action(String title, int bg, int fg) {
        Button button = new Button(this);
        button.setAllCaps(false);
        button.setText(title);
        button.setTextSize(14);
        button.setTextColor(fg);
        button.setBackground(shape(bg, 10));
        button.setMinHeight(dp(48));
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        return button;
    }

    private GradientDrawable shape(int color, int radius) {
        GradientDrawable background = new GradientDrawable();
        background.setColor(color);
        background.setCornerRadius(dp(radius));
        return background;
    }

    private View space(int height) {
        View view = new View(this);
        view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(height)));
        return view;
    }

    private LinearLayout.LayoutParams margins(int left, int top, int right, int bottom) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(dp(left), dp(top), dp(right), dp(bottom));
        return p;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }
}
