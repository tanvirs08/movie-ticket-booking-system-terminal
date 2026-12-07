# Movie Ticket Booking System — Terminal Version

A Java command-line implementation of the Movie Ticket Booking System. It is a separate terminal interface that follows the same main workflow and catalogue as the supplied Java Swing GUI project.

## Features

- Customer registration and login
- Password hashing with PBKDF2-HMAC-SHA256 and a unique random salt
- Movie selection: Robo 2, sahoo, arvandi sametha
- Theatre selection: srivishnu, galaxy, asscars, PVR
- Show-time selection: 7:00AM, 11:00AM, 2:00PM, 6:00PM, 9:00PM
- Date selection and input validation
- Ticket availability and booking (1–9 tickets)
- Fare calculation at 100 per ticket, matching the supplied GUI calculation
- Credit Card, Debit Card, Net Banking and Paytm Wallet payment choices
- Booking receipt, booking history and cancellation
- Seat inventory is restored when a confirmed booking is cancelled
- Local file persistence; no database server or third-party library is required

## Technology

- Java (source/target compatibility: Java 8)
- Object-oriented design: encapsulation, inheritance, abstraction and polymorphism
- Java Collections, LocalDate, file I/O and PBKDF2 password hashing

## Requirements

- JDK 8 or later
- NetBeans (optional) or a terminal/command prompt

## Run in Windows

1. Extract this project folder.
2. Install a JDK if Java is not already installed.
3. Double-click `run.bat`, or open Command Prompt in this folder and run:

   ```bat
   run.bat
   ```

## Run with Ant

```bash
ant clean jar
ant run
```

The executable JAR is created at `dist/MovieTicketBookingTerminal.jar`. Run it with:

```bash
java -jar dist/MovieTicketBookingTerminal.jar
```

## Open in NetBeans

Use **File → Open Project** and select the extracted `movie-ticket-booking-system-terminal` folder (NetBeans recognises the included `pom.xml` as a Maven project). If Maven support is unavailable, run `run.bat` or use the included Ant `build.xml`.

## Data storage

On first launch, the application creates a `data` folder containing:

- `users.txt` — registered users; passwords are stored as salted hashes, not plain text.
- `bookings.txt` — booking records and status.
- `inventory.properties` — remaining ticket counts by movie, theatre, show time and date.

Keep the `data` folder if you want to retain local records. It is excluded from Git to avoid publishing personal user records.

## Payment notice

Payment options are **simulation only** for an academic project. No card number, CVV, bank credential or wallet credential is requested or stored. No real payment is processed.

## Relationship to the GUI version

The supplied GUI version uses Java Swing and connects to MySQL. This terminal implementation uses a local file-based repository so it can run without configuring a database server. The movie names, theatre names, show times, 100-per-ticket fare rule and initial theatre/show seat counts are based on the supplied GUI source and `db.sql`. The terminal version tracks inventory separately by movie and date, which is an improvement over the original `table3` schema that stores counts only by theatre and show time.

## Project structure

```text
src/
└── movieticketbooking/
    ├── Main.java
    ├── model/       User, Movie, Booking
    ├── payment/     PaymentMethod, AbstractPaymentMethod and implementations
    ├── repository/  Repository interfaces and file-based implementations
    ├── service/     AuthService, BookingService
    └── ui/          ConsoleApplication

data/                Created/populated at runtime
build.xml            Ant build
pom.xml              Maven project metadata (open this project in NetBeans)
run.bat              Windows compile-and-run script
```

## Academic note

This is a classroom demonstration, not a production ticketing or payment platform. It does not connect to a real cinema inventory system or payment gateway. Local data files are intended for a single-user demonstration and are not designed for concurrent multi-user access.
