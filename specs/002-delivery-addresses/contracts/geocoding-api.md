# Contract: Geocoding & Location

## Domain ports

```kotlin
interface GeocodingRepository {
    suspend fun suggest(query: String, bias: GeoPoint?): List<AddressSuggestion>
    suspend fun reverse(point: GeoPoint): AddressSuggestion?
}

interface DeviceLocationProvider {
    suspend fun currentOrNull(): GeoPoint?  // null if denied/unavailable/timeout
}
```

Impl in `:core:data`. Feature Stores call these ports only.

## Photon HTTP (external)

Base: `https://photon.komoot.io`  
Transport: existing shared Ktor `HttpClient`  
Country filter: `countrycode=BY` on forward search.

### Suggest

`GET /api/?q={query}&countrycode=BY&limit={n}`  
Optional: `lat`, `lon` from current pin/bias; `lang=ru` when Photon accepts it.

**Client rules**:
- Min query length 3 (or empty → empty list)
- Debounce owned by Store (~300ms)
- Cancel/ignore stale responses (generation token)

### Reverse

`GET /reverse?lat={lat}&lon={lon}`

**Client rules**:
- If result country ≠ BY (or missing) → return null / domain reject
- Map properties → `AddressSuggestion` (may omit house → not savable until complete)

### Failure modes

| Condition | App behavior |
|-----------|----------------|
| Network error / HTTP error | User-visible recoverable error; keep last good draft pin |
| Empty suggestions | Empty list UI, no crash |
| Fair-use throttle | Same as network error message |

### Attribution

Credit OSM / OpenFreeMap on map; Photon attribution in about or map custom attribution string where required.

## Constants

| Name | Value |
|------|--------|
| Minsk fallback | lat `53.9045`, lon `27.5615` (approx. center) |
| Max saved addresses | `10` |
| Search debounce | `~300ms` |
| OpenFreeMap style URL | `https://tiles.openfreemap.org/styles/liberty` |
