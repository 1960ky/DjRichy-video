
package com.richydj.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.view.TextureView;
import android.view.Surface;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.exoplayer.ExoPlayer;
import androidx.media3.exoplayer.video.VideoSize;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.common.VideoSize;

import java.util.Locale;

@UnstableApi
public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 14, 21);
    private final int PANEL = Color.rgb(25, 34, 47);
    private final int ACCENT = Color.rgb(0, 220, 190);

    private ExoPlayer[] players = new ExoPlayer[2];
    private TextureView[] textures = new TextureView[2];
    private Surface[] surfaces = new Surface[2];

    private TextView[] names = new TextView[2];
    private TextView outputStatus;

    private FrameLayout output;
    private SeekBar videoFader;
    private SeekBar audioFader;

    private int selectedDeck = 0;
    private final int PICK_VIDEO = 100;

    private int dp(float value) {
        return (int)(value * getResources()
                .getDisplayMetrics().density + 0.5f);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
                5894 | 1024 | 512
        );

        buildInterface();
        createPlayers();
    }

    private TextView label(String value, int size, int color) {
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
        b.setAllCaps(false);
        b.setTextColor(Color.WHITE);
        return b;
    }

    private void buildInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(6), dp(3), dp(6), dp(3));
        root.setBackgroundColor(BG);

        root.addView(label(
                "RICHY DJ 2.0  |  VIDEO MIXER",
                18, ACCENT
        ), new LinearLayout.LayoutParams(-1, dp(38)));

        // MAIN OUTPUT

        output = new FrameLayout(this);
        output.setBackgroundColor(Color.BLACK);

        outputStatus = label(
                "RICHY DJ VIDEO OUTPUT\nLOAD VIDEOS TO BEGIN",
                16, ACCENT
        );

        output.addView(outputStatus,
                new FrameLayout.LayoutParams(-1, -1));

        root.addView(output,
                new LinearLayout.LayoutParams(-1, 0, 1));

        // DECKS

        LinearLayout decks = new LinearLayout(this);
        decks.setOrientation(LinearLayout.HORIZONTAL);

        decks.addView(createDeck(0),
                new LinearLayout.LayoutParams(0, dp(175), 1));

        decks.addView(createDeck(1),
                new LinearLayout.LayoutParams(0, dp(175), 1));

        root.addView(decks);

        // MIXER

        LinearLayout mixer = new LinearLayout(this);
        mixer.setOrientation(LinearLayout.HORIZONTAL);
        mixer.setBackgroundColor(PANEL);
        mixer.setPadding(dp(5), dp(2), dp(5), dp(2));

        LinearLayout audio = new LinearLayout(this);
        audio.setOrientation(LinearLayout.VERTICAL);
        audio.addView(label("AUDIO MIX", 9, ACCENT));

        audioFader = new SeekBar(this);
        audioFader.setMax(100);
        audioFader.setProgress(50);
        audioFader.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(
                            SeekBar s, int v, boolean user) {
                        applyAudioMix(v);
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                }
        );

        audio.addView(audioFader);

        LinearLayout video = new LinearLayout(this);
        video.setOrientation(LinearLayout.VERTICAL);
        video.addView(label("VIDEO BLEND", 9, ACCENT));

        videoFader = new SeekBar(this);
        videoFader.setMax(100);
        videoFader.setProgress(0);
        videoFader.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(
                            SeekBar s, int v, boolean user) {
                        applyVideoMix(v);
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                }
        );

        video.addView(videoFader);

        mixer.addView(audio,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        mixer.addView(video,
                new LinearLayout.LayoutParams(0, dp(48), 1));

        root.addView(mixer);

        setContentView(root);
    }

    private LinearLayout createDeck(int d) {

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(3), dp(2), dp(3), dp(2));
        box.setBackgroundColor(PANEL);

        LinearLayout.LayoutParams deckParams =
                new LinearLayout.LayoutParams(0, dp(175), 1);

        deckParams.setMargins(dp(2), dp(2), dp(2), dp(2));
        box.setLayoutParams(deckParams);

        box.addView(label(
                d == 0 ? "DECK A" : "DECK B",
                13, ACCENT
        ));

        names[d] = label("No video loaded", 9, Color.WHITE);
        box.addView(names[d]);

        TextureView preview = new TextureView(this);
        textures[d] = preview;

        FrameLayout previewFrame = new FrameLayout(this);
        previewFrame.setBackgroundColor(Color.BLACK);
        previewFrame.addView(preview,
                new FrameLayout.LayoutParams(-1, -1));

        box.addView(previewFrame,
                new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout controls = new LinearLayout(this);
        controls.setGravity(Gravity.CENTER);

        Button load = button("LOAD");
        load.setOnClickListener(v -> chooseVideo(d));

        Button play = button("PLAY");
        play.setOnClickListener(v -> togglePlay(d));

        Button stop = button("STOP");
        stop.setOnClickListener(v -> stopDeck(d));

        controls.addView(load,
                new LinearLayout.LayoutParams(0, dp(34), 1));

        controls.addView(play,
                new LinearLayout.LayoutParams(0, dp(34), 1));

        controls.addView(stop,
                new LinearLayout.LayoutParams(0, dp(34), 1));

        box.addView(controls);

        return box;
    }

    private void createPlayers() {

        for (int i = 0; i < 2; i++) {
            final int d = i;

            players[d] = new ExoPlayer.Builder(this).build();

            textures[d].setSurfaceTextureListener(
                    new TextureView.SurfaceTextureListener() {

                public void onSurfaceTextureAvailable(
                        android.graphics.SurfaceTexture texture,
                        int width, int height) {

                    surfaces[d] = new Surface(texture);
                    players[d].setVideoSurface(surfaces[d]);
                }

                public void onSurfaceTextureSizeChanged(
                        android.graphics.SurfaceTexture texture,
                        int width, int height) {}

                public boolean onSurfaceTextureDestroyed(
                        android.graphics.SurfaceTexture texture) {

                    players[d].clearVideoSurface();
                    if (surfaces[d] != null) {
                        surfaces[d].release();
                        surfaces[d] = null;
                    }
                    return true;
                }

                public void onSurfaceTextureUpdated(
                        android.graphics.SurfaceTexture texture) {}
            });
        }

        applyVideoMix(0);
        applyAudioMix(50);
    }

    private void chooseVideo(int d) {
        selectedDeck = d;

        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("video/*");

        startActivityForResult(intent, PICK_VIDEO);
    }

    @Override
    protected void onActivityResult(
            int requestCode, int resultCode, Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == PICK_VIDEO &&
                resultCode == RESULT_OK &&
                data != null && data.getData() != null) {

            Uri uri = data.getData();

            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION
                );
            } catch (Exception ignored) {}

            loadVideo(selectedDeck, uri);
        }
    }

    private void loadVideo(int d, Uri uri) {

        MediaItem item = MediaItem.fromUri(uri);

        players[d].setMediaItem(item);
        players[d].prepare();

        names[d].setText("Video loaded");

        outputStatus.setVisibility(View.GONE);

        if (d == 0) {
            videoFader.setProgress(0);
        } else {
            videoFader.setProgress(100);
        }

        players[d].setPlayWhenReady(false);

        Toast.makeText(
                this, "Video loaded to Deck " +
                (d == 0 ? "A" : "B"),
                Toast.LENGTH_SHORT
        ).show();
    }

    private void togglePlay(int d) {

        if (players[d] == null ||
                players[d].getMediaItemCount() == 0) {
            toast("Load a video first");
            return;
        }

        if (players[d].isPlaying()) {
            players[d].pause();
        } else {
            players[d].play();
        }
    }

    private void stopDeck(int d) {
        if (players[d] != null) {
            players[d].pause();
            players[d].seekTo(0);
        }
    }

    private void applyAudioMix(int value) {

        if (players[0] == null || players[1] == null) return;

        float a = (100 - value) / 100f;
        float b = value / 100f;

        players[0].setVolume(a);
        players[1].setVolume(b);
    }

    private void applyVideoMix(int value) {

        if (textures[0] == null || textures[1] == null) return;

        float a = (100 - value) / 100f;
        float b = value / 100f;

        textures[0].setAlpha(a);
        textures[1].setAlpha(b);

        if (value < 50) {
            textures[0].bringToFront();
            textures[1].bringToFront();
        } else {
            textures[1].bringToFront();
            textures[0].bringToFront();
        }
    }

    private void toast(String message) {
        Toast.makeText(
                this, message, Toast.LENGTH_SHORT
        ).show();
    }

    @Override
    protected void onDestroy() {

        for (int i = 0; i < 2; i++) {
            if (players[i] != null) {
                players[i].release();
                players[i] = null;
            }

            if (surfaces[i] != null) {
                surfaces[i].release();
                surfaces[i] = null;
            }
        }

        super.onDestroy();
    }
}
