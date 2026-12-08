
package com.richydj.app;

import android.app.Activity;
import android.os.Bundle;
import android.content.Intent;
import android.net.Uri;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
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
    private SeekBar[] pitchBars = new SeekBar[2];

    private TextView outputStatus;

    private SeekBar audioFader;
    private SeekBar videoFader;

    private long[] cuePositions = {0, 0};
    private float[] deckSpeed = {1f, 1f};

    private int selectedDeck = 0;
    private static final int PICK_VIDEO = 100;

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
        root.setPadding(dp(5), dp(3), dp(5), dp(3));
        root.setBackgroundColor(BG);

        root.addView(label(
                "RICHY DJ 2.0 | AUDIO & VIDEO",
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
                15, ACCENT
        );

        output.addView(outputStatus,
                new FrameLayout.LayoutParams(-1, -1));

        LinearLayout.LayoutParams outputParams =
                new LinearLayout.LayoutParams(-1, 0, 1);

        outputParams.setMargins(0, dp(3), 0, dp(4));
        root.addView(output, outputParams);

        LinearLayout decks = horizontal();

        decks.addView(createDeck(0),
                new LinearLayout.LayoutParams(0, dp(220), 1));

        decks.addView(createDeck(1),
                new LinearLayout.LayoutParams(0, dp(220), 1));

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
                    @Override
                    public void onProgressChanged(
                            SeekBar s, int value, boolean user) {
                        applyAudioMix(value);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar s) {}

                    @Override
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
                    @Override
                    public void onProgressChanged(
                            SeekBar s, int value, boolean user) {
                        applyVideoMix(value);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar s) {}

                    @Override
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

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(0, dp(220), 1);

        params.setMargins(dp(2), dp(2), dp(2), dp(2));
        box.setLayoutParams(params);

        box.addView(label(
                d == 0 ? "DECK A" : "DECK B",
                13, ACCENT
        ));

        names[d] = label("No video loaded", 9, Color.WHITE);
        box.addView(names[d]);

        JogWheel wheel = new JogWheel(d);

        LinearLayout.LayoutParams wheelParams =
                new LinearLayout.LayoutParams(dp(105), dp(105));

        wheelParams.setMargins(0, dp(2), 0, dp(2));
        box.addView(wheel, wheelParams);

        LinearLayout controls = horizontal();

        Button load = button("LOAD");
        load.setOnClickListener(v -> chooseVideo(d));

        Button play = button("PLAY");
        play.setOnClickListener(v -> togglePlay(d));

        Button stop = button("STOP");
        stop.setOnClickListener(v -> stopDeck(d));

        controls.addView(load,
                new LinearLayout.LayoutParams(0, dp(32), 1));

        controls.addView(play,
                new LinearLayout.LayoutParams(0, dp(32), 1));

        controls.addView(stop,
                new LinearLayout.LayoutParams(0, dp(32), 1));

        box.addView(controls);

        LinearLayout pitchRow = horizontal();

        Button slower = button("-");
        slower.setOnClickListener(v -> bendPitch(d, -0.02f));

        pitchLabels[d] = label("0%", 10, ACCENT);

        Button faster = button("+");
        faster.setOnClickListener(v -> bendPitch(d, 0.02f));

        pitchRow.addView(slower,
                new LinearLayout.LayoutParams(0, dp(30), 1));

        pitchRow.addView(pitchLabels[d],
                new LinearLayout.LayoutParams(0, dp(30), 2));

        pitchRow.addView(faster,
                new LinearLayout.LayoutParams(0, dp(30), 1));

        box.addView(pitchRow);

        pitchBars[d] = new SeekBar(this);
        pitchBars[d].setMax(40);
        pitchBars[d].setProgress(20);

        pitchBars[d].setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar s, int value, boolean user) {
                        setPitch(d, 0.8f + value / 100f);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar s) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar s) {}
                }
        );

        box.addView(pitchBars[d]);

        LinearLayout cueRow = horizontal();

        Button setCue = button("SET CUE");
        setCue.setOnClickListener(v -> saveCue(d));

        Button goCue = button("CUE");
        goCue.setOnClickListener(v -> returnToCue(d));

        cueRow.addView(setCue,
                new LinearLayout.LayoutParams(0, dp(30), 1));

        cueRow.addView(goCue,
                new LinearLayout.LayoutParams(0, dp(30), 1));

        box.addView(cueRow);

        return box;
    }

    private class JogWheel extends View {

        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int deck;

        private float angle = 0f;
        private float previousAngle = 0f;
        private boolean dragging = false;

        JogWheel(int deck) {
            super(MainActivity.this);
            this.deck = deck;
        }

        private float getTouchAngle(float x, float y) {
            return (float) Math.atan2(
                    y - getHeight() / 2f,
                    x - getWidth() / 2f
            );
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radius = Math.min(cx, cy) - dp(4);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(7, 10, 15));
            canvas.drawCircle(cx, cy, radius, paint);

            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(3));
            paint.setColor(ACCENT);
            canvas.drawCircle(cx, cy, radius - dp(2), paint);

            paint.setStrokeWidth(dp(1));
            paint.setColor(Color.DKGRAY);

            for (int i = 0; i < 36; i++) {
                double a = Math.toRadians(i * 10 + angle);

                float x1 = cx + (float) Math.cos(a) * radius * 0.78f;
                float y1 = cy + (float) Math.sin(a) * radius * 0.78f;
                float x2 = cx + (float) Math.cos(a) * radius * 0.94f;
                float y2 = cy + (float) Math.sin(a) * radius * 0.94f;

                canvas.drawLine(x1, y1, x2, y2, paint);
            }

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(PANEL);
            canvas.drawCircle(cx, cy, radius * 0.48f, paint);

            paint.setColor(ACCENT);
            canvas.drawCircle(cx, cy, radius * 0.10f, paint);

            paint.setColor(Color.WHITE);
            paint.setTextSize(dp(11));
            paint.setTextAlign(Paint.Align.CENTER);

            canvas.drawText(
                    deck == 0 ? "A" : "B",
                    cx, cy + radius * 0.30f, paint
            );
        }

        @Override
        public boolean onTouchEvent(MotionEvent event) {

            float x = event.getX();
            float y = event.getY();

            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                previousAngle = getTouchAngle(x, y);
                dragging = true;
                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_MOVE) {

                if (dragging && players[deck] != null &&
                        players[deck].getMediaItemCount() > 0) {

                    float currentAngle = getTouchAngle(x, y);
                    float delta = currentAngle - previousAngle;

                    while (delta > Math.PI) {
                        delta -= (float) (2 * Math.PI);
                    }

                    while (delta < -Math.PI) {
                        delta += (float) (2 * Math.PI);
                    }

                    angle += (float) Math.toDegrees(delta);

                    long duration = players[deck].getDuration();

                    if (duration > 0) {
                        long position =
                                players[deck].getCurrentPosition();

                        long change = (long) (delta * 1200);

                        long target = Math.max(
                                0, Math.min(duration, position + change)
                        );

                        players[deck].seekTo(target);
                    }

                    previousAngle = currentAngle;
                    invalidate();
                }

                return true;
            }

            if (event.getAction() == MotionEvent.ACTION_UP ||
                    event.getAction() == MotionEvent.ACTION_CANCEL) {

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

    private void chooseVideo(int deck) {

        selectedDeck = deck;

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

    private void loadVideo(int deck, Uri uri) {

        names[deck].setText("Loading...");

        cuePositions[deck] = 0;
        deckSpeed[deck] = 1f;

        pitchBars[deck].setProgress(20);

        players[deck].setMediaItem(MediaItem.fromUri(uri));
        players[deck].prepare();
        players[deck].pause();

        players[deck].setPlaybackParameters(
                new PlaybackParameters(1f, 1f)
        );

        if (deck == 0) {
            videoFader.setProgress(0);
        } else {
            videoFader.setProgress(100);
        }
    }

    private void togglePlay(int deck) {

        if (players[deck] == null ||
                players[deck].getMediaItemCount() == 0) {

            toast("Load a video first");
            return;
        }

        if (players[deck].isPlaying()) {
            players[deck].pause();
        } else {
            players[deck].play();
        }
    }

    private void stopDeck(int deck) {

        if (players[deck] != null) {
            players[deck].pause();
            players[deck].seekTo(0);
        }
    }

    private void saveCue(int deck) {

        if (players[deck] == null ||
                players[deck].getMediaItemCount() == 0) {

            toast("Load a video first");
            return;
        }

        cuePositions[deck] =
                players[deck].getCurrentPosition();

        toast("Deck " + (deck == 0 ? "A" : "B") + " cue saved");
    }

    private void returnToCue(int deck) {

        if (players[deck] == null ||
                players[deck].getMediaItemCount() == 0) {

            toast("Load a video first");
            return;
        }

        players[deck].seekTo(cuePositions[deck]);
        players[deck].pause();
    }

    private void setPitch(int deck, float speed) {

        speed = Math.max(0.8f, Math.min(1.2f, speed));
        deckSpeed[deck] = speed;

        if (players[deck] != null) {
            players[deck].setPlaybackParameters(
                    new PlaybackParameters(speed, 1f)
            );
        }

        int percent = Math.round((speed - 1f) * 100f);

        pitchLabels[deck].setText(
                (percent > 0 ? "+" : "") + percent + "%"
        );
    }

    private void bendPitch(int deck, float change) {

        float newSpeed = deckSpeed[deck] + change;

        newSpeed = Math.max(0.8f, Math.min(1.2f, newSpeed));

        int progress = Math.round((newSpeed - 0.8f) * 100f);

        pitchBars[deck].setProgress(progress);
    }

    private void applyAudioMix(int value) {

        if (players[0] == null || players[1] == null) {
            return;
        }

        float volumeA = (100 - value) / 100f;
        float volumeB = value / 100f;

        players[0].setVolume(volumeA);
        players[1].setVolume(volumeB);
    }

    private void applyVideoMix(int value) {

        if (outputLayers[0] == null ||
                outputLayers[1] == null) {
            return;
        }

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
   
