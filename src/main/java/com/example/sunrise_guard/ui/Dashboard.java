package com.example.sunrise_guard.ui;

import com.example.sunrise_guard.model.Alarm;
import com.example.sunrise_guard.model.CustomAlarm;
import com.example.sunrise_guard.model.FajrAlarm;
import com.example.sunrise_guard.model.Location;
import com.example.sunrise_guard.service.AlarmService;
import com.example.sunrise_guard.service.SunriseService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Popup;
import javafx.util.Duration;
import javafx.application.Platform;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.HashSet;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;

public class Dashboard {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter CLOCK_FMT = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final SunriseService sunriseService;
    private final AlarmService alarmService;

    private ComboBox<String> countryCombo;
    private ComboBox<Location> cityCombo;
    private ComboBox<Integer> leadMinutesCombo;
    private CheckBox fajrEnabledCheck;

    private Label sunriseValueLabel;
    private Label fajrAlarmValueLabel;
    private Label countdownValueLabel;
    private Label zoneInfoLabel;

    private Label currentDateLabel;
    private Label currentDayLabel;
    private Label liveClockLabel;

    private TextField customLabelField;
    private int selectedHour12 = 9;
    private int selectedMinute = 0;
    private Button customTimePickerBtn;
    private Popup timePickerPopup;
    private ComboBox<String> customAmPmCombo;
    private Spinner<Integer> customSnoozeSpinner;
    private Label customCountLabel;
    private Label statusMessageLabel;
    private ListView<Alarm> alarmListView;

    private Timeline ticker;
    private volatile boolean alarmSoundRunning = false;
    private Thread alarmSoundThread;
    private boolean alarmPopupOpen = false;
    private final Set<String> triggeredMinuteKeys = new HashSet<>();

    public Dashboard(SunriseService sunriseService, AlarmService alarmService) {
        this.sunriseService = sunriseService;
        this.alarmService = alarmService;
    }

    public Parent getView() {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(18));
        root.getStyleClass().add("root-pane");

        VBox topHeader = buildHeader();
        VBox fajrCard = buildFajrCard();
        VBox customSection = buildCustomAlarmSection();

        VBox centerLayout = new VBox(16, fajrCard, customSection);
        root.setTop(topHeader);
        root.setCenter(centerLayout);

        initializeSelections();
        refreshFajrDisplay();
        refreshAlarmList();
        updateDateTimeDisplay();
        startTicker();

        return root;
    }

    private VBox buildHeader() {
        Label title = new Label("SunriseGuard");
        title.getStyleClass().add("app-title");

        Label subtitle = new Label("Location-Aware Fajr Wake-Up & Custom Alarms");
        subtitle.getStyleClass().add("app-subtitle");

        statusMessageLabel = new Label("Ready");
        statusMessageLabel.getStyleClass().add("status-pill");

        liveClockLabel = new Label("--:--:-- --");
        liveClockLabel.getStyleClass().add("live-clock");

        currentDayLabel = new Label("---");
        currentDayLabel.getStyleClass().add("day-label");

        currentDateLabel = new Label("-- --- ----");
        currentDateLabel.getStyleClass().add("date-label");

        VBox clockBox = new VBox(2, liveClockLabel, currentDayLabel, currentDateLabel);
        clockBox.setAlignment(Pos.CENTER_RIGHT);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox topRow = new HBox(18, new VBox(3, title, subtitle, statusMessageLabel), spacer, clockBox);
        topRow.setAlignment(Pos.CENTER_LEFT);
        topRow.getStyleClass().add("header-bar");

        VBox wrapper = new VBox(topRow);
        wrapper.setPadding(new Insets(0, 0, 14, 0));
        return wrapper;
    }

    private VBox buildFajrCard() {
        Label cardTitle = new Label("Automatic Fajr Alarm");
        cardTitle.getStyleClass().add("card-heading");

        countryCombo = new ComboBox<>();
        countryCombo.getItems().addAll(sunriseService.getCountries());

        cityCombo = new ComboBox<>();
        cityCombo.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Location item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCity());
            }
        });
        cityCombo.setButtonCell(new ListCell<>() {
            @Override
            protected void updateItem(Location item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : item.getCity());
            }
        });

        leadMinutesCombo = new ComboBox<>();
        leadMinutesCombo.getItems().addAll(40, 45, 50);

        fajrEnabledCheck = new CheckBox("Auto Fajr Enabled");

        Button fajrSnoozeBtn = new Button("Snooze Fajr");
        fajrSnoozeBtn.getStyleClass().add("btn-soft");
        fajrSnoozeBtn.setOnAction(e -> {
            FajrAlarm fajr = alarmService.getFajrAlarm();
            alarmService.snoozeAlarm(fajr);
            fajrEnabledCheck.setSelected(true);
            refreshFajrDisplay();
            refreshAlarmList();
            setStatus("Fajr alarm snoozed for " + fajr.getSnoozeMinutes() + " min.");
        });

        HBox controlsRow = new HBox(12,
                styledFieldBox("Country", countryCombo),
                styledFieldBox("City", cityCombo),
                styledFieldBox("Before Sunrise (min)", leadMinutesCombo),
                new VBox(4, new Label(" "), fajrEnabledCheck),
                new VBox(4, new Label(" "), fajrSnoozeBtn)
        );
        controlsRow.setAlignment(Pos.CENTER_LEFT);

        sunriseValueLabel = new Label("--:-- --");
        sunriseValueLabel.getStyleClass().add("metric-sunrise");

        fajrAlarmValueLabel = new Label("--:-- --");
        fajrAlarmValueLabel.getStyleClass().add("metric-fajr");

        countdownValueLabel = new Label("00:00:00");
        countdownValueLabel.getStyleClass().add("metric-countdown");

        zoneInfoLabel = new Label("");
        zoneInfoLabel.getStyleClass().add("metric-zone");

        HBox metricsRow = new HBox(14,
                metricBox("Sunrise Time", sunriseValueLabel),
                metricBox("Fajr Alarm Time", fajrAlarmValueLabel),
                metricBox("Countdown", countdownValueLabel),
                metricBox("Timezone & Coords", zoneInfoLabel)
        );

        countryCombo.setOnAction(e -> {
            String selectedCountry = countryCombo.getValue();
            if (selectedCountry != null) {
                var cities = sunriseService.getCitiesByCountry(selectedCountry);
                cityCombo.getItems().setAll(cities);
                if (!cities.isEmpty()) {
                    cityCombo.setValue(cities.get(0));
                }
            }
            applyFajrSelection();
            updateDateTimeDisplay();
        });

        cityCombo.setOnAction(e -> {
            applyFajrSelection();
            updateDateTimeDisplay();
        });
        leadMinutesCombo.setOnAction(e -> applyFajrSelection());
        fajrEnabledCheck.setOnAction(e -> applyFajrSelection());

        VBox card = new VBox(14, cardTitle, controlsRow, metricsRow);
        card.getStyleClass().add("surface-card");
        return card;
    }

    private VBox buildCustomAlarmSection() {
        Label sectionTitle = new Label("Custom Alarms (Max 5)");
        sectionTitle.getStyleClass().add("card-heading");

        customCountLabel = new Label("0 / 5 used");
        customCountLabel.getStyleClass().add("app-subtitle");

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox headerRow = new HBox(10, sectionTitle, spacer, customCountLabel);
        headerRow.setAlignment(Pos.CENTER_LEFT);

        customLabelField = new TextField();
        customLabelField.setPromptText("Label (e.g., Study, Class)");
        customLabelField.setPrefWidth(155);

        customTimePickerBtn = new Button(formatSelected12Hour(selectedHour12, selectedMinute));
        customTimePickerBtn.getStyleClass().add("btn-soft");
        customTimePickerBtn.setPrefWidth(115);
        customTimePickerBtn.setOnAction(e -> toggleTimePickerPopup());

        customAmPmCombo = new ComboBox<>();
        customAmPmCombo.getItems().addAll("AM", "PM");
        customAmPmCombo.setValue("PM");
        customAmPmCombo.setPrefWidth(80);
        customAmPmCombo.setOnAction(e -> updateTimePickerButtonText());

        customSnoozeSpinner = new Spinner<>(1, 30, 5);
        customSnoozeSpinner.setPrefWidth(78);

        Button addBtn = new Button("Add Alarm");
        addBtn.getStyleClass().add("btn-primary");
        addBtn.setOnAction(e -> handleAddCustomAlarm());

        HBox addRow = new HBox(10,
                styledFieldBox("Alarm Label", customLabelField),
                styledFieldBox("Time (Click to Pick)", customTimePickerBtn),
                styledFieldBox("AM / PM", customAmPmCombo),
                styledFieldBox("Snooze (min)", customSnoozeSpinner),
                new VBox(4, new Label(" "), addBtn)
        );
        addRow.setAlignment(Pos.CENTER_LEFT);

        alarmListView = new ListView<>();
        alarmListView.setPrefHeight(210);
        alarmListView.getStyleClass().add("alarm-list");
        alarmListView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Alarm alarm, boolean empty) {
                super.updateItem(alarm, empty);
                if (empty || alarm == null) {
                    setGraphic(null);
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                    return;
                }

                Label info = new Label(
                        "[" + alarm.getAlarmCategory() + "]  "
                                + alarm.getLabel()
                                + "  •  " + alarm.getScheduledTime().format(TIME_FMT)
                                + "  •  Snooze: " + alarm.getSnoozeMinutes() + "m"
                );
                info.getStyleClass().add("metric-zone");

                CheckBox toggle = new CheckBox("ON");
                toggle.setSelected(alarm.isEnabled());
                toggle.setOnAction(ev -> {
                    alarm.setEnabled(toggle.isSelected());
                    refreshFajrDisplay();
                    refreshAlarmList();
                    setStatus(alarm.getLabel() + " turned " + (alarm.isEnabled() ? "ON" : "OFF"));
                });

                Button snoozeBtn = new Button("Snooze");
                snoozeBtn.getStyleClass().add("btn-soft");
                snoozeBtn.setOnAction(ev -> {
                    alarmService.snoozeAlarm(alarm);
                    refreshFajrDisplay();
                    refreshAlarmList();
                    setStatus(alarm.getLabel() + " snoozed for " + alarm.getSnoozeMinutes() + " min.");
                });

                Region rowSpacer = new Region();
                HBox.setHgrow(rowSpacer, Priority.ALWAYS);

                HBox row = new HBox(10, info, rowSpacer, toggle, snoozeBtn);
                row.setAlignment(Pos.CENTER_LEFT);
                row.getStyleClass().add("alarm-row-card");

                if (alarm instanceof CustomAlarm customAlarm) {
                    Button deleteBtn = new Button("Delete");
                    deleteBtn.getStyleClass().add("btn-danger");
                    deleteBtn.setOnAction(ev -> {
                        stopAlarmSoundLoop();
                        alarmPopupOpen = false;
                        alarmService.removeCustomAlarm(customAlarm);
                        refreshAlarmList();
                        setStatus("Removed custom alarm: " + customAlarm.getLabel());
                    });
                    row.getChildren().add(deleteBtn);
                }

                setStyle("-fx-background-color: transparent; -fx-padding: 4 0 4 0;");
                setGraphic(row);
            }
        });

        VBox section = new VBox(12, headerRow, addRow, alarmListView);
        section.getStyleClass().add("surface-card");
        VBox.setVgrow(section, Priority.ALWAYS);
        return section;
    }
    private ListView<Integer> createScrollWheel(List<Integer> values, int defaultValue) {
        ListView<Integer> wheel = new ListView<>();
        wheel.getItems().setAll(values);

        double rowHeight = 24.0;
        int visibleCount = 6;
        wheel.setFixedCellSize(rowHeight);
        wheel.setPrefHeight(rowHeight * visibleCount + 4);
        wheel.setPrefWidth(78);
        wheel.getStyleClass().add("alarm-list");

        int defaultIdx = values.indexOf(defaultValue);
        if (defaultIdx >= 0) {
            wheel.getSelectionModel().select(defaultIdx);
            wheel.scrollTo(Math.max(0, defaultIdx - visibleCount / 2));
        }

        wheel.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Integer item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    setText(String.format("%02d", item));
                    setAlignment(Pos.CENTER);
                    boolean selected = isSelected();
                    setStyle(selected
                            ? "-fx-background-color: rgba(37, 99, 235, 0.14); -fx-background-radius: 8; -fx-text-fill: #1d4ed8; -fx-font-weight: bold; -fx-font-size: 13px;"
                            : "-fx-background-color: transparent; -fx-text-fill: #475569; -fx-font-size: 12px;");
                }
            }
        });

        wheel.setOnScroll(event -> {
            event.consume();
            int current = wheel.getSelectionModel().getSelectedIndex();
            if (current < 0) {
                current = 0;
            }
            int step = event.getDeltaY() > 0 ? -1 : 1;
            int next = Math.max(0, Math.min(wheel.getItems().size() - 1, current + step));
            wheel.getSelectionModel().select(next);
            wheel.scrollTo(Math.max(0, next - visibleCount / 2));
            wheel.refresh();
        });

        wheel.getSelectionModel().selectedIndexProperty().addListener((obs, oldV, newV) -> wheel.refresh());
        return wheel;
    }

    private VBox styledFieldBox(String title, javafx.scene.Node control) {
        Label lbl = new Label(title);
        lbl.getStyleClass().add("field-caption");
        return new VBox(4, lbl, control);
    }

    private VBox metricBox(String title, Label valueLabel) {
        Label lbl = new Label(title);
        lbl.getStyleClass().add("metric-title");
        VBox box = new VBox(4, lbl, valueLabel);
        box.getStyleClass().add("metric-box");
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private void initializeSelections() {
        FajrAlarm fajr = alarmService.getFajrAlarm();
        Location loc = fajr.getLocation();

        countryCombo.setValue(loc.getCountry());
        cityCombo.getItems().setAll(sunriseService.getCitiesByCountry(loc.getCountry()));
        cityCombo.setValue(loc);
        leadMinutesCombo.setValue(fajr.getLeadMinutesBeforeSunrise());
        fajrEnabledCheck.setSelected(fajr.isEnabled());
    }

    private void applyFajrSelection() {
        String country = countryCombo.getValue();
        Location city = cityCombo.getValue();
        Integer lead = leadMinutesCombo.getValue();
        if (country == null || city == null || lead == null) {
            return;
        }
        Location resolved = sunriseService.findLocation(country, city.getCity());
        alarmService.updateFajrSettings(resolved, lead, fajrEnabledCheck.isSelected());
        refreshFajrDisplay();
        refreshAlarmList();
        setStatus("Updated Fajr alarm for " + resolved.getCity() + ", " + resolved.getCountry() + " (" + lead + " min before sunrise).");
    }

    private void refreshFajrDisplay() {
        FajrAlarm fajr = alarmService.getFajrAlarm();
        Location loc = fajr.getLocation();
        LocalDate todayInZone = LocalDate.now(loc.getZoneId());
        LocalTime sunrise = sunriseService.calculateSunriseTime(loc, todayInZone);
        fajr.setSunriseTime(sunrise);

        sunriseValueLabel.setText(sunrise.format(TIME_FMT));
        fajrAlarmValueLabel.setText(fajr.getScheduledTime().format(TIME_FMT));
        zoneInfoLabel.setText(loc.getZoneId().getId() + " (" + loc.getLatitude() + ", " + loc.getLongitude() + ")");
        updateCountdownLabel();
    }

    private void updateCountdownLabel() {
        FajrAlarm fajr = alarmService.getFajrAlarm();
        if (!fajr.isEnabled()) {
            countdownValueLabel.setText("DISABLED");
            return;
        }
        ZoneId zoneId = fajr.getLocation().getZoneId();
        countdownValueLabel.setText(sunriseService.formatCountdownToNextOccurrence(fajr.getScheduledTime(), zoneId));
    }

    private void updateDateTimeDisplay() {
        ZoneId activeZone = (alarmService.getFajrAlarm().getLocation() != null)
                ? alarmService.getFajrAlarm().getLocation().getZoneId()
                : ZoneId.systemDefault();

        ZonedDateTime now = ZonedDateTime.now(activeZone);
        liveClockLabel.setText(now.format(CLOCK_FMT));
        String dayName = now.getDayOfWeek().getDisplayName(java.time.format.TextStyle.FULL, Locale.ENGLISH);
        currentDayLabel.setText(dayName);
        currentDateLabel.setText(now.toLocalDate().format(DATE_FMT));
    }

    private void handleAddCustomAlarm() {
        if (alarmService.getCustomAlarms().size() >= AlarmService.MAX_CUSTOM_ALARMS) {
            setStatus("Maximum 5 custom alarms allowed.");
            return;
        }

        String amPm = customAmPmCombo.getValue();
        if (amPm == null) {
            setStatus("Please select AM or PM.");
            return;
        }

        int hour24;
        if ("AM".equals(amPm)) {
            hour24 = (selectedHour12 == 12) ? 0 : selectedHour12;
        } else {
            hour24 = (selectedHour12 == 12) ? 12 : selectedHour12 + 12;
        }

        LocalTime parsedTime = LocalTime.of(hour24, selectedMinute);
        String label = customLabelField.getText();
        int snooze = customSnoozeSpinner.getValue();

        boolean added = alarmService.addCustomAlarm(label, parsedTime, true, snooze);
        if (added) {
            customLabelField.clear();
            refreshAlarmList();
            setStatus("Added custom alarm at " + parsedTime.format(TIME_FMT));
        } else {
            setStatus("Could not add alarm (limit 5 reached).");
        }
    }
    private void toggleTimePickerPopup() {
        if (timePickerPopup != null && timePickerPopup.isShowing()) {
            timePickerPopup.hide();
            return;
        }

        List<Integer> hours = new ArrayList<>();
        for (int h = 1; h <= 12; h++) {
            hours.add(h);
        }

        List<Integer> minutes = new ArrayList<>();
        for (int m = 0; m <= 59; m++) {
            minutes.add(m);
        }

        ListView<Integer> hourWheel = createScrollWheel(hours, selectedHour12);
        ListView<Integer> minWheel = createScrollWheel(minutes, selectedMinute);

        hourWheel.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                selectedHour12 = newV;
                updateTimePickerButtonText();
            }
        });

        minWheel.getSelectionModel().selectedItemProperty().addListener((obs, oldV, newV) -> {
            if (newV != null) {
                selectedMinute = newV;
                updateTimePickerButtonText();
            }
        });

        Button doneBtn = new Button("Done");
        doneBtn.getStyleClass().add("btn-primary");
        doneBtn.setOnAction(e -> {
            updateTimePickerButtonText();
            if (timePickerPopup != null) {
                timePickerPopup.hide();
            }
        });

        HBox wheelsRow = new HBox(10,
                styledFieldBox("Hour (1-12)", hourWheel),
                styledFieldBox("Min (0-59)", minWheel)
        );

        VBox popupCard = new VBox(10, wheelsRow, doneBtn);
        popupCard.setAlignment(Pos.CENTER);
        popupCard.getStyleClass().add("surface-card");

        if (customTimePickerBtn.getScene() != null) {
            popupCard.getStylesheets().addAll(customTimePickerBtn.getScene().getStylesheets());
        }

        timePickerPopup = new Popup();
        timePickerPopup.setAutoHide(true);
        timePickerPopup.getContent().add(popupCard);

        var bounds = customTimePickerBtn.localToScreen(customTimePickerBtn.getBoundsInLocal());
        if (bounds != null) {
            timePickerPopup.show(customTimePickerBtn, bounds.getMinX(), bounds.getMaxY() + 6);
        } else {
            timePickerPopup.show(customTimePickerBtn, 200, 300);
        }
    }

    private void updateTimePickerButtonText() {
        if (customTimePickerBtn != null) {
            customTimePickerBtn.setText(formatSelected12Hour(selectedHour12, selectedMinute));
        }
    }

    private String formatSelected12Hour(int hour12, int minute) {
        String amPm = (customAmPmCombo != null && customAmPmCombo.getValue() != null)
                ? customAmPmCombo.getValue()
                : "PM";
        return String.format("%02d:%02d %s", hour12, minute, amPm);
    }

    private LocalTime parse12Or24HourTime(String rawTime, String amPm) {
        if (rawTime == null || rawTime.isBlank()) {
            return null;
        }
        String[] parts = rawTime.split(":");
        if (parts.length != 2) {
            return null;
        }
        try {
            int hour = Integer.parseInt(parts[0].trim());
            int minute = Integer.parseInt(parts[1].trim());
            if (minute < 0 || minute > 59) {
                return null;
            }
            if (hour >= 13 && hour <= 23) {
                return LocalTime.of(hour, minute);
            }
            if (hour == 0 && "AM".equals(amPm)) {
                return LocalTime.of(0, minute);
            }
            if (hour < 1 || hour > 12) {
                return null;
            }
            if ("AM".equals(amPm)) {
                int h24 = (hour == 12) ? 0 : hour;
                return LocalTime.of(h24, minute);
            } else {
                int h24 = (hour == 12) ? 12 : hour + 12;
                return LocalTime.of(h24, minute);
            }
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private void refreshAlarmList() {
        alarmListView.getItems().setAll(alarmService.getAllAlarms());
        customCountLabel.setText(alarmService.getCustomAlarms().size() + " / " + AlarmService.MAX_CUSTOM_ALARMS + " custom used");
    }

    private void startTicker() {
        ticker = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            updateDateTimeDisplay();
            updateCountdownLabel();
            checkDueAlarms();
        }));
        ticker.setCycleCount(Timeline.INDEFINITE);
        ticker.play();
    }

    private void checkDueAlarms() {
        if (alarmPopupOpen) {
            return;
        }

        ZoneId activeZone = (alarmService.getFajrAlarm().getLocation() != null)
                ? alarmService.getFajrAlarm().getLocation().getZoneId()
                : ZoneId.systemDefault();

        ZonedDateTime now = ZonedDateTime.now(activeZone);
        LocalTime currentMinute = now.toLocalTime().withSecond(0).withNano(0);

        for (Alarm alarm : alarmService.getAllAlarms()) {
            if (!alarm.isEnabled()) {
                continue;
            }

            LocalTime scheduledMinute = alarm.getScheduledTime().withSecond(0).withNano(0);
            if (currentMinute.equals(scheduledMinute)) {
                String triggerKey = alarm.getAlarmCategory() + "|" + alarm.getLabel() + "|" + now.toLocalDate() + "|" + currentMinute;
                if (!triggeredMinuteKeys.contains(triggerKey)) {
                    triggeredMinuteKeys.add(triggerKey);
                    alarmPopupOpen = true;
                    Platform.runLater(() -> triggerAlarmAlert(alarm));
                    break;
                }
            }
        }
    }

    private void triggerAlarmAlert(Alarm alarm) {
        alarmPopupOpen = true;
        startAlarmSoundLoop();

        try {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("SunriseGuard Alarm");
            alert.setHeaderText(alarm.getLabel() + " (" + alarm.getAlarmCategory() + ")");
            alert.setContentText("Alarm Time: " + alarm.getScheduledTime().format(TIME_FMT));

            if (liveClockLabel != null && liveClockLabel.getScene() != null) {
                alert.initOwner(liveClockLabel.getScene().getWindow());
            }

            ButtonType snoozeType = new ButtonType("Snooze (" + alarm.getSnoozeMinutes() + " min)");
            ButtonType dismissType = new ButtonType("Dismiss");
            alert.getButtonTypes().setAll(snoozeType, dismissType);

            Optional<ButtonType> result = alert.showAndWait();
            stopAlarmSoundLoop();

            if (result.isPresent() && result.get() == snoozeType) {
                alarmService.snoozeAlarm(alarm);
                refreshFajrDisplay();
                refreshAlarmList();
                setStatus(alarm.getLabel() + " snoozed for " + alarm.getSnoozeMinutes() + " min.");
            } else {
                alarm.setEnabled(false);
                refreshFajrDisplay();
                refreshAlarmList();
                setStatus(alarm.getLabel() + " dismissed.");
            }
        } finally {
            stopAlarmSoundLoop();
            alarmPopupOpen = false;
        }
    }

    private final Object soundLock = new Object();
    private void startAlarmSoundLoop() {
        stopAlarmSoundLoop();
        alarmSoundRunning = true;

        alarmSoundThread = new Thread(() -> {
            while (alarmSoundRunning) {
                playAlarmTone();
                synchronized (soundLock) {
                    if (!alarmSoundRunning) {
                        break;
                    }
                    try {
                        soundLock.wait(1500);
                    } catch (InterruptedException ex) {
                        break;
                    }
                }
            }
        }, "SunriseGuard-Alarm-Sound");

        alarmSoundThread.setDaemon(true);
        alarmSoundThread.start();
    }

    private void stopAlarmSoundLoop() {
        alarmSoundRunning = false;
        synchronized (soundLock) {
            soundLock.notifyAll();
        }
        alarmSoundThread = null;
    }

    private void playAlarmTone() {
        try {
            java.awt.Toolkit.getDefaultToolkit().beep();
        } catch (Throwable ignored) {
        }
    }

    private void setStatus(String message) {
        statusMessageLabel.setText(message);
    }

    public void stop() {
        stopAlarmSoundLoop();
        if (ticker != null) {
            ticker.stop();
        }
    }
}