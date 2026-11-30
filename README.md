# GuildHub – Guild Treasury & Recharge Hall
Android (Kotlin, XML/ViewBinding) · Firebase Authentication · Firebase Realtime Database

## 1. Setup in Android Studio
1. Open this folder in Android Studio (Koala or newer, JDK 17).
2. Firebase Console → create project → add Android app, package `com.guildhub.app`.
3. Add your debug **SHA-1** (Gradle → `app` → Tasks → android → signingReport).
4. Authentication → Sign-in method → enable **Email/Password** and **Google**.
5. Build → Realtime Database → Create database → paste `database.rules.json` into Rules.
6. Download `google-services.json` → place in `app/` → Sync Gradle → Run.

## 2. App Features
- Register / Login (email + password), Google Sign-In, Logout; main screens blocked unless logged in
- Codashop-style store with 2 games: **Mobile Legends: Bang Bang** (User ID + Zone ID) and **Valorant** (Riot ID Name#TAG)
- Top-up flow: 1) enter account, 2) select item (Diamonds / Valorant Points), 3) pay with **GCash only**
- Orders: Create (Buy Now), Read (realtime My Orders), Update (Edit pending order, Pay), Delete
- Input validation for IDs and GCash number (09XXXXXXXXX). Payment is simulated (no real GCash API)

## 3. UI/UX Design
Guild theme: stone-dark background, wood panels, gold accents.
Flow: Login -> Home (game cards) -> Top-up page (steps 1-3, sticky total + Buy Now) -> My Orders (cards with Pay / Edit / Delete).

## 4. Authentication (separate section)
| Action | API |
|---|---|
| Register | `createUserWithEmailAndPassword` |
| Login | `signInWithEmailAndPassword` |
| Google | `GoogleSignIn` → `GoogleAuthProvider.getCredential` → `signInWithCredential` |
| Logout | `FirebaseAuth.signOut()` |
| Guard | `MainActivity.onCreate` checks `currentUser`; `LoginActivity.onStart` skips login if signed in |

## 5. Realtime Database Structure
```
users
 └── {uid}
      └── orders
           └── {orderId}: { id, gameId, game, userId, zoneId, item, price,
                            payment:"GCash", gcashNumber, status:"Pending|Paid", createdAt }
```
| CRUD | Where | Code |
|---|---|---|
| Create | TopUpActivity | `ref.push().key` + `setValue(order)` |
| Read | OrdersActivity | `addValueEventListener` (onStart) |
| Update | TopUpActivity (edit) / OrdersActivity (Pay) | `setValue(order)` / `child("status").setValue("Paid")` |
| Delete | OrdersActivity | `removeValue()` |

Rules: a user can only read/write `users/{uid}` (see `database.rules.json`).

## 6. Android Lifecycle
| Callback | Used for |
|---|---|
| onCreate | inflate UI, init Firebase refs, set click listeners, auth guard |
| onStart | attach realtime listener (OrdersActivity); auto-login check (LoginActivity) |
| onResume | UI is interactive (logged) |
| onPause | activity partially hidden (logged) |
| onStop | **detach** the database listener to avoid leaks/battery use |
| onDestroy | final cleanup (logged) |
Watch Logcat with filters `LoginLifecycle` and `MainLifecycle`, `TopUpLifecycle`, `OrdersLifecycle` during the demo.

## 7. Group Comment (to post)
App: **GuildHub** – a guild-themed Codashop-style in-game top-up store (Mobile Legends & Valorant, GCash only).
Members: (list all members, including the representative)
