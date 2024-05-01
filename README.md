# ShareWheels: Ride Sharing for Students (Android, Firebase)

***ShareWheels*** is an Android app in Java where students offer and request rides. A driver posts a ride offer, a rider posts a ride request, and either side can accept the other's post. Rides are paid in ride points: every new user starts with 100 points, and 50 points move from the rider to the driver once both have confirmed that the ride took place.

- **Course:** CSCI 6060 Mobile Software Development, University of Georgia (UGA), Spring 2024 (final project), part of my M.S. in Computer Science
- **Stack:** Java, Android SDK 34 (minSdk 26), Firebase Authentication, Firebase Realtime Database, RecyclerView
- **Team:** two people

## Features

- **Accounts:** register, log in, reset a forgotten password by email and log out, all through Firebase Authentication.
- **Driver screen:** post a ride offer (date, origin, destination) and accept open ride requests of riders.
- **Rider screen:** post a ride request and accept open ride offers of drivers.
- **My Rides:** three tabs for the user's own rides. Pending rides are not accepted yet and can be deleted, active rides are accepted and waiting for the trip, completed rides are confirmed by both sides.
- **Two-sided completion:** the rider and the driver each confirm a ride from their own account. After the first confirmation the button reads "Waiting for partner"; the second confirmation completes the ride and moves the points.
- **My Account:** name, email and the current ride-points balance.

## Screenshots

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/01-login.png" width="220" alt="Login"><br><sub>Login</sub></td>
    <td align="center"><img src="docs/screenshots/02-home.png" width="220" alt="Home"><br><sub>Home</sub></td>
    <td align="center"><img src="docs/screenshots/03-offer-ride.png" width="220" alt="Driver offers a ride"><br><sub>Driver offers a ride</sub></td>
    <td align="center"><img src="docs/screenshots/04-ride-offers.png" width="220" alt="Rider sees the offers"><br><sub>Rider sees the offers</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/05-pending-rides.png" width="220" alt="Pending rides"><br><sub>Pending rides</sub></td>
    <td align="center"><img src="docs/screenshots/06-active-ride.png" width="220" alt="Accepted ride, waiting for confirmation"><br><sub>Accepted ride, waiting for confirmation</sub></td>
    <td align="center"><img src="docs/screenshots/07-completed-ride.png" width="220" alt="Completed ride"><br><sub>Completed ride</sub></td>
    <td align="center"><img src="docs/screenshots/08-account.png" width="220" alt="Account with ride points"><br><sub>Account with ride points</sub></td>
  </tr>
</table>

## Architecture

```mermaid
flowchart LR
    subgraph App["Android app (Java)"]
        A["Activities<br/>Splash, Login, Register, ForgotPass,<br/>Main, Driver, Rider, MyRides, MyAccount"]
        F["Fragments in MyRides<br/>Pending, Active, Completed"]
        R["RecyclerView adapters<br/>AdapterDisplayRides,<br/>AdapterDisplayMyRidesFrag"]
        O["FirebaseOps<br/>one class for every database call,<br/>results returned through callbacks"]
        A --> R
        F --> R
        A --> O
        F --> O
        R --> O
    end
    O --> AU["Firebase Authentication"]
    O --> DB[("Firebase Realtime Database<br/>users / rides")]
```

- **One class talks to Firebase:** `FirebaseOps` holds every read and write. Firebase answers asynchronously, so each operation takes a small callback interface and the screen reacts when the answer arrives.
- **Two nodes in the database:** `users` holds each profile, the ride-points balance and the ids of the user's rides. `rides` holds each ride with its date, origin, destination, cost, rider id, driver id and the two completion flags.
- **One ride model for offers and requests:** an offer is a ride with a driver and no rider yet; a request is a ride with a rider and no driver yet. Accepting a post fills in the missing side, so one `Ride` class and one set of list code serve both screens.
- **Points move exactly once:** `FirebaseOps.completeRide` updates the ride inside a Firebase transaction, because both sides can confirm at the same moment from two phones. The confirmation that completes the ride sets a `pointsTransferred` field; only then are both balances changed, in a single update with the server-side `increment`.
- **Passwords stay in Firebase Authentication:** the database holds the profile and the balance, never the password.

## Run it

1. Open the project in Android Studio (built with Hedgehog, Android Gradle Plugin 8.2.1).
2. Create a Firebase project, add an Android app with the package name `edu.uga.cs.sharewheels`, and place its `google-services.json` in the `app/` folder.
3. In the Firebase console, enable Email/Password under Authentication and create a Realtime Database.
4. Run the app on an emulator or a phone with API 26 or newer.

## Limits

- Every ride costs a fixed 50 ride points; there is no pricing by distance.
- A ride partner is shown by user id, not by name.
- A rider's balance is not checked before a ride, so it can go below zero.

## Key takeaways

- Firebase calls return later, so every database operation is designed around callbacks while the screens stay responsive.
- Modelling offers and requests as one `Ride` with an empty rider or driver avoids writing everything twice.
- State that two users change at different times needs care: a ride is complete only when both flags are set, and the points must move exactly once, which is why the update runs in a transaction.
- Two people on one codebase means feature branches, pull requests and regular merge conflicts.
