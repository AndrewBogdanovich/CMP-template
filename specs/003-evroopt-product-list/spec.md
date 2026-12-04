# Feature Specification: Catalog (Evroopt + Evroopt Super)

**Feature Branch**: `003-evroopt-product-list`

**Created**: 2026-12-01

**Updated**: 2026-12-04

**Status**: Draft

**Input**: Expand catalog POC: two stores (Евроопт, Евроопт Супер); catalog home shows store cards; selecting a card opens that store’s product list; product requests use the user’s active delivery address coordinates against Yandex Eda Belarus retail (`eda.yandex.by`); infinite scroll; no pull-to-refresh / offline cache; Android + iOS.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Browse store cards on Catalog home (Priority: P1)

A guest user opens Catalog from Home and sees a catalog home screen with two store cards — **Евроопт** and **Евроопт Супер**. Cards show a clear store name (and optional store image/placeholder). Tapping a card opens that store’s product list.

**Why this priority**: Store selection is the new entry to assortment; without it the multi-store expansion has no UX.

**Independent Test**: From Home open Catalog → see both store cards → tap each → land on a product list scoped to that store.

**Acceptance Scenarios**:

1. **Given** the app is open on Home, **When** the user opens Catalog, **Then** a catalog home screen shows cards for Евроопт and Евроопт Супер (not an immediate product list).
2. **Given** catalog home is shown, **When** the user taps the Евроопт card, **Then** a product list screen for Евроопт opens.
3. **Given** catalog home is shown, **When** the user taps the Евроопт Супер card, **Then** a product list screen for Евроопт Супер opens.
4. **Given** a product list for one store is open, **When** the user navigates back, **Then** they return to catalog home with both store cards still available.

---

### User Story 2 - Product list uses active delivery address (Priority: P1)

When the user has an active delivery address, product requests for the selected store use that address’s coordinates so the assortment reflects the Yandex Eda storefront for that location. If there is no active address, the product list explains that an address is required and offers a path back / to set an address rather than loading with a hidden hardcoded point.

**Why this priority**: Address-dependent assortment is the core expansion beyond the fixed-Minsk POC.

**Independent Test**: Save/activate an address on Home → open a store → products load; clear/remove active address → opening a store shows an address-required state instead of a silent hardcoded catalog.

**Acceptance Scenarios**:

1. **Given** an active delivery address with coordinates exists, **When** the user opens a store product list, **Then** products are requested using that address’s latitude/longitude.
2. **Given** the user changes the active delivery address, **When** they open (or re-enter) a store product list, **Then** the list is fetched again for the new coordinates (no stale list from the previous address).
3. **Given** there is no active delivery address, **When** the user opens a store product list, **Then** they see a clear message that a delivery address is required (not an empty product grid pretending to be a catalog).
4. **Given** no active address on the product list, **When** a primary recovery action is shown, **Then** the user can leave the list (back) and set an address via the existing address flow on Home.

---

### User Story 3 - Browse products for the selected store (Priority: P1)

On a store’s product list, the user sees loading, then a scrollable list of product cards (photo, name, price) for that store’s Yandex Eda retail catalog.

**Why this priority**: Without products, store cards have no value.

**Independent Test**: Open Евроопт with an active address → see product cards; open Евроопт Супер → see that store’s products (lists may differ).

**Acceptance Scenarios**:

1. **Given** a store product list just opened and a network request is in progress, **When** the user views the screen, **Then** a clear loading indicator is shown before results appear.
2. **Given** the first page loads successfully, **When** the list is shown, **Then** each visible card includes image area (or placeholder), name, and price.
3. **Given** a product has no usable image, **When** its card is shown, **Then** a placeholder appears and name/price remain visible.
4. **Given** the first page returns no products, **When** loading finishes, **Then** an empty-state message is shown (not a blank screen).

---

### User Story 4 - Load more products while scrolling (Priority: P2)

Scrolling near the end of the loaded items requests the next page for the **same store** and active coordinates, appending products.

**Independent Test**: Multi-page catalog → scroll near bottom → additional distinct products appear.

**Acceptance Scenarios**:

1. **Given** more products are available, **When** the user scrolls near the end, **Then** the next page is requested and new cards are appended.
2. **Given** a next-page request is in progress, **When** the user is at the bottom, **Then** a lightweight “loading more” affordance is visible without replacing existing cards.
3. **Given** the last page has been loaded, **When** the user scrolls to the end, **Then** no further pages are requested.
4. **Given** a next-page request fails, **When** the error occurs, **Then** already loaded products stay visible and the user can retry loading more.

---

### User Story 5 - Recover from first-load failure (Priority: P3)

If the remote source fails on first open of a store list, the user sees an error and can retry.

**Independent Test**: Unavailable catalog on open → error → retry after recovery → products.

**Acceptance Scenarios**:

1. **Given** the first page cannot be loaded, **When** the request fails, **Then** the screen shows an error message and a retry action.
2. **Given** an error is shown, **When** the user taps retry and the catalog is available, **Then** the first page loads as in User Story 3.

---

### Edge Cases

- No active delivery address: address-required state on product list; do not call Yandex with a hidden fallback coordinate.
- Network unavailable or timeout on first open: error + retry; no cached/offline catalog.
- Network failure while loading a later page: keep shown products; allow retry for more items.
- Empty first page with no further pages: empty state, not error.
- Empty category page while more categories remain: keep loading (skip empty pages) until products appear or catalog exhausted.
- Missing/broken image URL: placeholder; name and price remain.
- Missing/unreadable price: safe fallback label (e.g. price unavailable).
- Duplicate items across pages: do not crash; prefer stable list (dedupe by id).
- Very long product names: truncate/wrap without breaking layout.
- Rapid scroll: only one in-flight load-more; avoid duplicate appends of the same page.
- Leaving and re-entering a store list: fetch again (no local persistence for this POC).
- Switching stores: each store has its own list session; back to catalog home then into the other store.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Home MUST provide a clearly labeled control that navigates to Catalog home (store cards), not directly into a single hardcoded product list.
- **FR-002**: Catalog home MUST show store cards for exactly two places: Евроопт and Евроопт Супер (Yandex retail slugs `evroopt` and `evroopt_super`).
- **FR-003**: Tapping a store card MUST open a product list scoped to that store.
- **FR-004**: Product list requests MUST use the active delivery address latitude/longitude when an active address exists.
- **FR-005**: If there is no active delivery address, the product list MUST show an address-required state and MUST NOT fetch products with a silent hardcoded location.
- **FR-006**: Each product card MUST show product image (or placeholder), product name, and price.
- **FR-007**: On first open of a store list (with address present), the system MUST show a loading state until the first page succeeds, fails, or returns empty.
- **FR-008**: When the first page returns products, the system MUST present them in a vertically scrollable list.
- **FR-009**: When more products are available, scrolling near the end MUST request the next page for the same store + coordinates and append results.
- **FR-010**: While a subsequent page is loading, already visible products MUST remain and a “loading more” affordance MUST be shown.
- **FR-011**: When no further pages exist, the system MUST stop requesting additional pages.
- **FR-012**: If the first page fails, the system MUST show an error state with retry.
- **FR-013**: If a subsequent page fails, the system MUST keep loaded products and offer retry for more.
- **FR-014**: If the first page succeeds with zero products, the system MUST show an empty state.
- **FR-015**: The feature MUST NOT persist the product catalog locally for offline use in this POC.
- **FR-016**: The feature MUST NOT require pull-to-refresh in this POC.
- **FR-017**: The feature MUST NOT include product detail, search, categories/filters UI, cart, checkout, Yandex account sign-in, or dynamic discovery of arbitrary retail brands beyond the two fixed stores.
- **FR-018**: The catalog experience MUST be available on both Android and iOS.

### Key Entities

- **CatalogStoreCard**: A fixed retail place shown on catalog home (display name, place slug, optional image).
- **RetailPlaceSlug**: Identifier for Yandex Eda retail place (`evroopt` | `evroopt_super`).
- **CatalogProduct**: A catalog item in a store list (stable id, name, price label, optional image).
- **ProductListPage**: A discrete page of products (cursor + whether more pages may exist).
- **DeliveryLocation**: Active delivery coordinates used for catalog requests (from the addresses feature).
- **ProductListViewState**: Loading, content, empty, address-required, first-load error, load-more error.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: From Home, a user with an active address can open Catalog, pick a store, and see the first page of product cards in under 10 seconds on a typical home network when the remote catalog is available.
- **SC-002**: In a multi-page catalog, scrolling to the end loads additional products in under 5 seconds per page without replacing the visible list.
- **SC-003**: 100% of first-load failures in test runs show an explicit error and a working retry path.
- **SC-004**: 100% of product cards in successful loads show a name and a price (or price-unavailable fallback).
- **SC-005**: With network disabled after a successful first page, load-more keeps the first page visible and surfaces a recoverable failure.
- **SC-006**: The same flows are demonstrable on Android and iOS.
- **SC-007**: With no active address, opening a store never silently shows a hardcoded-location catalog; address-required UI is shown.
- **SC-008**: Opening Евроопт vs Евроопт Супер uses the corresponding place slug (lists are independently scoped).

## Assumptions

- Unofficial use of Yandex Eda Belarus consumer retail API is acceptable for this POC; production ToS/partnership is out of scope.
- Exact HTTP shapes remain planning concerns; product requirement is address-aware, per-store, page-based infinite scroll.
- Active delivery address comes from feature `002-delivery-addresses` (`DeliveryAddressRepository.observeActive()`); catalog does not re-implement address picking.
- Guest users only; no Yandex login.
- Store set is fixed to two Evroopt brands — not a live “all shops near me” discovery feed.
- No offline mode, no local catalog DB, no pull-to-refresh.
- Product detail, search, cart, ordering out of scope.
- Image load failures use placeholders and do not count as list load failures.
- Platforms: Android and iOS.
