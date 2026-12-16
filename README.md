# SunriseGuard – Smart Fajr & Sunrise Alarm System

![SunriseGuard Dashboard](screenshots/dashboard.png)

SunriseGuard is a JavaFX-based desktop application designed to help users wake up before sunrise by automatically calculating local sunrise times and scheduling alarms accordingly. It also allows users to create and manage up to five additional custom alarms through a clean and modern graphical interface.

The application supports multiple countries and locations, making it useful for users in different time zones.


## Features

### 1. Smart Fajr Alarm
- Automatically calculates daily sunrise times based on the selected location.
- Schedules a wake-up alarm 40, 45, or 50 minutes before sunrise.
- Allows users to enable or disable the automatic alarm.
- Displays the calculated sunrise time and scheduled alarm time.
- Automatically updates the alarm schedule according to the date.

### 2. Multiple Country & Location Support
- Supports Bangladesh, India, and Pakistan.
- Allows users to select their country and city.
- Uses location coordinates and time zone information for sunrise calculations.
- Automatically adjusts the schedule according to the selected location's local time.

### 3. Custom Alarm Management
- Allows users to add up to five custom alarms.
- Set personalized alarm times and labels.
- Enable or disable individual alarms.
- Edit and delete existing alarms.
- Manage multiple alarms independently.

### 4. Live Dashboard & Clock
- Displays a real-time digital clock in HH:mm:ss format.
- Shows the current day and date.
- Displays the next scheduled alarm.
- Provides a countdown to the upcoming alarm.
- Shows the status of all active and inactive alarms.

### 5. Alarm Notifications
- Plays an audio alert when an alarm is triggered.
- Supports continuous alarm notifications.
- Provides Snooze and Dismiss options.
- Allows users to manage triggered alarms through a graphical popup.

## Technologies Used

- **Programming Language:** Java (JDK 25)
- **GUI Framework:** JavaFX 21
- **Styling:** CSS
- **Build Tool:** Apache Maven
- **Programming Concepts:** Object-Oriented Programming (OOP)
- **Data Structures:** ArrayList
- **Date & Time API:** Java Time API (`LocalDate`, `LocalTime`, `ZoneId`)
- **IDE:** IntelliJ IDEA

## OOP Concepts Implemented
- **Encapsulation:** Protecting internal state in `Alarm`, `FajrAlarm`, `CustomAlarm`, and `Location` using `private` fields and controlled `public` getters and setters.
- **Abstraction:** Defining `Alarm` as an `abstract` base class with abstract behavior (`getAlarmCategory()`), and isolating astronomical math and alarm management logic inside `SunriseService` and `AlarmService`.
- **Inheritance:** Extending the abstract `Alarm` superclass into specialized `FajrAlarm` and `CustomAlarm` subclasses to reuse common properties (`label`, `scheduledTime`, `enabled`, `snoozeMinutes`).
- **Polymorphism:** Storing and managing both `FajrAlarm` and `CustomAlarm` instances inside a single `ArrayList<Alarm>` collection and invoking overridden methods dynamically at runtime.
## Project Structure
```text
Sunrise_Guard/
├── src/
│   └── main/
│       ├── java/
│       │   ├── com.example.sunrise_guard/
│       │   │   ├── main/
│       │   │   │   └── Main.java
│       │   │   ├── model/
│       │   │   │   ├── Alarm.java
│       │   │   │   ├── FajrAlarm.java
│       │   │   │   ├── CustomAlarm.java
│       │   │   │   └── Location.java
│       │   │   ├── service/
│       │   │   │   ├── AlarmService.java
│       │   │   │   └── SunriseService.java
│       │   │   └── ui/
│       │   │       ├── Dashboard.java
│       │   │       └── Launcher.java
│       │   └── module-info.java
│       └── resources/
│           └── com.example.sunrise_guard/
│               └── style.css
│
├── pom.xml
└── README.md
```

## How to Run

1. Clone the repository:
   git clone https://github.com/MunjurKadir/Sunrise_Guard.git
2. Open the project in IntelliJ IDEA or Eclipse:
   Import it as a Maven project so JavaFX 21 dependencies load automatically.
3. Verify Java configuration:
   Ensure JDK 21 or higher is configured as the Project SDK.
4. Run the application:
   Locate Main.java inside the main package (com.example.sunrise_guard.main.Main) and run it to launch SunriseGuard.

## Data Storage

- SunriseGuard currently uses Java ArrayList<Alarm> collections to store and manage alarm records in memory.

- Note: All alarm configurations and snooze states are stored in runtime memory and reset when the application is closed. No external database or internet connection is required.

## Project Limitations

- Sunrise calculations depend on the selected location and date.
- Location coordinates are configured programmatically rather than fetched via automatic GPS detection.
- Uses system beep tones (Toolkit.getDefaultToolkit().beep()) rather than custom MP3/WAV audio ringtones.
- The initial version supports a limited number of countries and cities.
- Alarm scheduling requires the application to remain running.
- Alarms may not trigger while the computer is sleeping or shut down.
- No cloud synchronization or user authentication is currently implemented.
- Custom alarms are limited to five.

## Future Improvements

- Full five daily prayer time calculations (Fajr, Dhuhr, Asr, Maghrib, Isha) and Hijri calendar integration.
- Database integration using PostgreSQL or SQLite.
- User authentication and personalized profiles.
- Cloud synchronization across multiple devices.
- Spring Boot backend and REST API integration.
- Expanded country and city support.
- Background alarm scheduling and system startup integration.
- Additional prayer time calculations and prayer reminders.
- Advanced alarm sounds and customization.
- Improved dashboard with graphical statistics.
- Mobile application support.

## Project Purpose

SunriseGuard was developed as an academic Object-Oriented Programming (OOP) project to demonstrate practical applications of Java, the four pillars of OOP, ArrayList data structures, astronomical time calculation, and modern JavaFX desktop UI development.

The project is also designed for continuous development, allowing new technologies and features to be integrated as part of future academic learning and software engineering practice.

**Developed by:** SM Munjur Kadir  
**Project Name:** SunriseGuard – Smart Fajr & Sunrise Alarm System  
**Language:** Java  
**GUI Framework:** JavaFX 21  
**Build Tool:** Apache Maven  
**Data Structure:** ArrayList
