# OOP Design Notes

## Encapsulation

`User`, `Movie` and `Booking` keep their fields private. External classes use public getters and controlled operations such as `Booking.cancel()` rather than directly changing internal fields. Repository classes hide file-reading and file-writing details from service classes.

## Inheritance

`CreditCardPayment`, `DebitCardPayment`, `NetBankingPayment` and `PaytmWalletPayment` extend `AbstractPaymentMethod`. Shared demonstration behaviour is placed in the abstract parent class.

## Abstraction

`PaymentMethod`, `UserRepository`, `BookingRepository` and `InventoryRepository` define contracts without exposing implementation details. The application services depend on repository interfaces rather than directly managing file formats.

## Polymorphism

The booking workflow accepts a `PaymentMethod` reference. At runtime, the selected concrete payment object executes its overridden `processPayment()` implementation. The service does not need separate booking logic for each payment type.

## Main class responsibilities

| Class | Responsibility |
|---|---|
| Main | Creates repositories/services and starts the application |
| User | Holds customer identity and password-hash data |
| Movie | Holds movie title and ticket price |
| Booking | Holds booking details and status |
| AuthService | Validates registration and login |
| BookingService | Coordinates booking, payment, inventory and cancellation |
| PaymentMethod | Payment contract |
| AbstractPaymentMethod | Shared payment demonstration behaviour |
| Concrete payment classes | Implement each payment option |
| UserRepository / BookingRepository / InventoryRepository | Persistence contracts |
| FileUserRepository / FileBookingRepository / FileInventoryRepository | File-based persistence implementations |
| ConsoleApplication | Displays menus and collects terminal input |

## Class relationship overview

```mermaid
classDiagram
    class User
    class Movie
    class Booking
    class AuthService
    class BookingService
    class PaymentMethod {
      <<interface>>
      +getName() String
      +processPayment(amount) boolean
    }
    class AbstractPaymentMethod {
      <<abstract>>
      #confirmDemoPayment(amount) boolean
    }
    class CreditCardPayment
    class DebitCardPayment
    class NetBankingPayment
    class PaytmWalletPayment
    class UserRepository {
      <<interface>>
    }
    class BookingRepository {
      <<interface>>
    }
    class InventoryRepository {
      <<interface>>
    }
    class FileUserRepository
    class FileBookingRepository
    class FileInventoryRepository
    class ConsoleApplication

    PaymentMethod <|.. AbstractPaymentMethod
    AbstractPaymentMethod <|-- CreditCardPayment
    AbstractPaymentMethod <|-- DebitCardPayment
    AbstractPaymentMethod <|-- NetBankingPayment
    AbstractPaymentMethod <|-- PaytmWalletPayment
    UserRepository <|.. FileUserRepository
    BookingRepository <|.. FileBookingRepository
    InventoryRepository <|.. FileInventoryRepository
    AuthService --> UserRepository
    BookingService --> BookingRepository
    BookingService --> InventoryRepository
    BookingService --> PaymentMethod
    BookingService --> User
    BookingService --> Movie
    BookingService --> Booking
    ConsoleApplication --> AuthService
    ConsoleApplication --> BookingService
```

## Scope and limitations

- Payment is simulated; there is no real payment gateway.
- Data is stored locally in files, not in the GUI version's MySQL database.
- The local file repositories are intended for a single-user academic demonstration.
- The ticket price is fixed at 100 per ticket, following the GUI code.
