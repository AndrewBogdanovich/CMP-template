# Data Model: Delivery Addresses

**Feature**: `002-delivery-addresses` | **Date**: 2026-12-01

## Domain entities

### DeliveryAddress

Saved delivery location on device.

| Field | Type | Notes |
|-------|------|--------|
| `id` | Long | Stable local identity (SQLDelight row id) |
| `city` | String | Required, non-blank |
| `street` | String | Required, non-blank |
| `house` | String | Required, non-blank |
| `building` | String? | Optional corpus; null/blank stored as null |
| `latitude` | Double | WGS84 |
| `longitude` | Double | WGS84 |
| `isActive` | Boolean | At most one `true` among all rows |
| `createdAtEpochMs` | Long | For newest-first ordering |

**Display line (Home)**: `city, street, house` + optional `, корпус {building}`.

### AddressDraft (presentation / not persisted)

In-picker working selection before Save.

| Field | Notes |
|-------|--------|
| `query` | Search text |
| `suggestions` | List of `AddressSuggestion` |
| `pin` | `GeoPoint` (camera/pin); set from GPS/Minsk/search/tap |
| `city` / `street` / `house` / `building` | Display-only; filled only from suggestion or reverse after tap/drag |
| `canSave` | true iff required fields present, in BY, under limit / dedup path OK |
| `error` | User-visible recoverable message |

### AddressSuggestion

| Field | Notes |
|-------|--------|
| `label` | Suggestion row text |
| `city`, `street`, `house`, `building?` | Parsed parts |
| `point` | `GeoPoint` |
| `countryCode` | Expect `BY` |

### GeoPoint

`latitude: Double`, `longitude: Double`

### ActiveAddressSelection

Derived: the single `DeliveryAddress` with `isActive == true`, or none.

## Persistence (SQLDelight)

```sql
CREATE TABLE delivery_address (
  id INTEGER NOT NULL PRIMARY KEY AUTOINCREMENT,
  city TEXT NOT NULL,
  street TEXT NOT NULL,
  house TEXT NOT NULL,
  building TEXT,
  latitude REAL NOT NULL,
  longitude REAL NOT NULL,
  is_active INTEGER NOT NULL DEFAULT 0,
  created_at_epoch_ms INTEGER NOT NULL
);
```

Queries (logical):
- `observeAllNewestFirst`
- `observeActive`
- `count`
- `findDuplicate(city, street, house, building)`
- `insert` / `deleteById`
- `clearActive` + `setActive(id)` (transaction)
- `activateNextAfterDelete` helper in repository

Keep existing `meta` table unless removed in a dedicated cleanup task.

## Validation rules

| Rule | Enforcement |
|------|-------------|
| Save requires city, street, house | Domain/repo + Store disables Save |
| building optional | Nullable column |
| Max 10 rows | `count() < 10` before insert; duplicate-activate bypasses insert |
| Exactly one active when ≥1 row after save/switch | Transaction: clear all active → set one |
| New save → active | After insert or dedup hit |
| Belarus only | Geocoding layer rejects non-BY; Store shows error |
| Dedup | Normalized equality on city+street+house+building → activate existing, no second row |
| Display-only fields | UI: no TextField for parts; only search box editable |

## State transitions

```text
[No addresses]
    Home: no current address
    List: empty → CTA → Picker
    Picker Save (valid) → insert + active → Home (shows address)

[Has addresses]
    Home → List
    List select active → set active → Home
    List add → Picker → Save → Home
    List delete inactive → stay on List
    List delete active (others remain) → activate next/first → stay on List
    List delete last → empty state (CTA → Picker); Home clears current
```

## Normalization (dedup)

Before compare/store: trim; collapse internal whitespace; case-fold (Unicode default); treat blank building as null.
