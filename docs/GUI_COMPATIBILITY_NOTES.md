# Compatibility Notes: GUI and Terminal Versions

The GUI source supplied for this project is a Java Swing application with MySQL/JDBC. The terminal version is a separate Java console implementation.

The following business choices were retained from the GUI source:

- Movies: `Robo 2`, `sahoo`, `arvandi sametha`.
- Theatres: `srivishnu`, `galaxy`, `asscars`, `PVR`.
- Show times: `7:00AM`, `11:00AM`, `2:00PM`, `6:00PM`, `9:00PM`.
- Fare calculation: 100 per ticket (`movie.java` multiplies ticket count by 100).
- Maximum ticket count in one booking: fewer than 10 and greater than 0 in the GUI condition.
- Initial theatre/show ticket counts: taken from the supplied `db.sql` `table3` rows.
- Payment labels: Credit Card, Debit Card, Net Banking and Paytm Wallet.

Differences that must be disclosed in the report:

1. The GUI version uses MySQL; the terminal version uses local text/properties files to avoid requiring MySQL setup for the console demonstration.
2. The terminal version records booking history and cancellation status locally. The GUI database schema supplied contains only `register` and `table3`, and does not define a booking-history table.
3. The terminal version asks for a date and tracks seat counts by movie, theatre, show time and date. The original GUI `table3` schema tracks only theatre and show time.
4. Terminal payment is simulated and does not collect or process actual payment credentials.
5. The GUI source has a mismatch between the database name in `db.sql` (`db`) and the database name used by the Java connection code (`java_dbmovies`).

These are implementation differences, not claims that both interfaces share one live database.
