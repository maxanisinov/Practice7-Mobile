package com.example.trafficlights;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.content.res.ColorStateList;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;

public class MainActivity extends AppCompatActivity {

    private ConstraintLayout myConstraintLayout;
    private TextView myTextView;
    private TextView timerText;

    private Button redButton;
    private Button yellowButton;
    private Button greenButton;
    private Button autoButton;

    private CountDownTimer timer;

    private boolean autoMode = false;
    private int autoColor = 0;

    private int manualColor = R.color.redColor;
    private int manualText = R.string.red;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        myConstraintLayout = findViewById(R.id.root_layout);
        myTextView = findViewById(R.id.textViewInfo);
        timerText = findViewById(R.id.textViewTimer);

        redButton = findViewById(R.id.button_red);
        yellowButton = findViewById(R.id.button_yellow);
        greenButton = findViewById(R.id.button_green);
        autoButton = findViewById(R.id.button_auto);

        // Обработка нажатия жёлтой кнопки
        yellowButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setManualColor(R.color.yellowColor, R.string.yellow);
            }
        });
    }

    // Красный цвет
    public void onRedButtonClick(View view) {
        setManualColor(R.color.redColor, R.string.red);
    }

    // Зелёный цвет
    public void onGreenButtonClick(View view) {
        setManualColor(R.color.greenColor, R.string.green);
    }

    // Изменение цвета фона и надписи
    private void setManualColor(int color, int text) {
        manualColor = color;
        manualText = text;

        myTextView.setText(text);

        myConstraintLayout.setBackgroundColor(
                ContextCompat.getColor(this, color));
    }

    // Включение и выключение авторежима
    public void onAutoButtonClick(View view) {
        if (autoMode) {
            stopAuto();
        } else {
            autoMode = true;
            autoColor = 0;

            autoButton.setText(R.string.stop);

            myConstraintLayout.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.grayColor));

            setManualButtons(false);

            showAutoColor();
            startTimer();
        }
    }

    // Блокировка ручных кнопок
    private void setManualButtons(boolean enabled) {
        redButton.setEnabled(enabled);
        yellowButton.setEnabled(enabled);
        greenButton.setEnabled(enabled);

        int textColor;

        if (enabled) {
            textColor = R.color.textLight;
        } else {
            textColor = R.color.textDark;
        }

        redButton.setTextColor(ContextCompat.getColor(this, textColor));
        yellowButton.setTextColor(ContextCompat.getColor(this, textColor));
        greenButton.setTextColor(ContextCompat.getColor(this, textColor));
    }

    // Изменение цвета кнопки
    private void setButtonColor(Button button, int color) {
        button.setBackgroundTintList(ColorStateList.valueOf(
                ContextCompat.getColor(this, color)));
    }

    // Переключение цветов кнопок
    private void showAutoColor() {
        setButtonColor(redButton, R.color.inactiveColor);
        setButtonColor(yellowButton, R.color.inactiveColor);
        setButtonColor(greenButton, R.color.inactiveColor);

        if (autoColor == 0) {
            setButtonColor(redButton, R.color.redColor);
            myTextView.setText(R.string.red);

        } else if (autoColor == 1) {
            setButtonColor(yellowButton, R.color.yellowColor);
            myTextView.setText(R.string.yellow);

        } else {
            setButtonColor(greenButton, R.color.greenColor);
            myTextView.setText(R.string.green);
        }
    }

    // Запуск таймера на одну минуту
    private void startTimer() {
        int duration = getResources()
                .getInteger(R.integer.timer_duration);

        int interval = getResources()
                .getInteger(R.integer.timer_interval);

        timer = new CountDownTimer(duration, interval) {

            @Override
            public void onTick(long millisUntilFinished) {
                long seconds = (millisUntilFinished + 999) / 1000;

                timerText.setText(getString(
                        R.string.timer_format,
                        seconds / 60,
                        seconds % 60));
            }

            @Override
            public void onFinish() {
                if (autoMode) {
                    autoColor++;

                    if (autoColor > 2) {
                        autoColor = 0;
                    }

                    showAutoColor();
                    startTimer();
                }
            }
        }.start();
    }

    // Остановка авторежима
    private void stopAuto() {
        autoMode = false;

        if (timer != null) {
            timer.cancel();
            timer = null;
        }

        autoButton.setText(R.string.auto);
        timerText.setText(R.string.timer_default);

        setManualButtons(true);

        setButtonColor(redButton, R.color.buttonColor);
        setButtonColor(yellowButton, R.color.buttonColor);
        setButtonColor(greenButton, R.color.buttonColor);

        setManualColor(manualColor, manualText);
    }

    @Override
    protected void onDestroy() {
        if (timer != null) {
            timer.cancel();
        }

        super.onDestroy();
    }
}