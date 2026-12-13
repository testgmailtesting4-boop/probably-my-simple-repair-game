package com.example.phonerepair;

import android.app.Activity;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {
    private static final int BACKGROUND = Color.rgb(12, 15, 18);
    private static final int MUTED = Color.rgb(183, 188, 194);
    private static final int GREEN = Color.rgb(215, 244, 77);

    private static final String[] TOOLS = {
        "Screwdriver", "Suction cup", "Spudger", "New screen",
        "New battery", "Charging port", "Soft brush", "Tester",
        "Backup drive", "USB data cable", "ROM flasher", "Tweezers"
    };

    private static final String[] DEFAULT_MODELS = {"Aster One", "Orbit Mini", "Comet Pro"};
    private static final String[] COMPONENTS = {"Screen", "Battery", "Charging port", "Custom ROM"};
    private static final String[] COMPONENT_CODES = {"screen", "battery", "charging", "rom"};
    private static final Repair[] REPAIR_TEMPLATES = {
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
    private final ArrayList<Repair> availableRepairs = new ArrayList<>();
    private final ArrayList<String> phoneModels = new ArrayList<>();
    private android.content.SharedPreferences prefs;
    private TextView scoreView;
    private TextView modelNameView;
    private TextView clubNameView;
    private TextView pcLevelView;
    private TextView clubCustomersView;
    private TextView clubIncomeView;
    private LaptopDiagramView clubComputerView;
    private TextView clubFeedbackView;
    private TextView crashFeedbackView;
    private TextView testPhoneView;
    private TextView phoneFeedbackView;
    private TextView phoneAppContentView;
    private TextView phoneDeviceView;
    private TextView partInspectionView;
    private TextView designerPreview;
    private TextView adminFeedbackView;
    private TextView customerView;
    private TextView issueView;
    private TextView descriptionView;
    private PhoneDiagramView phoneView;
    private LaptopDiagramView laptopView;
    private LinearLayout laptopDevice;
    private TextView usbCableView;
    private TextView toolsTitleView;
    private LinearLayout shopPanel;
    private LinearLayout workshopPanel;
    private LinearLayout clubPanel;
    private LinearLayout crashPanel;
    private LinearLayout phonePanel;
    private LinearLayout phoneHomeGrid;
    private LinearLayout phoneAppView;
    private LinearLayout playTubePanel;
    private LinearLayout designerPanel;
    private LinearLayout adminPanel;
    private Spinner modelSpinner;
    private Spinner freeModelSpinner;
    private Spinner jobSpinner;
    private Spinner componentSpinner;
    private Spinner cpuSpinner;
    private Spinner gpuSpinner;
    private Spinner coolingSpinner;
    private EditText moneyInput;
    private EditText modelInput;
    private EditText jobInput;
    private EditText rewardInput;
    private EditText roomInput;
    private EditText redeemInput;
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
    private int clubCustomers;
    private int clubIncome;
    private int pcLevel = 1;
    private String roomName = "Computer Club";
    private boolean redeemed990;
    private boolean phonePoweredOn = true;
    private boolean musicPlaying;
    private boolean phoneWifi = true;
    private boolean phoneBrightness = true;
    private int selectedCaseColor = Color.rgb(183, 193, 206);
    private int selectedWallpaperColor = Color.rgb(32, 45, 70);
    private int gameTaps;
    private int messageCount;
    private final Set<String> watchedClips = new HashSet<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(BACKGROUND);
        getWindow().setNavigationBarColor(BACKGROUND);
        prefs = getSharedPreferences("fix_it_workshop", MODE_PRIVATE);
        score = prefs.getInt("money", 0);
        fixedCount = prefs.getInt("fixed_count", 0);
        clubCustomers = prefs.getInt("club_customers", 0);
        clubIncome = prefs.getInt("club_income", 0);
        pcLevel = prefs.getInt("pc_level", 1);
        roomName = prefs.getString("room_name", "Computer Club");
        redeemed990 = prefs.getBoolean("redeemed_990", false);
        watchedClips.addAll(prefs.getStringSet("watched_clips", new HashSet<>()));
        selectedCaseColor = prefs.getInt("phone_case_color", selectedCaseColor);
        selectedWallpaperColor = prefs.getInt("phone_wallpaper_color", selectedWallpaperColor);
        availableRepairs.addAll(java.util.Arrays.asList(REPAIR_TEMPLATES));
        loadSavedContent();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(BACKGROUND);
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));

        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(14), dp(18), dp(24));
        page.setBackgroundColor(BACKGROUND);
        scroll.addView(page);

        addHeader(page);
        shopPanel = buildShopPanel();
        page.addView(shopPanel, matchWrap());
        workshopPanel = new LinearLayout(this);
        workshopPanel.setOrientation(LinearLayout.VERTICAL);
        page.addView(workshopPanel, matchWrap());

        customerView = addText(workshopPanel, "", 12, Color.rgb(146, 168, 215), true);
        addGap(workshopPanel, 8);
        issueView = addText(workshopPanel, "", 23, Color.WHITE, true);
        addGap(workshopPanel, 5);
        descriptionView = addText(workshopPanel, "", 15, MUTED, false);
        descriptionView.setLineSpacing(dp(2), 1f);

        FrameLayout phoneArea = new FrameLayout(this);
        phoneArea.setBackground(background(Color.rgb(18, 27, 48), 16, Color.rgb(60, 75, 108)));
        FrameLayout.LayoutParams phoneAreaParams =
            new FrameLayout.LayoutParams(-1, dp(232));
        phoneAreaParams.topMargin = dp(18);
        phoneAreaParams.bottomMargin = dp(18);
        workshopPanel.addView(phoneArea, phoneAreaParams);

        addText(workshopPanel, "TAP A PHONE PART TO INSPECT IT", 12, GREEN, true);
        partInspectionView = addText(workshopPanel, "Tap the phone diagram to inspect its parts.", 14, MUTED, false);

        LinearLayout workbench = new LinearLayout(this);
        workbench.setGravity(Gravity.CENTER);
        workbench.setOrientation(LinearLayout.HORIZONTAL);
        workbench.setPadding(dp(6), dp(8), dp(6), dp(8));
        phoneArea.addView(workbench, new FrameLayout.LayoutParams(-1, -1));

        phoneView = new PhoneDiagramView(this);
        phoneView.setOnPartSelectedListener((part, detail) -> {
            phoneView.setComponent(part);
            partInspectionView.setText(detail);
        });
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
        workshopPanel.addView(stepCard, matchWrap());

        stepCountView = addText(stepCard, "", 12, MUTED, false);
        stepTitleView = addText(stepCard, "", 17, Color.WHITE, true);
        addGap(stepCard, 5);
        stepDescriptionView = addText(stepCard, "", 14, MUTED, false);

        feedbackView = addText(workshopPanel, "", 14, MUTED, false);
        feedbackView.setMinHeight(dp(42));
        feedbackView.setGravity(Gravity.CENTER_VERTICAL);
        toolsTitleView = addText(workshopPanel, "Pick a tool:", 14, Color.WHITE, true);
        toolsLayout = new LinearLayout(this);
        toolsLayout.setOrientation(LinearLayout.VERTICAL);
        workshopPanel.addView(toolsLayout, matchWrap());

        nextButton = new Button(this);
        nextButton.setText("Help the next customer");
        nextButton.setTextColor(Color.rgb(16, 37, 28));
        nextButton.setAllCaps(false);
        nextButton.setBackground(background(GREEN, 12, GREEN));
        nextButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams nextParams = matchWrap();
        nextParams.topMargin = dp(14);
        workshopPanel.addView(nextButton, nextParams);
        nextButton.setOnClickListener(view -> loadRepair());

        fixedCountView = addText(workshopPanel, "Phones fixed: 0", 14, MUTED, false);
        fixedCountView.setPadding(0, dp(20), 0, 0);

        buildOtherPanels(page);
        buildNavigation(root);
        refreshSpinners();
        updateStats();
        prepareRepair(availableRepairs.get(0));
        showPanel(shopPanel);
        setContentView(root);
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
        addText(titleBox, "Fix-It Workshop", 20, Color.WHITE, true);
        addText(titleBox, "Phones, computers, and your own shop", 12, MUTED, false);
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

    private void buildNavigation(LinearLayout page) {
        HorizontalScrollView navScroll = new HorizontalScrollView(this);
        navScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout nav = new LinearLayout(this);
        nav.setOrientation(LinearLayout.HORIZONTAL);
        nav.setPadding(0, 0, 0, dp(12));
        String[] labels = {"Home", "Service", "PlayTube", "Free mode", "Settings"};
        FrameLayout.LayoutParams navParams = new FrameLayout.LayoutParams(-1, dp(48));
        navScroll.addView(nav, navParams);
        page.addView(navScroll, matchWrap());
        for (String label : labels) {
            Button button = new Button(this);
            button.setText(label);
            button.setTextSize(12);
            button.setAllCaps(false);
            button.setTextColor(Color.WHITE);
            button.setBackground(background(Color.rgb(25, 36, 60), 12, Color.rgb(59, 74, 105)));
            LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(-2, dp(42));
            buttonParams.setMargins(0, 0, dp(7), 0);
            nav.addView(button, buttonParams);
            button.setOnClickListener(view -> showPanelFor(label));
        }
    }

    private LinearLayout buildShopPanel() {
        LinearLayout panel = makePanel();
        addText(panel, "TECHNICIAN  ·  LEVEL " + (fixedCount / 3 + 1), 12, GREEN, true);
        addText(panel, "MOBILE REPAIR SIMULATOR", 25, Color.WHITE, true);
        addText(panel, "Buy, repair, use, and test your own phones.", 14, MUTED, false);

        addGap(panel, 12);
        addText(panel, "YOUR NEXT JOB", 12, GREEN, true);
        addText(panel, "Pick a phone and get it working again.", 15, MUTED, false);
        addText(panel, "Phone model", 14, Color.WHITE, true);
        modelSpinner = new Spinner(this);
        panel.addView(modelSpinner, matchWrap());
        modelNameView = addText(panel, DEFAULT_MODELS[0], 12, MUTED, false);
        addGap(panel, 12);
        addText(panel, "Customer job", 14, Color.WHITE, true);
        jobSpinner = new Spinner(this);
        panel.addView(jobSpinner, matchWrap());

        Button startButton = actionButton("Start repair");
        panel.addView(startButton, matchWrap());
        startButton.setTextColor(BACKGROUND);
        startButton.setBackground(background(GREEN, 16, GREEN));
        startButton.setOnClickListener(view -> {
            int position = jobSpinner.getSelectedItemPosition();
            if (position >= 0 && position < availableRepairs.size()) {
                prepareRepair(availableRepairs.get(position));
                showPanelFor("Teardown");
            }
        });

        addGap(panel, 18);
        Button tutorial = actionButton("Tutorial · repair your first phone");
        panel.addView(tutorial, matchWrap());
        tutorial.setOnClickListener(view -> {
            prepareRepair(REPAIR_TEMPLATES[0]);
            showPanelFor("Service");
            feedbackView.setText("Tutorial: use Screwdriver, Suction cup, New screen, then Tester.");
        });
        Button clubShortcut = actionButton("Computer club");
        panel.addView(clubShortcut, matchWrap());
        clubShortcut.setOnClickListener(view -> showPanelFor("Club"));
        Button testsShortcut = actionButton("Durability tests");
        panel.addView(testsShortcut, matchWrap());
        testsShortcut.setOnClickListener(view -> showPanelFor("Crash tests"));
        Button phoneShortcut = actionButton("Free mode · use a phone");
        panel.addView(phoneShortcut, matchWrap());
        phoneShortcut.setOnClickListener(view -> {
            phonePoweredOn = true;
            showPhoneHome();
            showPanelFor("Free mode");
        });
        Button videoShortcut = actionButton("PlayTube · watch test videos");
        panel.addView(videoShortcut, matchWrap());
        videoShortcut.setOnClickListener(view -> showPanelFor("PlayTube"));
        Button designerShortcut = actionButton("Designer · customize a phone");
        panel.addView(designerShortcut, matchWrap());
        designerShortcut.setOnClickListener(view -> showPanelFor("Designer"));
        return panel;
    }

    private void buildOtherPanels(LinearLayout page) {
        clubPanel = makePanel();
        addText(clubPanel, "YOUR ROOM", 12, Color.rgb(146, 168, 215), true);
        clubNameView = addText(clubPanel, roomName, 23, Color.WHITE, true);
        addText(clubPanel, "Serve players, grow the room, and upgrade the gaming PC.", 14, MUTED, false);
        clubPanel.addView(makeRoomScene(), new LinearLayout.LayoutParams(-1, dp(175)));
        pcLevelView = addText(clubPanel, "", 14, MUTED, false);
        clubCustomersView = addText(clubPanel, "", 14, MUTED, false);
        clubIncomeView = addText(clubPanel, "", 14, MUTED, false);
        clubFeedbackView = addText(clubPanel, "Welcome to your club!", 14, GREEN, false);
        Button serve = actionButton("Serve a club customer (+$25)");
        clubPanel.addView(serve, matchWrap());
        serve.setOnClickListener(view -> {
            clubCustomers++;
            clubIncome += 25;
            score += 25;
            saveProgress();
            updateStats();
            clubFeedbackView.setText("Customer served! The club earned $25.");
        });
        Button upgrade = actionButton("Upgrade gaming PC ($100)");
        clubPanel.addView(upgrade, matchWrap());
        upgrade.setOnClickListener(view -> {
            if (score < 100) {
                clubFeedbackView.setText("You need $100 for an upgrade. Repair phones or serve customers to earn more.");
                return;
            }
            score -= 100;
            pcLevel++;
            saveProgress();
            updateStats();
            clubFeedbackView.setText("Gaming PC upgraded to level " + pcLevel + "!");
        });
        addText(clubPanel, "BUILD A GAMING PC", 14, Color.WHITE, true);
        cpuSpinner = addChoiceSpinner(clubPanel, new String[]{"Core Spark", "Nova 5", "Comet 7"});
        gpuSpinner = addChoiceSpinner(clubPanel, new String[]{"Pixel 4060", "Orbit RX", "Comet RTX"});
        coolingSpinner = addChoiceSpinner(clubPanel, new String[]{"Air cooler", "Quiet tower", "Blue-loop liquid"});
        Button assemblePc = actionButton("Assemble this PC ($200)");
        clubPanel.addView(assemblePc, matchWrap());
        assemblePc.setOnClickListener(view -> {
            if (score < 200) {
                clubFeedbackView.setText("You need $200 for the parts. Finish repairs or serve customers to earn more.");
                return;
            }
            score -= 200;
            pcLevel++;
            saveProgress();
            updateStats();
            clubFeedbackView.setText("Built a level " + pcLevel + " PC with " + cpuSpinner.getSelectedItem()
                + ", " + gpuSpinner.getSelectedItem() + ", and " + coolingSpinner.getSelectedItem() + ".");
        });
        page.addView(clubPanel, matchWrap());

        crashPanel = makePanel();
        addText(crashPanel, "QUALITY CONTROL", 12, Color.rgb(146, 168, 215), true);
        addText(crashPanel, "Crash-test lab", 23, Color.WHITE, true);
        addText(crashPanel, "Try a pretend durability test. The tests only happen in the game.", 14, MUTED, false);
        testPhoneView = addText(crashPanel, "📱  READY", 24, GREEN, true);
        crashFeedbackView = addText(crashPanel, "Pick a test to see how the phone holds up.", 14, MUTED, false);
        addTestButton(crashPanel, "Drop test", "Drop test", 72);
        addTestButton(crashPanel, "Splash test", "Splash test", 58);
        addTestButton(crashPanel, "Squeeze test", "Squeeze test", 48);
        page.addView(crashPanel, matchWrap());

        playTubePanel = makePanel();
        addText(playTubePanel, "PLAYTUBE STUDIO", 12, GREEN, true);
        addText(playTubePanel, "Film a new video", 23, Color.WHITE, true);
        addText(playTubePanel, "Buy a phone and put it through a pretend crash test.", 14, MUTED, false);
        Button filmVideo = actionButton("Film a crash-test video");
        playTubePanel.addView(filmVideo, matchWrap());
        filmVideo.setOnClickListener(view -> {
            showPanelFor("Crash tests");
            crashFeedbackView.setText("Recording studio ready. Pick a durability test to film a new clip.");
        });
        addVideoCard(playTubePanel, "volcano", "INTO THE CRATER!", "Threw the Aster One into a volcano", "Squeeze test", 48, 16);
        addVideoCard(playTubePanel, "floor", "FLOOR 2!", "Dropped the Orbit Mini from floor 2 — smashed", "Drop test", 72, 16);
        addVideoCard(playTubePanel, "smoke", "SMOKE!", "Can the Comet Pro survive the smoke test?", "Splash test", 58, 45);
        page.addView(playTubePanel, matchWrap());

        phonePanel = makePanel();
        addText(phonePanel, "FREE MODE · NO DEADLINES", 12, GREEN, true);
        addText(phonePanel, "Switch on and use it", 23, Color.WHITE, true);
        addText(phonePanel, "Explore this simulated phone. It cannot change a real device.", 14, MUTED, false);
        phoneDeviceView = addText(phonePanel, "DEVICE  ·  " + selectedModel(), 13, MUTED, true);
        freeModelSpinner = new Spinner(this);
        phonePanel.addView(freeModelSpinner, matchWrap());
        freeModelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (modelSpinner != null && position < modelSpinner.getCount()) modelSpinner.setSelection(position);
                if (phoneDeviceView != null && position < parent.getCount()) {
                    phoneDeviceView.setText("DEVICE  ·  " + parent.getItemAtPosition(position));
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
        phoneHomeGrid = new LinearLayout(this);
        phoneHomeGrid.setOrientation(LinearLayout.VERTICAL);
        String[] apps = {"Camera", "Messages", "Music", "Settings", "Games", "Browser"};
        for (int i = 0; i < apps.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, apps.length); j++) {
                String app = apps[j];
                Button appButton = actionButton(appIcon(app) + "  " + app);
                LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(0, dp(52), 1);
                buttonParams.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(appButton, buttonParams);
                appButton.setOnClickListener(view -> showPhoneApp(app));
            }
            phoneHomeGrid.addView(row, matchWrap());
        }
        phonePanel.addView(phoneHomeGrid, matchWrap());
        phoneAppView = new LinearLayout(this);
        phoneAppView.setOrientation(LinearLayout.VERTICAL);
        phoneAppView.setPadding(dp(14), dp(14), dp(14), dp(14));
        phoneAppView.setBackground(background(Color.rgb(17, 25, 35), 18, Color.rgb(65, 75, 88)));
        phoneAppView.setVisibility(View.GONE);
        phonePanel.addView(phoneAppView, matchWrap());
        Button homeButton = actionButton("⌂ Home");
        phonePanel.addView(homeButton, matchWrap());
        homeButton.setOnClickListener(view -> showPhoneHome());
        Button powerButton = actionButton("⏻ Switch off");
        phonePanel.addView(powerButton, matchWrap());
        powerButton.setOnClickListener(view -> togglePhonePower(powerButton));
        phoneFeedbackView = addText(phonePanel, "Phone ready.", 14, GREEN, false);
        page.addView(phonePanel, matchWrap());

        designerPanel = makePanel();
        addText(designerPanel, "PHONE DESIGNER", 12, GREEN, true);
        addText(designerPanel, "Make the phone yours", 23, Color.WHITE, true);
        addText(designerPanel, "Choose a case finish and wallpaper for your simulated phone.", 14, MUTED, false);
        designerPreview = addText(designerPanel, "ASTER ONE\n\nFIX-IT OS\n◉  ◉  ◉", 22, Color.WHITE, true);
        designerPreview.setGravity(Gravity.CENTER);
        designerPreview.setMinHeight(dp(240));
        designerPreview.setPadding(dp(12), dp(12), dp(12), dp(12));
        addText(designerPanel, "Choose a case", 14, Color.WHITE, true);
        addDesignChoices(designerPanel, new String[]{"Silver", "Red", "Green", "Purple"},
            new int[]{Color.rgb(183, 193, 206), Color.rgb(232, 50, 50), Color.rgb(127, 177, 123), Color.rgb(163, 139, 232)}, true);
        addText(designerPanel, "Choose a wallpaper", 14, Color.WHITE, true);
        addDesignChoices(designerPanel, new String[]{"Midnight", "Sunset", "Ocean", "Forest"},
            new int[]{Color.rgb(32, 45, 70), Color.rgb(167, 66, 94), Color.rgb(32, 101, 151), Color.rgb(40, 106, 85)}, false);
        Button useDesignedPhone = actionButton("Use this phone");
        designerPanel.addView(useDesignedPhone, matchWrap());
        useDesignedPhone.setOnClickListener(view -> {
            phonePoweredOn = true;
            showPhoneHome();
            showPanelFor("Free mode");
        });
        page.addView(designerPanel, matchWrap());
        applyPhoneDesign();

        adminPanel = makePanel();
        addText(adminPanel, "LOCAL OWNER TOOLS", 12, Color.rgb(146, 168, 215), true);
        addText(adminPanel, "Make the game yours", 23, Color.WHITE, true);
        addText(adminPanel, "Testing and customization are saved on this device. This is not a secure account system.", 13, Color.rgb(243, 203, 120), false);
        moneyInput = inputField("100", false);
        adminPanel.addView(moneyInput, matchWrap());
        addAdminButton(adminPanel, "Add shop money", () -> {
            int amount = readPositiveInteger(moneyInput);
            if (amount < 1) {
                adminFeedbackView.setText("Enter a whole number above zero.");
                return;
            }
            score += amount;
            saveProgress();
            updateStats();
            adminFeedbackView.setText("Added $" + amount + " to the shop.");
        });

        modelInput = inputField("Phone model name", false);
        adminPanel.addView(modelInput, matchWrap());
        addAdminButton(adminPanel, "Add phone model", () -> {
            String name = modelInput.getText().toString().trim();
            if (name.isEmpty() || containsIgnoreCase(phoneModels, name)) {
                adminFeedbackView.setText(name.isEmpty() ? "Type a model name." : "That model already exists.");
                return;
            }
            phoneModels.add(name);
            Set<String> savedModels = new HashSet<>(prefs.getStringSet("custom_models", new HashSet<>()));
            savedModels.add(name);
            prefs.edit().putStringSet("custom_models", savedModels).apply();
            refreshSpinners();
            modelSpinner.setSelection(phoneModels.size() - 1);
            modelInput.setText("");
            adminFeedbackView.setText(name + " is ready to use.");
        });

        jobInput = inputField("Repair job name", false);
        adminPanel.addView(jobInput, matchWrap());
        componentSpinner = new Spinner(this);
        ArrayAdapter<String> componentAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, COMPONENTS);
        componentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        componentSpinner.setAdapter(componentAdapter);
        adminPanel.addView(componentSpinner, matchWrap());
        rewardInput = inputField("Job reward", false);
        rewardInput.setText("75");
        adminPanel.addView(rewardInput, matchWrap());
        addAdminButton(adminPanel, "Create repair job", () -> {
            String name = jobInput.getText().toString().trim();
            int reward = readPositiveInteger(rewardInput);
            if (name.isEmpty() || reward < 1) {
                adminFeedbackView.setText("Enter a job name and a whole-number reward above zero.");
                return;
            }
            String component = COMPONENT_CODES[componentSpinner.getSelectedItemPosition()];
            int customIndex = prefs.getInt("custom_job_count", 0);
            prefs.edit().putInt("custom_job_count", customIndex + 1)
                .putString("custom_job_name_" + customIndex, name)
                .putString("custom_job_component_" + customIndex, component)
                .putInt("custom_job_reward_" + customIndex, reward).apply();
            Repair custom = makeCustomRepair(name, component, reward);
            availableRepairs.add(custom);
            refreshSpinners();
            jobSpinner.setSelection(availableRepairs.size() - 1);
            jobInput.setText("");
            adminFeedbackView.setText("Added \"" + name + "\" to your shop jobs.");
        });

        roomInput = inputField("Room name", false);
        roomInput.setText(roomName);
        adminPanel.addView(roomInput, matchWrap());
        addAdminButton(adminPanel, "Save room name", () -> {
            String name = roomInput.getText().toString().trim();
            if (name.isEmpty()) {
                adminFeedbackView.setText("Type a name for your room.");
                return;
            }
            roomName = name;
            prefs.edit().putString("room_name", name).apply();
            clubNameView.setText(name);
            adminFeedbackView.setText("Room renamed to " + name + ".");
        });

        redeemInput = inputField("Redeem code", false);
        redeemInput.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        adminPanel.addView(redeemInput, matchWrap());
        addAdminButton(adminPanel, "Redeem code (990 gives $1)", () -> {
            if (!"990".equals(redeemInput.getText().toString().trim())) {
                adminFeedbackView.setText("That code didn't work.");
            } else if (redeemed990) {
                adminFeedbackView.setText("You already redeemed 990. The joke is one-time only!");
            } else {
                redeemed990 = true;
                score += 1;
                prefs.edit().putBoolean("redeemed_990", true).apply();
                saveProgress();
                updateStats();
                adminFeedbackView.setText("Redeemed! You got a whole $1. Big spender!");
            }
        });
        adminFeedbackView = addText(adminPanel, "", 14, GREEN, false);
        page.addView(adminPanel, matchWrap());
    }

    private void addDesignChoices(LinearLayout panel, String[] labels, int[] colors, boolean isCase) {
        for (int i = 0; i < labels.length; i += 2) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = i; j < Math.min(i + 2, labels.length); j++) {
                final int color = colors[j];
                Button choice = actionButton(labels[j]);
                LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(48), 1f);
                params.setMargins(dp(4), dp(4), dp(4), dp(4));
                row.addView(choice, params);
                choice.setOnClickListener(view -> {
                    if (isCase) selectedCaseColor = color;
                    else selectedWallpaperColor = color;
                    prefs.edit()
                        .putInt("phone_case_color", selectedCaseColor)
                        .putInt("phone_wallpaper_color", selectedWallpaperColor)
                        .apply();
                    applyPhoneDesign();
                });
            }
            panel.addView(row, matchWrap());
        }
    }

    private void applyPhoneDesign() {
        if (designerPreview != null) {
            designerPreview.setBackground(background(selectedWallpaperColor, 28, selectedCaseColor));
        }
        if (phoneHomeGrid != null) {
            phoneHomeGrid.setPadding(dp(6), dp(8), dp(6), dp(8));
            phoneHomeGrid.setBackground(background(selectedWallpaperColor, 22, selectedCaseColor));
        }
        if (phoneAppView != null) {
            phoneAppView.setBackground(background(selectedWallpaperColor, 18, selectedCaseColor));
        }
    }

    private LinearLayout makeRoomScene() {
        FrameLayout scene = new FrameLayout(this);
        scene.setBackground(background(Color.rgb(22, 38, 67), 16, Color.rgb(59, 74, 105)));
        TextView desk = new TextView(this);
        desk.setText("🪑");
        desk.setTextSize(36);
        desk.setGravity(Gravity.CENTER);
        FrameLayout.LayoutParams deskParams = new FrameLayout.LayoutParams(dp(75), dp(75), Gravity.BOTTOM | Gravity.END);
        scene.addView(desk, deskParams);
        clubComputerView = new LaptopDiagramView(this);
        clubComputerView.setStatus("GAMING PC  ·  LEVEL " + pcLevel);
        clubComputerView.setProgress(100);
        FrameLayout.LayoutParams pcParams = new FrameLayout.LayoutParams(dp(230), dp(145), Gravity.CENTER);
        scene.addView(clubComputerView, pcParams);
        return wrapWithPadding(scene, 8);
    }

    private void addVideoCard(LinearLayout parent, String clipId, String thumbnail, String title,
                              String testName, int chance, int reward) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(13), dp(12), dp(13), dp(13));
        card.setBackground(background(Color.rgb(23, 25, 28), 18, Color.rgb(45, 48, 52)));
        TextView image = addText(card, thumbnail, 25, Color.rgb(255, 217, 56), true);
        image.setGravity(Gravity.CENTER);
        image.setMinHeight(dp(130));
        image.setBackground(background(Color.rgb(55, 37, 39), 14, Color.rgb(55, 37, 39)));
        addText(card, title, 16, Color.WHITE, true);
        addText(card, "Workshop · Durability tests · 5.2K views", 12, MUTED, false);
        Button play = actionButton(watchedClips.contains(clipId)
            ? "Replay test" : "Play test · earn $" + reward);
        card.addView(play, matchWrap());
        play.setOnClickListener(view -> {
            runDurabilityTest(testName, chance);
            if (watchedClips.add(clipId)) {
                score += reward;
                prefs.edit().putStringSet("watched_clips", new HashSet<>(watchedClips)).apply();
                saveProgress();
                updateStats();
                playTubePanel.announceForAccessibility("Clip completed. Earned $" + reward);
                play.setText("Replay test");
            }
        });
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(12);
        parent.addView(card, params);
    }

    private void runDurabilityTest(String name, int chance) {
        boolean passed = random.nextInt(100) < chance;
        testPhoneView.setText(passed ? "📱  PASSED ✓" : "📱  DAMAGE!");
        crashFeedbackView.setText(passed
            ? name + " passed! Your simulated phone held up."
            : name + " found a weak spot. Try another repair or model.");
        crashFeedbackView.setTextColor(passed ? GREEN : Color.rgb(255, 154, 154));
    }

    private String appIcon(String app) {
        switch (app) {
            case "Camera": return "📷";
            case "Messages": return "💬";
            case "Music": return "🎵";
            case "Settings": return "⚙️";
            case "Games": return "🎮";
            default: return "🌐";
        }
    }

    private void showPhoneApp(String app) {
        if (!phonePoweredOn) {
            phoneFeedbackView.setText("Switch on the phone first.");
            return;
        }
        phoneHomeGrid.setVisibility(View.GONE);
        phoneAppView.setVisibility(View.VISIBLE);
        phoneAppView.removeAllViews();
        addText(phoneAppView, appIcon(app) + "  " + app, 20, Color.WHITE, true);
        addText(phoneAppView, selectedModel() + " · Fix-It OS", 12, MUTED, false);

        if ("Camera".equals(app)) {
            TextView preview = addText(phoneAppView, "◉\nCamera preview", 22, Color.WHITE, true);
            phoneAppContentView = preview;
            preview.setGravity(Gravity.CENTER);
            preview.setMinHeight(dp(140));
            preview.setBackground(background(Color.rgb(34, 48, 54), 14, Color.rgb(63, 78, 82)));
            Button shutter = actionButton("Take photo");
            phoneAppView.addView(shutter, matchWrap());
            shutter.setOnClickListener(view -> {
                phoneAppContentView.setText("Photo saved to this simulated phone.");
                phoneFeedbackView.setText("Photo captured.");
            });
        } else if ("Messages".equals(app)) {
            phoneAppContentView = addText(phoneAppView, messageCount + " practice messages sent.", 14, MUTED, false);
            EditText message = inputField("Write a message", false);
            phoneAppView.addView(message, matchWrap());
            Button send = actionButton("Send message");
            phoneAppView.addView(send, matchWrap());
            send.setOnClickListener(view -> {
                if (message.getText().toString().trim().isEmpty()) {
                    phoneFeedbackView.setText("Write a message before sending.");
                    return;
                }
                messageCount++;
                phoneAppContentView.setText(messageCount + " practice messages sent.");
                message.setText("");
                phoneFeedbackView.setText("Message sent in the local phone simulation.");
            });
        } else if ("Music".equals(app)) {
            phoneAppContentView = addText(phoneAppView, "Workshop Mix · Practice Playlist", 16, MUTED, false);
            Button play = actionButton(musicPlaying ? "Pause music" : "Play music");
            phoneAppView.addView(play, matchWrap());
            play.setOnClickListener(view -> {
                musicPlaying = !musicPlaying;
                play.setText(musicPlaying ? "Pause music" : "Play music");
                phoneAppContentView.setText(musicPlaying ? "♫ Now playing · Workshop Mix" : "Music paused.");
            });
        } else if ("Settings".equals(app)) {
            phoneAppContentView = addText(phoneAppView, "Battery: 100%", 14, MUTED, false);
            Button wifi = actionButton("Wi-Fi: " + (phoneWifi ? "On" : "Off"));
            phoneAppView.addView(wifi, matchWrap());
            wifi.setOnClickListener(view -> {
                phoneWifi = !phoneWifi;
                wifi.setText("Wi-Fi: " + (phoneWifi ? "On" : "Off"));
            });
            Button brightness = actionButton("Brightness: " + (phoneBrightness ? "Bright" : "Dim"));
            phoneAppView.addView(brightness, matchWrap());
            brightness.setOnClickListener(view -> {
                phoneBrightness = !phoneBrightness;
                brightness.setText("Brightness: " + (phoneBrightness ? "Bright" : "Dim"));
            });
        } else if ("Games".equals(app)) {
            phoneAppContentView = addText(phoneAppView, "Score: " + gameTaps, 16, MUTED, false);
            Button tap = actionButton("Tap to play");
            phoneAppView.addView(tap, matchWrap());
            tap.setOnClickListener(view -> {
                gameTaps++;
                phoneAppContentView.setText("Score: " + gameTaps);
            });
        } else {
            phoneAppContentView = addText(phoneAppView, "Search the local phone-repair guide.", 14, MUTED, false);
            EditText search = inputField("Battery, screen, or camera", false);
            phoneAppView.addView(search, matchWrap());
            Button searchButton = actionButton("Search");
            phoneAppView.addView(searchButton, matchWrap());
            searchButton.setOnClickListener(view -> {
                String query = search.getText().toString().trim().toLowerCase();
                if (query.isEmpty()) {
                    phoneAppContentView.setText("Type a search first.");
                } else if (query.contains("battery")) {
                    phoneAppContentView.setText("Battery tip: check the connector and test with a known-good battery.");
                } else if (query.contains("screen")) {
                    phoneAppContentView.setText("Screen tip: disconnect the battery before lifting display flex cables.");
                } else if (query.contains("camera")) {
                    phoneAppContentView.setText("Camera tip: inspect the lens and reseat its connector.");
                } else {
                    phoneAppContentView.setText("No local repair guide found for “" + query + "”.");
                }
            });
        }
        phoneFeedbackView.setText(app + " opened on " + selectedModel() + ".");
    }

    private void showPhoneHome() {
        if (!phonePoweredOn) {
            phoneFeedbackView.setText("Switch on the phone first.");
            return;
        }
        phoneAppView.setVisibility(View.GONE);
        phoneHomeGrid.setVisibility(View.VISIBLE);
        phoneFeedbackView.setText("Home screen · " + selectedModel());
    }

    private void togglePhonePower(Button powerButton) {
        phonePoweredOn = !phonePoweredOn;
        powerButton.setText(phonePoweredOn ? "⏻ Switch off" : "⏻ Switch on");
        if (phonePoweredOn) {
            showPhoneHome();
        } else {
            phoneHomeGrid.setVisibility(View.GONE);
            phoneAppView.setVisibility(View.VISIBLE);
            phoneAppView.removeAllViews();
            addText(phoneAppView, "Phone is switched off", 18, MUTED, true);
            phoneFeedbackView.setText("Phone switched off.");
        }
    }

    private LinearLayout wrapWithPadding(View view, int padding) {
        LinearLayout wrapper = new LinearLayout(this);
        wrapper.setGravity(Gravity.CENTER);
        wrapper.setPadding(dp(padding), dp(padding), dp(padding), dp(padding));
        wrapper.addView(view, new LinearLayout.LayoutParams(-1, -1));
        return wrapper;
    }

    private void addTestButton(LinearLayout panel, String label, String testName, int chance) {
        Button button = actionButton(label);
        panel.addView(button, matchWrap());
        button.setOnClickListener(view -> runDurabilityTest(testName, chance));
    }

    private void addAdminButton(LinearLayout panel, String label, Runnable action) {
        Button button = actionButton(label);
        LinearLayout.LayoutParams params = matchWrap();
        params.topMargin = dp(7);
        params.bottomMargin = dp(8);
        panel.addView(button, params);
        button.setOnClickListener(view -> action.run());
    }

    private LinearLayout makePanel() {
        LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setPadding(dp(18), dp(18), dp(18), dp(22));
        panel.setBackground(background(Color.rgb(23, 25, 28), 22, Color.rgb(45, 48, 52)));
        return panel;
    }

    private Button actionButton(String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTextColor(Color.WHITE);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setBackground(background(Color.rgb(32, 35, 38), 12, Color.rgb(57, 60, 63)));
        return button;
    }

    private Spinner addChoiceSpinner(LinearLayout parent, String[] choices) {
        Spinner spinner = new Spinner(this);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, choices);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
        parent.addView(spinner, matchWrap());
        return spinner;
    }

    private EditText inputField(String hint, boolean numeric) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setTextColor(Color.WHITE);
        input.setHintTextColor(MUTED);
        input.setHint(hint);
        input.setPadding(dp(12), dp(8), dp(12), dp(8));
        input.setBackground(background(Color.rgb(16, 25, 43), 10, Color.rgb(59, 74, 105)));
        if (numeric) input.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        return input;
    }

    private void showPanelFor(String name) {
        LinearLayout selected;
        switch (name) {
            case "Teardown": selected = workshopPanel; break;
            case "Service": selected = workshopPanel; break;
            case "Club": selected = clubPanel; break;
            case "PlayTube": selected = playTubePanel; break;
            case "Designer": selected = designerPanel; break;
            case "Crash tests": selected = crashPanel; break;
            case "Free mode": selected = phonePanel; break;
            case "Settings": selected = adminPanel; break;
            case "Use phone": selected = phonePanel; break;
            case "Owner": selected = adminPanel; break;
            default: selected = shopPanel;
        }
        showPanel(selected);
    }

    private void showPanel(LinearLayout selected) {
        shopPanel.setVisibility(selected == shopPanel ? View.VISIBLE : View.GONE);
        workshopPanel.setVisibility(selected == workshopPanel ? View.VISIBLE : View.GONE);
        clubPanel.setVisibility(selected == clubPanel ? View.VISIBLE : View.GONE);
        crashPanel.setVisibility(selected == crashPanel ? View.VISIBLE : View.GONE);
        playTubePanel.setVisibility(selected == playTubePanel ? View.VISIBLE : View.GONE);
        designerPanel.setVisibility(selected == designerPanel ? View.VISIBLE : View.GONE);
        phonePanel.setVisibility(selected == phonePanel ? View.VISIBLE : View.GONE);
        adminPanel.setVisibility(selected == adminPanel ? View.VISIBLE : View.GONE);
    }

    private void refreshSpinners() {
        if (modelSpinner != null) {
            ArrayList<String> visibleModels = new ArrayList<>();
            java.util.Collections.addAll(visibleModels, DEFAULT_MODELS);
            visibleModels.addAll(phoneModels);
            ArrayAdapter<String> modelsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, visibleModels);
            modelsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            int oldSelection = modelSpinner.getSelectedItemPosition();
            modelSpinner.setAdapter(modelsAdapter);
            if (oldSelection >= 0 && oldSelection < visibleModels.size()) modelSpinner.setSelection(oldSelection);
            modelSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    if (modelNameView != null) modelNameView.setText("Selected: " + parent.getItemAtPosition(position));
                    if (phoneDeviceView != null) phoneDeviceView.setText("DEVICE  ·  " + parent.getItemAtPosition(position));
                }
                @Override public void onNothingSelected(AdapterView<?> parent) {}
            });
        }
        if (freeModelSpinner != null) {
            ArrayList<String> visibleModels = new ArrayList<>();
            java.util.Collections.addAll(visibleModels, DEFAULT_MODELS);
            visibleModels.addAll(phoneModels);
            ArrayAdapter<String> freeModelsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, visibleModels);
            freeModelsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            int oldSelection = freeModelSpinner.getSelectedItemPosition();
            freeModelSpinner.setAdapter(freeModelsAdapter);
            if (oldSelection >= 0 && oldSelection < visibleModels.size()) freeModelSpinner.setSelection(oldSelection);
        }
        if (jobSpinner != null) {
            ArrayList<String> labels = new ArrayList<>();
            for (Repair item : availableRepairs) labels.add(item.issue + "  ·  $" + item.reward);
            ArrayAdapter<String> jobsAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
            jobsAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            int oldSelection = jobSpinner.getSelectedItemPosition();
            jobSpinner.setAdapter(jobsAdapter);
            if (oldSelection >= 0 && oldSelection < labels.size()) jobSpinner.setSelection(oldSelection);
        }
    }

    private void loadSavedContent() {
        Set<String> savedModels = prefs.getStringSet("custom_models", new HashSet<>());
        phoneModels.addAll(savedModels);
        int jobCount = prefs.getInt("custom_job_count", 0);
        for (int i = 0; i < jobCount; i++) {
            String name = prefs.getString("custom_job_name_" + i, "");
            String component = prefs.getString("custom_job_component_" + i, "screen");
            int reward = prefs.getInt("custom_job_reward_" + i, 75);
            if (!name.isEmpty() && reward > 0) availableRepairs.add(makeCustomRepair(name, component, reward));
        }
    }

    private Repair makeCustomRepair(String name, String component, int reward) {
        Repair template = REPAIR_TEMPLATES[0];
        if ("battery".equals(component)) template = REPAIR_TEMPLATES[1];
        else if ("charging".equals(component)) template = REPAIR_TEMPLATES[2];
        else if ("rom".equals(component)) template = REPAIR_TEMPLATES[3];
        return new Repair(name, "A custom repair job. Follow the steps and test the phone carefully.",
            component, template.laptop, reward, template.steps);
    }

    private boolean containsIgnoreCase(ArrayList<String> values, String value) {
        for (String item : values) if (item.equalsIgnoreCase(value)) return true;
        return false;
    }

    private int readPositiveInteger(EditText input) {
        try {
            int value = Integer.parseInt(input.getText().toString().trim());
            return value > 0 ? value : -1;
        } catch (NumberFormatException exception) {
            return -1;
        }
    }

    private String selectedModel() {
        Object selected = modelSpinner == null ? null : modelSpinner.getSelectedItem();
        return selected == null ? DEFAULT_MODELS[0] : selected.toString();
    }

    private void saveProgress() {
        prefs.edit()
            .putInt("money", score)
            .putInt("fixed_count", fixedCount)
            .putInt("club_customers", clubCustomers)
            .putInt("club_income", clubIncome)
            .putInt("pc_level", pcLevel)
            .putString("room_name", roomName)
            .apply();
    }

    private void updateStats() {
        if (scoreView != null) scoreView.setText("$" + score);
        if (fixedCountView != null) fixedCountView.setText("Phones fixed: " + fixedCount);
        if (clubNameView != null) clubNameView.setText(roomName);
        if (pcLevelView != null) pcLevelView.setText("Gaming PC level: " + pcLevel);
        if (clubCustomersView != null) clubCustomersView.setText("Customers served: " + clubCustomers);
        if (clubIncomeView != null) clubIncomeView.setText("Room income: $" + clubIncome);
        if (clubComputerView != null) clubComputerView.setStatus("GAMING PC  ·  LEVEL " + pcLevel);
    }

    private void loadRepair() {
        repair = availableRepairs.get(random.nextInt(availableRepairs.size()));
        prepareRepair(repair);
    }

    private void prepareRepair(Repair selectedRepair) {
        repair = selectedRepair;
        stepIndex = 0;

        customerView.setText("CUSTOMER " + (fixedCount + 1));
        issueView.setText(repair.issue);
        descriptionView.setText(repair.description);
        modelNameView.setText("Selected: " + selectedModel());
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
        saveProgress();
        updateStats();
        customerView.setText("REPAIR COMPLETE!");
        stepCountView.setText("GREAT JOB");
        stepTitleView.setText("Phone fixed!");
        stepDescriptionView.setText("Your customer is ready to go.");
        phoneView.setComponent("fixed");
        laptopView.setStatus(repair.laptop ? "ROM installed · boot OK" : "");
        laptopView.setProgress(100);
        feedbackView.setText("You earned $" + repair.reward + "!");
        feedbackView.setTextColor(GREEN);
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
        private OnPartSelectedListener partSelectedListener;

        PhoneDiagramView(Activity activity) {
            super(activity);
            setContentDescription("Opened smartphone showing cameras, motherboard, battery and charging port");
            setClickable(true);
        }

        void setOnPartSelectedListener(OnPartSelectedListener listener) {
            partSelectedListener = listener;
        }

        void setComponent(String component) {
            this.component = component;
            invalidate();
        }

        @Override
        public boolean onTouchEvent(android.view.MotionEvent event) {
            if (event.getAction() != android.view.MotionEvent.ACTION_UP) return true;
            float scale = Math.min(getWidth() / 180f, getHeight() / 250f);
            if (scale <= 0f) return false;
            float x = (event.getX() - (getWidth() - 180 * scale) / 2f) / scale;
            float y = (event.getY() - (getHeight() - 250 * scale) / 2f) / scale;
            String part;
            String detail;
            if (x >= 47 && x <= 133 && y >= 61 && y <= 97) {
                part = "screen";
                detail = "Screen and display: shows the picture and responds to touch. Handle its display cable carefully.";
            } else if (x >= 84 && x <= 135 && y >= 99 && y <= 190) {
                part = "battery";
                detail = "Lithium-ion battery: stores phone power. Disconnect it before working on other components.";
            } else if (x >= 44 && x <= 85 && y >= 98 && y <= 142) {
                part = "rom";
                detail = "Main board: connects the processor, memory, cameras, and other parts.";
            } else if (x >= 58 && x <= 99 && y >= 190 && y <= 221) {
                part = "charging";
                detail = "Charging port: carries power and data. Check for lint or a damaged connector.";
            } else {
                part = "";
                detail = "";
            }
            if (!part.isEmpty() && partSelectedListener != null) {
                partSelectedListener.onPartSelected(part, detail);
                performClick();
            }
            return true;
        }

        @Override
        public boolean performClick() {
            super.performClick();
            return true;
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

        private interface OnPartSelectedListener {
            void onPartSelected(String part, String detail);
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
