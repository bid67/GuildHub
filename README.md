# GuildHub – Guild Top-up Store
Android (Kotlin, XML/ViewBinding) · Firebase Authentication (email/password) · Firebase Realtime Database

## 1. Setup in Android Studio
1. Open this folder in Android Studio (Koala or newer, JDK 17).
2. Firebase Console → create project → add Android app, package `com.guildhub.app`.
3. Authentication → Sign-in method → enable **Email/Password**.
4. Build → Realtime Database → Create database → paste `database.rules.json` into Rules.
5. Download `google-services.json` → place in `app/`. If the database is not in the default region, paste its URL into `Db.kt`.
6. Sync Gradle → Run.

## 2. App Features
- Separate **Register** screen (guild name, email, password, confirm) and **Login** screen
- Show/hide password eye icon, loading spinner, and short friendly error messages
- Session persistence; every screen is blocked unless logged in
- **Profile** screen (guild name, email, member since) with Logout
- Store with 5 games: Mobile Legends: Bang Bang, Valorant, Genshin Impact, League of Legends, Steam Wallet
- Top-up flow: 1) enter account, 2) select item, 3) choose payment
- Payment methods: GCash, Smart / Sun, DITO (mobile number) and Visa / Mastercard (card form with Luhn check, expiry and CVV validation)
- Orders: Create (Pay Now / Pay Later), Read (realtime list with date and time), Update (Edit pending order, Pay), Delete
- Confirm popup and success popup (bouncing check icon); fade transitions between screens
- Payment is simulated (no real payment API). Card numbers, expiry dates and CVV are **never stored**; only the brand and last 4 digits are saved.

## 3. UI/UX Design
Guild theme: stone-dark gradient background, wood-toned cards, gold accents, parchment text.
Flow: Login ⇄ Register → Home (game list) → Top-up (steps 1-3, sticky total) → Confirm popup → Success popup → My Orders. Profile is opened from the icon on the home header.

**Design choices**
- The app uses a single dark guild theme by design (the look is part of the brand), so it does not switch to a light theme.
- Rotation and tablets: forms are centered with a maximum width; the item grid adds columns on wide screens; typed text and selected item/payment survive rotation (Android restores fields and the screen saves the selections in `onSaveInstanceState`). Open popups close on rotation.

## 4. Authentication
| Action | API |
|---|---|
| Register | `createUserWithEmailAndPassword` + `UserProfileChangeRequest` (display name) |
| Login | `signInWithEmailAndPassword` |
| Logout | `FirebaseAuth.signOut()` (Profile screen) |
| Guard | each Activity checks `currentUser`; `LoginActivity.onStart` skips login when signed in |
| Errors | `AuthErrors.message()` maps Firebase exceptions to short messages |

## 5. Realtime Database Structure
```
users
 └── {uid}
      └── orders
           └── {orderId}: { id, gameId, game, userId, zoneId, item, price,
                            payment, paymentRef, status:"Pending|Paid", createdAt }
```
| CRUD | Where | Code |
|---|---|---|
| Create | TopUpActivity | `ref.push().key` + `setValue(order)` |
| Read | OrdersActivity | `addValueEventListener` (onStart) |
| Update | TopUpActivity (edit) / OrdersActivity (Pay) | `setValue(order)` / `child("status").setValue("Paid")` |
| Delete | OrdersActivity | `removeValue()` |

Rules: a user can only read/write `users/{uid}` (see `database.rules.json`).

## 6. Android Lifecycle
All activities log `onCreate`, `onStart`, `onResume`, `onPause`, `onStop`, `onDestroy` (Logcat filters: `LoginLifecycle`, `RegisterLifecycle`, `MainLifecycle`, `ProfileLifecycle`, `TopUpLifecycle`, `OrdersLifecycle`).
`OrdersActivity` attaches the database listener in `onStart` and detaches it in `onStop`.

## 7. Group Comment (to post)
App: **GuildHub** – a Codashop-style game top-up store (Mobile Legends, Valorant, Genshin Impact, League of Legends, Steam Wallet).
Members: (list all members, including the representative)
