
package com.richydj.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.TextureView;
import android.view.Surface;
import android.view.SurfaceTexture;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.media3.common.MediaItem;
import androidx.media3.common.Player;
import androidx.media3.common.PlaybackParameters;
import androidx.media3.common.PlaybackException;
import androidx.media3.common.util.UnstableApi;
import androidx.media3.exoplayer.ExoPlayer;

@UnstableApi
public class MainActivity extends Activity {

    private final int BG = Color.rgb(10, 14, 21);
    private final int PANEL = Color.rgb(25, 34, 47);
    private final int ACCENT = Color.rgb(0, 220, 190);

    private ExoPlayer[] players = new ExoPlayer[2];
    private TextureView[] outputLayers = new TextureView[2];
    private Surface[] surfaces = new Surface[2];

    private TextView[] names = new TextView[2];
    private TextView[] pitchLabels = new TextView[2];
    private TextView outputStatus;

    private SeekBar videoFader;
    private SeekBar audioFader;

    private long[] cuePositions = {0, 0};
    private float[] deckSpeed = {1f, 1f};

    private int selectedDeck = 0;
    private static final int PICK_VIDEO = 100;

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

    private LinearLayout horizontal() {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER);
        return row;
    }

    private void buildInterface() {

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(6), dp(3), dp(6), dp(3));
        root.setBackgroundColor(BG);

        root.addView(label(
                "RICHY DJ 2.0  |  AUDIO & VIDEO",
                17, ACCENT
        ), new LinearLayout.LayoutParams(-1, dp(34)));

        FrameLayout output = new FrameLayout(this);
        output.setBackgroundColor(Color.BLACK);

        outputLayers[0] = new TextureView(this);
        outputLayers[1] = new TextureView(this);

        outputLayers[0].setOpaque(true);
        outputLayers[1].setOpaque(false);

        outputLayers[0].setAlpha(1f);
        outputLayers[1].setAlpha(0f);

        output.addView(outputLayers[0],
                new FrameLayout.LayoutParams(-1, -1));

        output.addView(outputLayers[1],
                new FrameLayout.LayoutParams(-1, -1));

        outputStatus = label(
                "RICHY DJ VIDEO OUTPUT\n\nLOAD A VIDEO TO BEGIN",
                16, ACCENT
        );

        output.addView(outputStatus,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout.LayoutParams outputParams =
                new LinearLayout.LayoutParams(-1, 0, 1);

        outputParams.setMargins(0, dp(3), 0, dp(4));
        root.addView(output, outputParams);

        LinearLayout decks = horizontal();

        decks.addView(createDeck(0),
                new LinearLayout.LayoutParams(0, dp(255), 1));

        decks.addView(createDeck(1),
                new LinearLayout.LayoutParams(0, dp(255), 1));

        root.addView(decks);

        LinearLayout mixer = new LinearLayout(this);
        mixer.setOrientation(LinearLayout.HORIZONTAL);
        mixer.setBackgroundColor(PANEL);
        mixer.setPadding(dp(5), dp(2), dp(5), dp(2));

        LinearLayout audio = new LinearLayout(this);
        audio.setOrientation(LinearLayout.VERTICAL);
        audio.addView(label("AUDIO CROSSFADE", 9, ACCENT));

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
        box.setPadding(dp(3), dp(3), dp(3), dp(3));
        box.setBackgroundColor(PANEL);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(255), 1);

        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        box.setLayoutParams(params);

        box.addView(label(d == 0 ? "DECK A" : "DECK B",
                14, ACCENT));

        names[d] = label("No video loaded", 10, Color.WHITE);
        box.addView(names[d]);

        JogWheel wheel = new JogWheel(d);

        LinearLayout.LayoutParams wheelParams =
                new LinearLayout.LayoutParams(dp(125), dp(125));

        wheelParams.setMargins(0, dp(3), 0, dp(3));
        box.addView(wheel, wheelParams);

        LinearLayout controls = horizontal();

        Button load = button("LOAD");
        load.setOnClickListener(v -> chooseVideo(d));

        Button play = button("PLAY");
        play.setOnClickListener(v -> togglePlay(d));

        Button stop = button("STOP");
        stop.setOnClickListener(v -> stopDeck(d));

        controls.addView(load,
                new LinearLayout.LayoutParams(0, dp(35), 1));
        controls.addView(play,
                new LinearLayout.LayoutParams(0, dp(35), 1));
        controls.addView(stop,
                new LinearLayout.LayoutParams(0, dp(35), 1));

        box.addView(controls);

        LinearLayout pitchRow = horizontal();

        Button slower = button("−");
        slower.setOnClickListener(v -> bendPitch(d, -0.02f));

        pitchLabels[d] = label("0%", 11, ACCENT);

        Button faster = button("+");
        faster.setOnClickListener(v -> bendPitch(d, 0.02f));

        pitchRow.addView(slower,
                new LinearLayout.LayoutParams(0, dp(34), 1));
        pitchRow.addView(pitchLabels[d],
                new LinearLayout.LayoutParams(0, dp(34), 2));
        pitchRow.addView(faster,
                new LinearLayout.LayoutParams(0, dp(34), 1));

        box.addView(pitchRow);

        SeekBar pitch = new SeekBar(this);
        pitch.setMax(40);
        pitch.setProgress(20);

        pitch.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    public void onProgressChanged(
                            SeekBar s, int value, boolean user) {
                        setPitch(d, 0.8f + value / 100f);
                    }
                    public void onStartTrackingTouch(SeekBar s) {}
                    public void onStopTrackingTouch(SeekBar s) {}
                }
        );

        box.addView(pitch);

        LinearLayout cueRow = horizontal();

        Button cueSave = button("SET CUE");
        cueSave.setOnClickListener(v -> saveCue(d));

        Button cueGo = button("CUE");
        cueGo.setOnClickListener(v -> returnToCue(d));

        cueRow.addView(cueSave,
                new LinearLayout.LayoutParams(0, dp(34), 1));
        cueRow.addView(cueGo,
                new LinearLayout.LayoutParams(0, dp(34), 1));

        box.addView(cueRow);

        return box;
    }

    private class JogWheel extends View {

        private Paint paint = new Paint(3);
        private float angle = 0f;
        private float previousAngle;
        private boolean dragging = false;
        private final int deck;

        JogWheel(int deck) {
            super(MainActivity.this);
            this.deck = deck;
            setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        }

        private float touchAngle(float x, float y) {
            return (float)Math.atan2(
                    y - getHeight() / 2f,
                    x - getWidth() / 2f
            );
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - dp(5);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(8, 10, 15));
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setColor(ACCENT);
            canvas.drawCircle(cx, cy, radius - dp(3), paint);

            paint.setColor(Color.DKGRAY);
            paint.setStrokeWidth(dp(1));

            for (int i = 0; i < 36; i++) {
                double a = Math.toRadians(i * 10 + angle);
                float x1 = cx + (float)Math.cos(a) * radius * 0.78f;
                float y1 = cy + (float)Math.sin(a) * radius * 0.78f;
                float x2 = cx + (float)Math.cos(a) * radius * 0.92f;
                float y2 = cy + (float)Math.sin(a) * radius * 0.92f;
                canvas.drawLine(x1, y1, x2, y2, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(PANEL);
            canvas.drawCircle(cx, cy, radius * 0.48f, paint);

            paint.setColor(ACCENT);
            canvas.drawCircle(cx, cy, radius * 0.11f, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(dp(11));
            paint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(
                    deck == 0 ? "A" : "B",
                    cx, cy + radius * 0.32f, paint
            );
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            float x = event.getX();
            float y = event.getY();

            switch (event.getAction()) {

                case MotionEvent.ACTION_DOWN:
                    previousAngle = touchAngle(x, y);
                    dragging = true;
                    return true;

                case MotionEvent.ACTION_MOVE:
                    if (dragging && players[deck] != null &&
                            players[deck].getMediaItemCount() > 0) {

                        float current = touchAngle(x, y);
                        float delta = current - previousAngle;

                        while (delta > Math.PI) delta -= 2 * Math.PI;
                        while (delta < -Math.PI) delta += 2 * Math.PI;

                        angle += (float)Math.toDegrees(delta);

                        long seekChange = (long)(
                                delta * 1200
                        );

                        long position = players[deck].getCurrentPosition();
                        long duration = players[deck].getDuration();

                        if (duration > 0) {
                            long target = Math.max(0,
                                    Math.min(duration,
                                            position + seekChange));
                            players[deck].seekTo(target);
                        }

                        previousAngle = current;
                        invalidate();
                    }
                    return true;

                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    dragging = false;
                    performClick();
                    return true;
            }

            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
        }
    }

    private void createPlayers() {

        for (int i = 0; i < 2; i++) {

            final int d = i;

            players[d] = new ExoPlayer.Builder(this).build();

            players[d].addListener(new Player.Listener() {

                @Override
                public void onPlaybackStateChanged(int state) {
                    if (state == Player.STATE_READY) {
                        names[d].setText("Video ready");
                        outputStatus.setVisibility(View.GONE);
                    }
                }

                @Override
                public void onPlayerError(PlaybackException error) {
                    names[d].setText("Playback error");

                    Toast.makeText(
                            MainActivity.this,
                            "Could not play Deck " +
                                    (d == 0 ? "A" : "B"),
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });

            outputLayers[d].setSurfaceTextureListener(
                    new TextureView.SurfaceTextureListener() {

                @Override
                public void onSurfaceTextureAvailable(
                        SurfaceTexture texture,
                        int width, int height) {

                    surfaces[d] = new Surface(texture);
                    players[d].setVideoSurface(surfaces[d]);
                }

                @Override
                public void onSurfaceTextureSizeChanged(
                        SurfaceTexture texture,
                        int width, int height) {}

                @Override
                public boolean onSurfaceTextureDestroyed(
                        SurfaceTexture texture) {

                    players[d].clearVideoSurface();

                    if (surfaces[d] != null) {
                        surfaces[d].release();
                        surfaces[d] = null;
                    }

                    return true;
                }

                @Override
                public void onSurfaceTextureUpdated(
                        SurfaceTexture texture) {}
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
        names[d].setText("Loading...");

        cuePositions[d] = 0;
        deckSpeed[d] = 1f;

        players[d].setMediaItem(MediaItem.fromUri(uri));
        players[d].prepare();
        players[d].pause();
        players[d].setPlaybackParameters(
                new PlaybackParameters(1f, 1f)
        );

        if (d == 0) {
            videoFader.setProgress(0);
        } else {
            videoFader.setProgress(100);
        }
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

    private void saveCue(int d) {
        if (players[d] == null ||
                players[d].getMediaItemCount() == 0) {
            toast("Load a video first");
            return;
        }

        cuePositions[d] = players[d].getCurrentPosition();
        toast("Deck " + (d == 0 ? "A" : "B") + " cue saved");
    }

    private void returnToCue(int d) {
        if (players[d] == null ||
                players[d].getMediaItemCount() == 0) {
            toast("Load a video first");
            return;
        }

        players[d].seekTo(cuePositions[d]);
        players[d].pause();
    }

    private void setPitch(int d, float speed) {

        speed = Math.max(0.8f, Math.min(1.2f, speed));
        deckSpeed[d] = speed;

        if (players[d] != null) {
            players[d].setPlaybackParameters(
                    new PlaybackParameters(speed, 1f)
            );
        }

        int percent = Math.round((speed - 1f) * 100f);
        pitchLabels[d].setText(
                (percent > 0 ? "+" : "") + percent + "%"
        );
    }

    private void bendPitch(int d, float change) {
        setPitch(d, deckSpeed[d] + change);
    }

    private void applyAudioMix(int value) {
        if (players[0] == null || players[1] == null) return;

        float a = (100 - value) / 100f;
        float b = value / 100f;

        players[0].setVolume(a);
        players[1].setVolume(b);
    }

    private void applyVideoMix(int value) {
        if (outputLayers[0] == null ||
                outputLayers[1] == null) return;

        outputLayers[0].setAlpha(1f);
        outputLayers[1].setAlpha(value / 100f);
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
                surfaces[i].releas
