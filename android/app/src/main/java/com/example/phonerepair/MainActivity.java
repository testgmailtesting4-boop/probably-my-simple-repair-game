package com.example.phonerepair;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Random;

public class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(16, 23, 42);
    private static final int MUTED = Color.rgb(183, 194, 216);
    private static final int GREEN = Color.rgb(99, 217, 159);

    private static final String[] TOOLS = {
        "Screwdriver", "Suction cup", "Spudger", "New screen",
        "New battery", "Charging port", "Soft brush", "Tester",
        "Backup drive", "USB data cable", "ROM flasher", "Tweezers"
    };

    private static final Repair[] REPAIRS = {
        new Repair(
            "Cracked screen",
            "A customer dropped their phone. The screen is cracked, but it still turns on.",
            "screen",
            false,
            100,
            new Step("Open the phone", "Remove the tiny case screws.", "Screwdriver"),
            new Step("Lift the broken screen", "Use gentle suction to lift the glass.", "Suction cup"),
            new Step("Fit the new screen", "Place a fresh screen onto the phone.", "New screen"),
            new Step("Test the repair", "Make sure the phone works again.", "Tester")
        ),
        new Repair(
            "Battery won't hold a charge",
            "This phone keeps turning off. The customer thinks it needs a new battery.",
            "battery",
            false,
            100,
            new Step("Open the phone", "Remove the tiny case screws.", "Screwdriver"),
            new Step("Disconnect the old battery", "Carefully lift the battery connector.", "Spudger"),
            new Step("Install a fresh battery", "Fit the replacement battery in place.", "New battery"),
            new Step("Test the repair", "Check that the phone powers on.", "Tester")
        ),
        new Repair(
            "Phone won't charge",
            "The charging cable feels loose. The port may be dirty or damaged.",
            "charging",
            false,
            100,
            new Step("Clean the charging port", "Brush away dust gently.", "Soft brush"),
            new Step("Remove the old port", "Carefully loosen the charging port.", "Spudger"),
            new Step("Fit a new charging port", "Put the replacement port in place.", "Charging port"),
            new Step("Test the repair", "Check that the phone starts charging.", "Tester")
        ),
        new Repair(
            "Install a custom ROM",
            "The customer wants a fresh community-built Android system. Back up their data first—unlocking and flashing can erase the phone.",
            "rom",
            true,
            150,
            new Step("Back up customer data", "Save their files before changing the phone software.", "Backup drive"),
            new Step("Connect phone to laptop", "Use a data-capable USB cable and check the connection.", "USB data cable"),
            new Step("Flash the custom ROM", "Install the customer's chosen ROM package.", "ROM flasher"),
            new Step("Verify the new system", "Check that Android starts and the phone works.", "Tester")
        )
    };

    private final Random random = new Random();
    private TextView scoreView;
    private TextView customerView;
    private TextView issueView;
    private TextView descriptionView;
    private PhoneDiagramView phoneView;
    private LaptopDiagramView laptopView;
    private LinearLayout laptopDevice;
    private TextView usbCableView;
    private TextView toolsTitleView;
    private TextView stepCountView;
    private TextView stepTitleView;
    private TextView stepDescriptionView;
    private TextView feedbackView;
    private TextView fixedCountView;
    private LinearLayout toolsLayout;
    private Button nextButton;
    private Repair repair;
    private int stepIndex;
    private int score;
    private int fixedCount;
    private int lastRepairIndex = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(14), dp(18), dp(24));
        page.setBackgroundColor(BACKGROUND);
        scroll.addView(page);

        addHeader(page);
        customerView = addText(page, "", 12, Color.rgb(146, 168, 215), true);
        addGap(page, 8);
        issueView = addText(page, "", 23, Color.WHITE, true);
        addGap(page, 5);
        descriptionView = addText(page, "", 15, MUTED, false);
        descriptionView.setLineSpacing(dp(2), 1f);

        FrameLayout phoneArea = new FrameLayout(this);
        phoneArea.setBackground(background(Color.rgb(18, 27, 48), 16, Color.rgb(60, 75, 108)));
        FrameLayout.LayoutParams phoneAreaParams =
            new FrameLayout.LayoutParams(-1, dp(232));
        phoneAreaParams.topMargin = dp(18);
        phoneAreaParams.bottomMargin = dp(18);
        page.addView(phoneArea, phoneAreaParams);

        LinearLayout workbench = new LinearLayout(this);
        workbench.setGravity(Gravity.CENTER);
        workbench.setOrientation(LinearLayout.HORIZONTAL);
        workbench.setPadding(dp(6), dp(8), dp(6), dp(8));
        phoneArea.addView(workbench, new FrameLayout.LayoutParams(-1, -1));

        phoneView = new PhoneDiagramView(this);
        workbench.addView(phoneView, new LinearLayout.LayoutParams(0, -1, 1f));

        usbCableView = new TextView(this);
        usbCableView.setText("↔");
        usbCableView.setTextSize(18);
        usbCableView.setTextColor(MUTED);
        usbCableView.setGravity(Gravity.CENTER);
        usbCableView.setVisibility(View.GONE);
        workbench.addView(usbCableView, new LinearLayout.LayoutParams(dp(20), -1));

        laptopDevice = new LinearLayout(this);
        laptopDevice.setGravity(Gravity.CENTER);
        laptopDevice.setOrientation(LinearLayout.VERTICAL);
        laptopDevice.setVisibility(View.GONE);
        TextView laptopCaption = addText(laptopDevice, "ROM WORKSTATION", 10, MUTED, true);
        laptopCaption.setGravity(Gravity.CENTER);
        laptopView = new LaptopDiagramView(this);
        laptopDevice.addView(laptopView, new LinearLayout.LayoutParams(-1, dp(126)));
        workbench.addView(laptopDevice, new LinearLayout.LayoutParams(0, -2, 1.15f));

        LinearLayout stepCard = new LinearLayout(this);
        stepCard.setOrientation(LinearLayout.VERTICAL);
        stepCard.setPadding(dp(15), dp(13), dp(15), dp(13));
        stepCard.setBackground(background(Color.rgb(32, 46, 76), 12, Color.rgb(62, 82, 122)));
        page.addView(stepCard, matchWrap());

        stepCountView = addText(stepCard, "", 12, MUTED, false);
        stepTitleView = addText(stepCard, "", 17, Color.WHITE, true);
        addGap(stepCard, 5);
        stepDescriptionView = addText(stepCard, "", 14, MUTED, false);

        feedbackView = addText(page, "", 14, MUTED, false);
        feedbackView.setMinHeight(dp(42));
        feedbackView.setGravity(Gravity.CENTER_VERTICAL);
        toolsTitleView = addText(page, "Pick a tool:", 14, Color.WHITE, true);
        toolsLayout = new LinearLayout(this);
        toolsLayout.setOrientation(LinearLayout.VERTICAL);
        page.addView(toolsLayout, matchWrap());

        nextButton = new Button(this);
        nextButton.setText("Help the next customer");
        nextButton.setTextColor(Color.rgb(16, 37, 28));
        nextButton.setAllCaps(false);
        nextButton.setBackground(background(GREEN, 12, GREEN));
        nextButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams nextParams = matchWrap();
        nextParams.topMargin = dp(14);
        page.addView(nextButton, nextParams);
        nextButton.setOnClickListener(view -> loadRepair());

        fixedCountView = addText(page, "Phones fixed: 0", 14, MUTED, false);
        fixedCountView.setPadding(0, dp(20), 0, 0);

        setContentView(scroll);
        loadRepair();
    }

    private void addHeader(LinearLayout page) {
        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setOrientation(LinearLayout.HORIZONTAL);

        TextView icon = new TextView(this);
        icon.setText("🔧");
        icon.setTextSize(26);
        icon.setGravity(Gravity.CENTER);
        icon.setBackground(background(Color.rgb(27, 41, 70), 15, Color.rgb(60, 83, 126)));
        header.addView(icon, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout titleBox = new LinearLayout(this);
        titleBox.setOrientation(LinearLayout.VERTICAL);
        titleBox.setPadding(dp(11), 0, 0, 0);
        addText(titleBox, "Fix-It Phone Shop", 20, Color.WHITE, true);
        addText(titleBox, "Your tiny repair business", 12, MUTED, false);
        header.addView(titleBox, new LinearLayout.LayoutParams(0, -2, 1));

        LinearLayout wallet = new LinearLayout(this);
        wallet.setGravity(Gravity.CENTER);
        wallet.setOrientation(LinearLayout.VERTICAL);
        wallet.setPadding(dp(11), dp(5), dp(11), dp(5));
        wallet.setBackground(background(Color.rgb(25, 36, 60), 12, Color.rgb(52, 67, 101)));
        addText(wallet, "EARNED", 10, MUTED, true);
        scoreView = addText(wallet, "$0", 20, Color.rgb(255, 209, 102), true);
        header.addView(wallet, new LinearLayout.LayoutParams(-2, -2));

        LinearLayout.LayoutParams headerParams = matchWrap();
        headerParams.bottomMargin = dp(20);
        page.addView(header, headerParams);
    }

    private void loadRepair() {
        int nextIndex = random.nextInt(REPAIRS.length);
        if (REPAIRS.length > 1 && nextIndex == lastRepairIndex) {
            nextIndex = (nextIndex + 1) % REPAIRS.length;
        }
        lastRepairIndex = nextIndex;
        repair = REPAIRS[nextIndex];
        stepIndex = 0;

        customerView.setText("CUSTOMER " + (fixedCount + 1));
        issueView.setText(repair.issue);
        descriptionView.setText(repair.description);
        phoneView.setComponent(repair.component);
        laptopDevice.setVisibility(repair.laptop ? View.VISIBLE : View.GONE);
        usbCableView.setVisibility(repair.laptop ? View.VISIBLE : View.GONE);
        toolsTitleView.setText(repair.laptop ? "Choose a workstation tool:" : "Pick a tool:");
        laptopView.setStatus(repair.laptop ? "Waiting for backup..." : "");
        laptopView.setProgress(0);
        feedbackView.setText("Choose the right tool to begin.");
        feedbackView.setTextColor(MUTED);
        nextButton.setVisibility(View.GONE);
        renderStep();
    }

    private void renderStep() {
        Step step = repair.steps[stepIndex];
        stepCountView.setText("STEP " + (stepIndex + 1) + " OF " + repair.steps.length);
        stepTitleView.setText(step.title);
        stepDescriptionView.setText(step.description);
        toolsLayout.removeAllViews();
        if (repair.laptop) {
            String[] statuses = {
                "Waiting for backup...",
                "Connect USB device...",
                "ROM package ready...",
                "System check..."
            };
            laptopView.setStatus(statuses[stepIndex]);
            laptopView.setProgress(stepIndex * 25);
        }

        for (int i = 0; i < TOOLS.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, TOOLS.length); j++) {
                String tool = TOOLS[j];
                Button button = new Button(this);
                button.setText(tool);
                button.setTextSize(13);
                button.setTextColor(Color.WHITE);
                button.setAllCaps(false);
                button.setBackground(background(Color.rgb(32, 44, 71), 11, Color.rgb(59, 74, 105)));
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(0, dp(52), 1);
                buttonParams.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(button, buttonParams);
                button.setOnClickListener(view -> chooseTool(tool));
            }
            toolsLayout.addView(row, matchWrap());
        }
    }

    private void chooseTool(String tool) {
        Step step = repair.steps[stepIndex];
        if (!step.tool.equals(tool)) {
            feedbackView.setText("Not quite. Try another tool!");
            feedbackView.setTextColor(Color.rgb(255, 154, 154));
            return;
        }

        stepIndex++;
        if (stepIndex == repair.steps.length) {
            finishRepair();
        } else {
            if (repair.laptop) {
                laptopView.setProgress(stepIndex * 25);
            }
            feedbackView.setText("Nice work! That did the trick.");
            feedbackView.setTextColor(GREEN);
            renderStep();
        }
    }

    private void finishRepair() {
        score += repair.reward;
        fixedCount++;
        scoreView.setText("$" + score);
        customerView.setText("REPAIR COMPLETE!");
        stepCountView.setText("GREAT JOB");
        stepTitleView.setText("Phone fixed!");
        stepDescriptionView.setText("Your customer is ready to go.");
        phoneView.setComponent("fixed");
        laptopView.setStatus(repair.laptop ? "ROM installed · boot OK" : "");
        laptopView.setProgress(100);
        feedbackView.setText("You earned $" + repair.reward + "!");
        feedbackView.setTextColor(GREEN);
        fixedCountView.setText("Phones fixed: " + fixedCount);
        toolsLayout.removeAllViews();
        nextButton.setVisibility(View.VISIBLE);
    }

    private TextView addText(LinearLayout parent, String text, float size, int color, boolean bold) {
        TextView view = new TextView(this);
        view.setText(text);
        view.setTextSize(size);
        view.setTextColor(color);
        if (bold) {
            view.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        parent.addView(view, matchWrap());
        return view;
    }

    private void addGap(LinearLayout parent, int height) {
        View gap = new View(this);
        parent.addView(gap, new LinearLayout.LayoutParams(1, dp(height)));
    }

    private LinearLayout.LayoutParams matchWrap() {
        return new LinearLayout.LayoutParams(-1, -2);
    }

    private GradientDrawable background(int color, int radius, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(radius));
        drawable.setStroke(dp(1), strokeColor);
        return drawable;
    }

    private int dp(int value) {
        return Math.round(value * getResources().getDisplayMetrics().density);
    }

    private static class PhoneDiagramView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private String component = "battery";

        PhoneDiagramView(Activity activity) {
            super(activity);
            setContentDescription("Opened smartphone showing cameras, motherboard, battery and charging port");
        }

        void setComponent(String component) {
            this.component = component;
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale = Math.min(getWidth() / 180f, getHeight() / 250f);
            canvas.save();
            canvas.translate((getWidth() - 180 * scale) / 2f, (getHeight() - 250 * scale) / 2f);
            canvas.scale(scale, scale);

            fill(paint, Color.rgb(78, 96, 120));
            canvas.drawRoundRect(22, 5, 158, 240, 22, 22, paint);
            stroke(paint, Color.rgb(212, 221, 235), 2);
            canvas.drawRoundRect(22, 5, 158, 240, 22, 22, paint);
            fill(paint, Color.rgb(21, 29, 43));
            canvas.drawRoundRect(29, 12, 151, 233, 17, 17, paint);
            fill(paint, Color.rgb(32, 44, 59));
            canvas.drawRoundRect(39, 22, 141, 223, 12, 12, paint);

            fill(paint, Color.rgb(48, 58, 75));
            canvas.drawRoundRect(47, 29, 133, 53, 5, 5, paint);
            fill(paint, Color.rgb(16, 24, 37));
            canvas.drawCircle(60, 41, 8, paint);
            canvas.drawCircle(84, 41, 8, paint);
            stroke(paint, Color.rgb(145, 162, 186), 3);
            canvas.drawCircle(60, 41, 8, paint);
            canvas.drawCircle(84, 41, 8, paint);
            fill(paint, Color.rgb(54, 96, 122));
            canvas.drawCircle(60, 41, 3, paint);
            canvas.drawCircle(84, 41, 3, paint);
            fill(paint, Color.rgb(217, 184, 102));
            canvas.drawRoundRect(105, 34, 126, 47, 4, 4, paint);

            int displayColor = "screen".equals(component) ? Color.rgb(230, 160, 67) : Color.rgb(38, 57, 78);
            fill(paint, displayColor);
            canvas.drawRect(48, 61, 132, 97, paint);
            stroke(paint, Color.rgb(85, 112, 139), 1.5f);
            canvas.drawRect(48, 61, 132, 97, paint);
            fill(paint, Color.rgb(52, 76, 102));
            canvas.drawRoundRect(52, 67, 78, 90, 3, 3, paint);

            int boardColor = "rom".equals(component) ? Color.rgb(234, 162, 64) :
                ("fixed".equals(component) ? Color.rgb(60, 191, 145) : Color.rgb(37, 76, 71));
            fill(paint, boardColor);
            canvas.drawRoundRect(48, 103, 76, 138, 5, 5, paint);
            stroke(paint, Color.rgb(117, 170, 144), 2);
            canvas.drawRoundRect(48, 103, 76, 138, 5, 5, paint);
            fill(paint, Color.rgb(21, 37, 45));
            canvas.drawRoundRect(53, 109, 71, 119, 2, 2, paint);
            fill(paint, Color.rgb(185, 168, 117));
            canvas.drawRect(53, 123, 62, 131, paint);
            fill(paint, Color.rgb(211, 184, 110));
            canvas.drawRect(76, 104, 83, 112, paint);
            canvas.drawRect(76, 119, 83, 127, paint);
            canvas.drawRect(76, 134, 83, 139, paint);

            int batteryColor = "battery".equals(component) ? Color.rgb(230, 160, 67) : Color.rgb(48, 83, 64);
            fill(paint, batteryColor);
            canvas.drawRoundRect(87, 103, 132, 188, 7, 7, paint);
            stroke(paint, Color.rgb(139, 169, 149), 2);
            canvas.drawRoundRect(87, 103, 132, 188, 7, 7, paint);
            fill(paint, Color.rgb(210, 189, 124));
            canvas.drawRoundRect(101, 99, 118, 104, 2, 2, paint);
            stroke(paint, Color.rgb(133, 165, 143), 2);
            canvas.drawLine(99, 142, 120, 142, paint);
            text(paint, Color.rgb(198, 217, 205), 7);
            canvas.drawText("Li-ion", 98, 132, paint);
            paint.setTextSize(6);
            canvas.drawText("3.85 V", 99, 153, paint);

            stroke(paint, Color.rgb(215, 187, 114), 3);
            Path flex = new Path();
            flex.moveTo(58, 139);
            flex.lineTo(58, 157);
            flex.lineTo(84, 157);
            canvas.drawPath(flex, paint);
            stroke(paint, Color.rgb(189, 155, 97), 3);
            Path lowerFlex = new Path();
            lowerFlex.moveTo(108, 189);
            lowerFlex.lineTo(108, 201);
            lowerFlex.lineTo(125, 201);
            lowerFlex.lineTo(125, 212);
            canvas.drawPath(lowerFlex, paint);

            fill(paint, Color.rgb(38, 61, 77));
            canvas.drawRoundRect(51, 163, 82, 189, 4, 4, paint);
            stroke(paint, Color.rgb(114, 145, 164), 1.5f);
            canvas.drawRoundRect(51, 163, 82, 189, 4, 4, paint);
            int portColor = "charging".equals(component) ? Color.rgb(230, 160, 67) : Color.rgb(60, 89, 101);
            fill(paint, portColor);
            canvas.drawRoundRect(63, 194, 94, 212, 4, 4, paint);
            stroke(paint, Color.rgb(144, 170, 176), 2);
            canvas.drawRoundRect(63, 194, 94, 212, 4, 4, paint);
            fill(paint, Color.rgb(17, 25, 35));
            canvas.drawRoundRect(71, 216, 85, 221, 2, 2, paint);

            fill(paint, Color.rgb(215, 220, 229));
            canvas.drawCircle(36, 26, 2, paint);
            canvas.drawCircle(144, 26, 2, paint);
            canvas.drawCircle(36, 218, 2, paint);
            canvas.drawCircle(144, 218, 2, paint);
            canvas.restore();
        }

        private static void fill(Paint paint, int color) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
        }

        private static void stroke(Paint paint, int color, float width) {
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(width);
            paint.setColor(color);
        }

        private static void text(Paint paint, int color, float size) {
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(color);
            paint.setTextSize(size);
            paint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
        }
    }

    private static class LaptopDiagramView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private String status = "Waiting for backup...";
        private int progress;

        LaptopDiagramView(Activity activity) {
            super(activity);
            setContentDescription("Laptop showing a custom ROM installation progress");
        }

        void setStatus(String status) {
            this.status = status;
            invalidate();
        }

        void setProgress(int progress) {
            this.progress = Math.max(0, Math.min(100, progress));
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            float scale = Math.min(getWidth() / 230f, getHeight() / 155f);
            canvas.save();
            canvas.translate((getWidth() - 230 * scale) / 2f, (getHeight() - 155 * scale) / 2f);
            canvas.scale(scale, scale);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Color.rgb(104, 121, 145));
            canvas.drawRoundRect(21, 8, 209, 128, 9, 9, paint);
            paint.setColor(Color.rgb(9, 15, 23));
            canvas.drawRoundRect(29, 16, 201, 119, 4, 4, paint);

            paint.setColor(Color.rgb(126, 240, 176));
            paint.setTextSize(9);
            paint.setTypeface(android.graphics.Typeface.create("monospace", android.graphics.Typeface.BOLD));
            canvas.drawText("CUSTOM ROM TOOL", 40, 35, paint);
            paint.setColor(Color.rgb(96, 117, 137));
            canvas.drawText("DEVICE: CONNECTED", 40, 51, paint);
            paint.setColor(Color.rgb(214, 226, 239));
            paint.setTextSize(8);
            String visibleStatus = status.length() > 25 ? status.substring(0, 22) + "..." : status;
            canvas.drawText(visibleStatus, 40, 70, paint);

            paint.setColor(Color.rgb(41, 54, 80));
            canvas.drawRoundRect(40, 82, 190, 90, 4, 4, paint);
            paint.setColor(Color.rgb(99, 217, 159));
            canvas.drawRoundRect(40, 82, 40 + (150 * progress / 100f), 90, 4, 4, paint);
            paint.setColor(Color.rgb(126, 240, 176));
            paint.setTextSize(7);
            canvas.drawText("BACKUP  ·  FLASH  ·  VERIFY", 40, 105, paint);

            paint.setColor(Color.rgb(174, 187, 205));
            canvas.drawRoundRect(5, 128, 225, 141, 4, 4, paint);
            paint.setColor(Color.rgb(95, 111, 133));
            canvas.drawRoundRect(93, 128, 137, 132, 1, 1, paint);
            paint.setColor(Color.rgb(66, 79, 98));
            canvas.drawRoundRect(82, 142, 148, 146, 2, 2, paint);
            canvas.restore();
        }
    }

    private static class Repair {
        final String issue;
        final String description;
        final String component;
        final boolean laptop;
        final int reward;
        final Step[] steps;

        Repair(String issue, String description, String component, boolean laptop, int reward, Step... steps) {
            this.issue = issue;
            this.description = description;
            this.component = component;
            this.laptop = laptop;
            this.reward = reward;
            this.steps = steps;
        }
    }

    private static class Step {
        final String title;
        final String description;
        final String tool;

        Step(String title, String description, String tool) {
            this.title = title;
            this.description = description;
            this.tool = tool;
        }
    }
}
