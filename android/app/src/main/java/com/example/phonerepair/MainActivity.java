package com.example.phonerepair;

import android.app.Activity;
import android.graphics.Color;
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
        "New battery", "Charging port", "Soft brush", "Tester"
    };

    private static final Repair[] REPAIRS = {
        new Repair(
            "Cracked screen",
            "A customer dropped their phone. The screen is cracked, but it still turns on.",
            "💥",
            new Step("Open the phone", "Remove the tiny case screws.", "Screwdriver"),
            new Step("Lift the broken screen", "Use gentle suction to lift the glass.", "Suction cup"),
            new Step("Fit the new screen", "Place a fresh screen onto the phone.", "New screen"),
            new Step("Test the repair", "Make sure the phone works again.", "Tester")
        ),
        new Repair(
            "Battery won't hold a charge",
            "This phone keeps turning off. The customer thinks it needs a new battery.",
            "🪫",
            new Step("Open the phone", "Remove the tiny case screws.", "Screwdriver"),
            new Step("Disconnect the old battery", "Carefully lift the battery connector.", "Spudger"),
            new Step("Install a fresh battery", "Fit the replacement battery in place.", "New battery"),
            new Step("Test the repair", "Check that the phone powers on.", "Tester")
        ),
        new Repair(
            "Phone won't charge",
            "The charging cable feels loose. The port may be dirty or damaged.",
            "🔌",
            new Step("Clean the charging port", "Brush away dust gently.", "Soft brush"),
            new Step("Remove the old port", "Carefully loosen the charging port.", "Spudger"),
            new Step("Fit a new charging port", "Put the replacement port in place.", "Charging port"),
            new Step("Test the repair", "Check that the phone starts charging.", "Tester")
        )
    };

    private final Random random = new Random();
    private TextView scoreView;
    private TextView customerView;
    private TextView issueView;
    private TextView descriptionView;
    private TextView phoneView;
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
            new FrameLayout.LayoutParams(-1, dp(205));
        phoneAreaParams.topMargin = dp(18);
        phoneAreaParams.bottomMargin = dp(18);
        page.addView(phoneArea, phoneAreaParams);

        phoneView = new TextView(this);
        phoneView.setGravity(Gravity.CENTER);
        phoneView.setTextSize(39);
        phoneView.setTextColor(Color.WHITE);
        phoneView.setBackground(background(Color.rgb(8, 13, 24), 22, Color.rgb(121, 135, 164)));
        phoneArea.addView(phoneView, new FrameLayout.LayoutParams(dp(112), dp(174), Gravity.CENTER));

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
        addText(page, "Pick a tool:", 14, Color.WHITE, true);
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
        phoneView.setText("📱\n" + repair.damage);
        phoneView.setBackground(background(Color.rgb(8, 13, 24), 22, Color.rgb(121, 135, 164)));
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
            feedbackView.setText("Nice work! That did the trick.");
            feedbackView.setTextColor(GREEN);
            renderStep();
        }
    }

    private void finishRepair() {
        score += 100;
        fixedCount++;
        scoreView.setText("$" + score);
        customerView.setText("REPAIR COMPLETE!");
        stepCountView.setText("GREAT JOB");
        stepTitleView.setText("Phone fixed!");
        stepDescriptionView.setText("Your customer is ready to go.");
        phoneView.setText("📱\n✨");
        phoneView.setBackground(background(Color.rgb(29, 127, 119), 22, GREEN));
        feedbackView.setText("You earned $100!");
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

    private static class Repair {
        final String issue;
        final String description;
        final String damage;
        final Step[] steps;

        Repair(String issue, String description, String damage, Step... steps) {
            this.issue = issue;
            this.description = description;
            this.damage = damage;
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
