
package com.richydj.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.ui.PlayerView;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 14, 21);
    private final int PANEL = Color.rgb(25, 34, 47);
    private final int ACCENT = Color.rgb(0, 220, 190);
    private final int WHITE = Color.WHITE;

    private TextView deckAName, deckBName;
    private TextView videoStatus;
    private PlayerView mainVideo;

    private int selectedDeck = 0;

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
                5894 | 1024 | 512
        );

        buildInterface();
    }

    private TextView text(String value, int size, int color) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        return t;
    }

    private Button button(String value) {
        Button b = new Button(this);
        b.setText(value);
        b.setTextSize(10);
        b.setTextColor(WHITE);
        b.setAllCaps(false);
        return b;
    }

    private LinearLayout.LayoutParams params(
            int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    private void buildInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(7), dp(4), dp(7), dp(4));
        root.setBackgroundColor(BG);

        // HEADER

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);

        TextView logo = text(
                "RICHY DJ 2.0", 20, ACCENT
        );

        header.addView(logo,
                new LinearLayout.LayoutParams(0, dp(42), 1));

        header.addView(text(
                "AUDIO + VIDEO EDITION", 10, WHITE
        ));

        root.addView(header);

        // MAIN VIDEO OUTPUT

        FrameLayout videoFrame = new FrameLayout(this);
        videoFrame.setBackgroundColor(Color.BLACK);

        mainVideo = new PlayerView(this);
        mainVideo.setUseController(false);
        mainVideo.setBackgroundColor(Color.BLACK);

        videoFrame.addView(mainVideo,
                new FrameLayout.LayoutParams(-1, -1));

        videoStatus = text(
                "RICHY DJ VIDEO OUTPUT\n\nLOAD A VIDEO TO BEGIN",
                17, ACCENT
        );

        videoFrame.addView(videoStatus,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout.LayoutParams videoParams =
                new LinearLayout.LayoutParams(-1, 0, 1);

        videoParams.setMargins(0, dp(3), 0, dp(5));
        root.addView(videoFrame, videoParams);

        // TWO DECKS

        LinearLayout decks = new LinearLayout(this);
        decks.setOrientation(LinearLayout.HORIZONTAL);

        decks.addView(createDeck(0),
                new LinearLayout.LayoutParams(0, dp(185), 1));

        decks.addView(createDeck(1),
                new LinearLayout.LayoutParams(0, dp(185), 1));

        root.addView(decks);

        // MIXER

        LinearLayout mixer = new LinearLayout(this);
        mixer.setOrientation(LinearLayout.HORIZONTAL);
        mixer.setGravity(Gravity.CENTER);
        mixer.setBackgroundColor(PANEL);
        mixer.setPadding(dp(5), dp(2), dp(5), dp(2));

        LinearLayout audio = new LinearLayout(this);
        audio.setOrientation(LinearLayout.VERTICAL);
        audio.addView(text("AUDIO CROSSFADER", 9, ACCENT));

        SeekBar audioFade = new SeekBar(this);
        audioFade.setMax(100);
        audioFade.setProgress(50);
        audio.addView(audioFade);

        LinearLayout video = new LinearLayout(this);
        video.setOrientation(LinearLayout.VERTICAL);
        video.addView(text("VIDEO TRANSITION", 9, ACCENT));

        SeekBar videoFade = new SeekBar(this);
        videoFade.setMax(100);
        videoFade.setProgress(50);
        video.addView(videoFade);

        mixer.addView(audio,
                new LinearLayout.LayoutParams(0, dp(52), 1));

        mixer.addView(video,
                new LinearLayout.LayoutParams(0, dp(52), 1));

        root.addView(mixer);

        setContentView(root);
    }

    private LinearLayout createDeck(int deck) {

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(4), dp(3), dp(4), dp(3));
        box.setBackgroundColor(PANEL);

        LinearLayout.LayoutParams boxParams =
                new LinearLayout.LayoutParams(0, dp(185), 1);

        boxParams.setMargins(dp(2), 0, dp(2), dp(3));
        box.setLayoutParams(boxParams);

        String name = deck == 0 ? "DECK A" : "DECK B";

        box.addView(text(name, 14, ACCENT));

        TextView trackName = text(
                "No video loaded", 10, WHITE
        );

        if (deck == 0) {
            deckAName = trackName;
        } else {
            deckBName = trackName;
        }

        box.addView(trackName);

        // VIDEO PREVIEW PANEL

        FrameLayout preview = new FrameLayout(this);
        preview.setBackgroundColor(Color.BLACK);

        TextView previewLabel = text(
                name + "\nVIDEO PREVIEW", 11, ACCENT
        );

        preview.addView(previewLabel,
                new FrameLayout.LayoutParams(-1, -1));

        box.addView(preview,
                new LinearLayout.LayoutParams(-1, 0, 1));

        // JOG WHEEL AREA

        TextView jog = text(
                "◉\nCDJ JOG WHEEL", 14, WHITE
        );

        jog.setBackgroundColor(Color.rgb(42, 52, 67));

        box.addView(jog,
                new LinearLayout.LayoutParams(-1, dp(38)));

        // DECK BUTTONS

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);

        Button load = button("LOAD");
        load.setOnClickListener(v -> {
            selectedDeck = deck;
            Toast.makeText(this,
                    "Video loading will be connected next",
                    Toast.LENGTH_SHORT).show();
        });

        Button play = button("PLAY");
        play.setOnClickListener(v -> showMessage(
                "Playback engine will be connected next"
        ));

        Button cue = button("CUE");
        cue.setOnClickListener(v -> showMessage(
                "Cue control will be connected next"
        ));

        controls.addView(load,
                new LinearLayout.LayoutParams(0, dp(36), 1));

        controls.addView(play,
                new LinearLayout.LayoutParams(0, dp(36), 1));

        controls.addView(cue,
                new LinearLayout.LayoutParams(0, dp(36), 1));

        box.addView(controls);

        return box;
    }

    private void showMessage(String message) {
        Toast.makeText(
                this, message, Toast.LENGTH_SHORT
        ).show();
    }
}
