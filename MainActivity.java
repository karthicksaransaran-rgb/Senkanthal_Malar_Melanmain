package in.senkanthal.app;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.media.AudioAttributes;
import android.net.Uri;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements TextToSpeech.OnInitListener {

    private WebView webView;
    private ValueCallback<Uri[]> filePathCallback;
    private TextToSpeech tts;
    private boolean ttsReady = false;
    private String pendingSpeakText = null;

    private final ActivityResultLauncher<Intent> fileChooserLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (filePathCallback == null) return;
                Uri[] results = null;
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.getClipData() != null) {
                        int count = data.getClipData().getItemCount();
                        results = new Uri[count];
                        for (int i = 0; i < count; i++) {
                            results[i] = data.getClipData().getItemAt(i).getUri();
                        }
                    } else if (data.getData() != null) {
                        results = new Uri[]{data.getData()};
                    }
                }
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            });

    private final ActivityResultLauncher<Intent> speechLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                    if (matches != null && !matches.isEmpty() && webView != null) {
                        String spoken = JSONObject.quote(matches.get(0));
                        webView.post(() -> webView.evaluateJavascript(
                                "window.__onAndroidSpeechResult && window.__onAndroidSpeechResult(" + spoken + ");",
                                null
                        ));
                    }
                }
            });

    public class ChittiBridge {
        @JavascriptInterface
        public void speak(String text) {
            if (text == null || text.trim().isEmpty()) return;
            runOnUiThread(() -> {
                if (ttsReady && tts != null) {
                    int code = tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "chitti-" + System.currentTimeMillis());
                    if (code == TextToSpeech.ERROR) {
                        Toast.makeText(MainActivity.this, "சிட்டி குரல் இயக்க முடியவில்லை. Media Volume & Tamil TTS சரிபார்க்கவும்.", Toast.LENGTH_LONG).show();
                    }
                } else {
                    pendingSpeakText = text;
                    Toast.makeText(MainActivity.this, "சிட்டி குரல் தயாராகிறது...", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void stop() {
            runOnUiThread(() -> {
                pendingSpeakText = null;
                if (tts != null) tts.stop();
            });
        }

        @JavascriptInterface
        public void openTtsSettings() {
            runOnUiThread(() -> {
                try {
                    startActivity(new Intent("com.android.settings.TTS_SETTINGS"));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Settings -> Text-to-speech output திறக்கவும்", Toast.LENGTH_LONG).show();
                }
            });
        }

        @JavascriptInterface
        public void saveFile(String filename, String content, String mimeType) {
            runOnUiThread(() -> {
                try {
                    Intent sendIntent = new Intent(Intent.ACTION_SEND);
                    sendIntent.setType("text/plain");
                    sendIntent.putExtra(Intent.EXTRA_SUBJECT, filename != null ? filename : "senkanthal-export.csv");
                    sendIntent.putExtra(Intent.EXTRA_TEXT, content != null ? content : "");
                    startActivity(Intent.createChooser(sendIntent, "CSV / காப்பு நகலைச் சேமிக்கவும் அல்லது பகிரவும்: " + (filename != null ? filename : "")));
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "கோப்பைப் பகிர முடியவில்லை.", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void listen() {
            runOnUiThread(() -> {
                try {
                    Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
                    intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ta-IN");
                    intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "தமிழில் பேசுங்கள் (சிட்டி கேட்கிறது)...");
                    speechLauncher.launch(intent);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "Google Voice Typing கிடைக்கவில்லை.", Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onInit(int status) {
        if (status == TextToSpeech.SUCCESS && tts != null) {
            AudioAttributes attrs = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build();
            tts.setAudioAttributes(attrs);

            int res = tts.setLanguage(new Locale("ta", "IN"));
            if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
                tts.setLanguage(Locale.getDefault());
                runOnUiThread(() -> Toast.makeText(
                        this,
                        "தமிழ் குரல் (ta-IN) இல்லை — Settings → Text-to-speech → Tamil பதிவிறக்கவும்.",
                        Toast.LENGTH_LONG
                ).show());
            }
            tts.setSpeechRate(0.95f);
            tts.setPitch(1.0f);
            ttsReady = true;

            if (pendingSpeakText != null) {
                String toSpeak = pendingSpeakText;
                pendingSpeakText = null;
                tts.speak(toSpeak, TextToSpeech.QUEUE_FLUSH, null, "chitti-pending");
            }
        } else {
            runOnUiThread(() -> Toast.makeText(this, "Text-to-Speech இயங்கவில்லை.", Toast.LENGTH_LONG).show());
        }
    }

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        tts = new TextToSpeech(this, this);

        webView = new WebView(this);
        setContentView(webView);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setLoadWithOverviewMode(true);
        settings.setUseWideViewPort(true);
        settings.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new ChittiBridge(), "AndroidChitti");

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onShowFileChooser(WebView view, ValueCallback<Uri[]> callback, FileChooserParams params) {
                if (filePathCallback != null) {
                    filePathCallback.onReceiveValue(null);
                }
                filePathCallback = callback;
                try {
                    Intent intent = params.createIntent();
                    intent.putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true);
                    fileChooserLauncher.launch(intent);
                    return true;
                } catch (Exception e) {
                    filePathCallback = null;
                    return false;
                }
            }
        });

        webView.loadUrl("file:///android_asset/index.html");
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
