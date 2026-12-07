# Manual Test Plan

| Test ID | Test scenario | Input / action | Expected result |
|---|---|---|---|
| TC-01 | Register a new user | Valid name, unique email, password of 6+ characters | Account is saved and success message appears |
| TC-02 | Reject duplicate account | Register using an existing email | Duplicate-account message appears |
| TC-03 | Reject invalid email | Enter malformed email | Registration is rejected |
| TC-04 | Login with correct credentials | Existing email and correct password | Customer menu opens |
| TC-05 | Login with wrong password | Existing email and incorrect password | Login is rejected |
| TC-06 | Select a movie and show | Choose valid movie, theatre, show and date | Available seats are displayed |
| TC-07 | Reject invalid ticket count | Enter 0 or a value above 9 | Input is rejected and requested again |
| TC-08 | Reject unavailable quantity | Request more seats than available | Booking is not created |
| TC-09 | Complete demo booking | Choose payment method and confirm | Booking ID and receipt are displayed |
| TC-10 | View booking history | Select View my bookings | Only the logged-in user's bookings are displayed |
| TC-11 | Cancel own booking | Enter an active booking ID belonging to the user | Status changes to CANCELLED and seats are restored |
| TC-12 | Prevent another user's cancellation | Enter another user's booking ID | Cancellation is rejected |
| TC-13 | Prevent repeated cancellation | Cancel an already cancelled booking | Cancellation is rejected |
| TC-14 | Persistence after restart | Exit and relaunch application | User and booking records remain available |

## Verification status

The source is compiled and the menu/input flow is smoke-tested in the build environment. Full database integration tests are not applicable because this terminal version uses local files. Before academic submission, run the scenarios above on the target Windows/NetBeans computer and add genuine screenshots of the results.
