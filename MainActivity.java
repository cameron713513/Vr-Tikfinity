package com.vrlivechaos;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.widget.*;
import okhttp3.*;
import org.json.JSONObject;
import java.util.concurrent.TimeUnit;

public class MainActivity extends Activity {
    private OkHttpClient client;
    private WebSocket socket;
    private TextView status, log;
    private EditText host;
    private final StringBuilder events = new StringBuilder("Waiting for gifts…\n");

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().getDecorView().setSystemUiVisibility(0);
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(28, 36, 28, 24);
        page.setBackgroundColor(Color.rgb(13, 16, 27));

        TextView title = new TextView(this);
        title.setText("VR LIVE CHAOS");
        title.setTextColor(Color.WHITE); title.setTextSize(28); title.setGravity(Gravity.CENTER);
        page.addView(title);

        TextView sub = new TextView(this);
        sub.setText("TikTok gift → VR action bridge");
        sub.setTextColor(Color.LTGRAY); sub.setGravity(Gravity.CENTER);
        page.addView(sub);

        host = new EditText(this);
        host.setSingleLine(true); host.setText("ws://192.168.1.10:8787");
        host.setHint("Bridge address, e.g. ws://192.168.1.5:8787");
        host.setTextColor(Color.WHITE); host.setHintTextColor(Color.GRAY);
        page.addView(host);

        Button connect = new Button(this); connect.setText("CONNECT TO BRIDGE");
        page.addView(connect);
        status = new TextView(this); status.setText("● Disconnected");
        status.setTextColor(Color.rgb(255,110,110)); status.setPadding(4,18,4,18);
        page.addView(status);

        TextView mappingTitle = new TextView(this);
        mappingTitle.setText("DEFAULT GIFT ACTIONS");
        mappingTitle.setTextColor(Color.rgb(110,190,255)); mappingTitle.setTextSize(16);
        page.addView(mappingTitle);
        TextView mapping = new TextView(this);
        mapping.setText("Rose → Push\nFinger Heart → Respawn\nTikTok → Freeze\nDrama Queen → Launch\n\nEdit bridge/mappings.json to change these.");
        mapping.setTextColor(Color.WHITE); mapping.setTextSize(16);
        page.addView(mapping);

        TextView logTitle = new TextView(this);
        logTitle.setText("LIVE EVENT LOG"); logTitle.setTextColor(Color.rgb(110,190,255));
        page.addView(logTitle);
        log = new TextView(this); log.setText(events.toString()); log.setTextColor(Color.LTGRAY);
        ScrollView scroll = new ScrollView(this); scroll.addView(log);
        page.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(page);
        client = new OkHttpClient.Builder().readTimeout(0, TimeUnit.MILLISECONDS).build();
        connect.setOnClickListener(v -> connect());
    }

    private void connect() {
        if (socket != null) socket.close(1000, "Reconnect");
        Request request = new Request.Builder().url(host.getText().toString().trim()).build();
        socket = client.newWebSocket(request, new WebSocketListener() {
            @Override public void onOpen(WebSocket ws, Response response) {
                runOnUiThread(() -> { status.setText("● Connected"); status.setTextColor(Color.GREEN); });
            }
            @Override public void onMessage(WebSocket ws, String text) {
                try {
                    JSONObject obj = new JSONObject(text);
                    if ("gift_action".equals(obj.optString("type"))) {
                        String line = obj.optString("user") + " sent " + obj.optString("gift") +
                            " → " + obj.optString("action") + " ×" + obj.optInt("count",1) + "\n";
                        runOnUiThread(() -> { events.insert(0,line); log.setText(events.toString()); });
                        // A permitted game adapter can consume this action from the bridge.
                    }
                } catch (Exception ignored) {}
            }
            @Override public void onFailure(WebSocket ws, Throwable t, Response response) {
                runOnUiThread(() -> { status.setText("● Connection failed: " + t.getMessage()); status.setTextColor(Color.RED); });
            }
            @Override public void onClosed(WebSocket ws, int code, String reason) {
                runOnUiThread(() -> { status.setText("● Disconnected"); status.setTextColor(Color.rgb(255,110,110)); });
            }
        });
    }

    @Override protected void onDestroy() {
        if (socket != null) socket.close(1000, "App closed");
        if (client != null) client.dispatcher().executorService().shutdown();
        super.onDestroy();
    }
}
