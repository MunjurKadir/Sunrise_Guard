package com.example.sunrise_guard.main;

import com.example.sunrise_guard.service.AlarmService;
import com.example.sunrise_guard.service.SunriseService;
import com.example.sunrise_guard.ui.Dashboard;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.net.URL;

public class Main extends Application {
    private Dashboard dashboard;

    @Override
    public void start(Stage stage) {
        SunriseService sunriseService = new SunriseService();
        AlarmService alarmService = new AlarmService(sunriseService);

        dashboard = new Dashboard(sunriseService, alarmService);
        Scene scene = new Scene(dashboard.getView(), 960, 650);

        URL cssUrl = getClass().getResource("/com/example/sunrise_guard/style.css");
        if (cssUrl != null) {
            scene.getStylesheets().add(cssUrl.toExternalForm());
        }

        stage.setTitle("SunriseGuard");
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        if (dashboard != null) {
            dashboard.stop();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
