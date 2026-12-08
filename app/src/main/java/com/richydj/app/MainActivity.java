package com.richydj.app;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.widget.TextView;
import android.view.Gravity;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().getDecorView().setSystemUiVisibility(
                5894 | 1024 | 512
        );

        TextView screen = new TextView(this);

        screen.setText("RICHY DJ 2.0\nAUDIO & VIDEO EDITION");
        screen.setTextSize(28);
        screen.setTextColor(Color.rgb(0, 220, 190));
        screen.setGravity(Gravity.CENTER);
        screen.setBackgroundColor(Color.rgb(12, 17, 25));

        setContentView(screen);
    }
                            }
