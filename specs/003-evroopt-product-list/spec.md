# Feature Specification: Evroopt Product List

**Feature Branch**: `003-evroopt-product-list`

**Created**: 2026-12-01

**Status**: Draft

**Input**: User description: "POC-экран каталога Евроопт: кнопка на Home → отдельный экран со списком товаров (фото, название, цена); данные из витрины Яндекс Еды для Евроопт (eda.yandex.by/retail/evroopt); infinite scroll с простой пагинацией; без pull-to-refresh, офлайна и кэша; Android + iOS"

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Open Evroopt catalog from Home (Priority: P1)

A guest user on the Home screen taps a dedicated button, opens a separate Evroopt product list screen, and sees a loading state followed by a scrollable list of product cards. Each card shows a product photo, name, and price from the Evroopt retail catalog published via Yandex Eda.

**Why this priority**: Without opening the screen and seeing the first page of products, the POC has no value.

**Independent Test**: From Home, tap the Evroopt catalog button → wait for content → verify at least one product card shows photo (or placeholder), name, and price.

**Acceptance Scenarios**:

1. **Given** the app is open on Home, **When** the user taps the Evroopt catalog button, **Then** a separate product list screen opens.
2. **Given** the product list screen just opened and a network request is in progress, **When** the user views the screen, **Then** a clear loading indicator is shown before results appear.
3. **Given** the first page of products loads successfully, **When** the list is shown, **Then** each visible card includes a product image area, a name, and a price.
4. **Given** a product has no usable image, **When** its card is shown, **Then** a placeholder appears in place of the photo and the name and price remain visible.
5. **Given** the first page returns no products, **When** loading finishes, **Then** an empty-state message is shown (not a blank screen).

---

### User Story 2 - Load more products while scrolling (Priority: P2)

A user browsing the Evroopt list scrolls toward the end of the currently loaded items and automatically receives the next page of products appended to the list, using the simplest pagination the remote catalog supports.

**Why this priority**: Infinite scroll is required for the POC to feel like a real catalog, but the feature still delivers value if only the first page (P1) works.

**Independent Test**: With a catalog that has more than one page, open the list, scroll to near the bottom, and confirm additional distinct products appear without leaving the screen.

**Acceptance Scenarios**:

1. **Given** more products are available beyond the first page, **When** the user scrolls near the end of the loaded list, **Then** the next page is requested and new product cards are appended.
2. **Given** a next-page request is in progress, **When** the user is at the bottom of the list, **Then** a lightweight loading indicator for “more items” is visible without replacing the already shown cards.
3. **Given** the last available page has been loaded, **When** the user scrolls to the end, **Then** no further pages are requested and the existing list remains intact.
4. **Given** a next-page request fails, **When** the error occurs, **Then** already loaded products stay visible and the user can retry loading more (for example via a retry control near the end of the list).

---

### User Story 3 - Recover from first-load failure (Priority: P3)

A user who opens the catalog when the remote source is unreachable or returns an error sees a clear failure message and can retry without restarting the app.

**Why this priority**: POC reliability for demos; secondary to successful browse and pagination.

**Independent Test**: Simulate unavailable catalog on open → see error → retry after recovery → see product cards.

**Acceptance Scenarios**:

1. **Given** the first page cannot be loaded, **When** the request fails, **Then** the screen shows an error message and a retry action (not an empty product list).
2. **Given** an error is shown, **When** the user taps retry and the catalog is available, **Then** the first page of products loads as in User Story 1.

---

### Edge Cases

- Network unavailable or timeout on first open: error + retry; no cached/offline catalog.
- Network failure while loading a later page: keep already shown products; allow retry for more items.
- Empty first page with no further pages: empty state, not error.
- Empty category page while more categories remain: keep loading (skip empty pages) until products appear or the catalog is exhausted — do not flash an empty list.
- Missing or broken product image URL: placeholder; card still shows name and price.
- Missing or unreadable price from the source: show a safe fallback label (for example that price is unavailable) without crashing the list.
- Duplicate items across pages from the remote source: do not crash; prefer showing a stable list (exact dedupe strategy is a planning detail if needed).
- Very long product names: remain readable (truncate or wrap without breaking card layout).
- Rapid scroll that would trigger multiple next-page loads: only one in-flight “load more” at a time; avoid duplicate appends of the same page.
- Leaving and re-entering the screen: list is fetched again from the remote source (no local persistence for this POC).

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Home MUST provide a clearly labeled control that navigates to a dedicated Evroopt product list screen.
- **FR-002**: The product list screen MUST display products from the Evroopt retail catalog available via Yandex Eda’s public Evroopt storefront experience (user-facing source: the Evroopt retail catalog on Yandex Eda).
- **FR-003**: Each product card MUST show product image (or placeholder), product name, and price.
- **FR-004**: On first open of the list screen, the system MUST show a loading state until the first page succeeds, fails, or returns empty.
- **FR-005**: When the first page returns products, the system MUST present them in a vertically scrollable list.
- **FR-006**: When more products are available, scrolling near the end of the loaded list MUST request the next page and append results (simple page-based infinite scroll).
- **FR-007**: While a subsequent page is loading, already visible products MUST remain on screen and a “loading more” affordance MUST be shown.
- **FR-008**: When no further pages exist, the system MUST stop requesting additional pages.
- **FR-009**: If the first page fails to load, the system MUST show an error state with a retry action.
- **FR-010**: If a subsequent page fails, the system MUST keep already loaded products visible and offer a way to retry loading more.
- **FR-011**: If the first page succeeds with zero products, the system MUST show an empty state.
- **FR-012**: The feature MUST NOT persist the product catalog locally for offline use in this POC (no “last successful list” cache requirement).
- **FR-013**: The feature MUST NOT require pull-to-refresh in this POC.
- **FR-014**: The feature MUST NOT include product detail, search, categories/filters, cart, checkout, or Yandex account sign-in in this POC.
- **FR-015**: The product list experience MUST be available on both Android and iOS.

### Key Entities

- **EvrooptProduct**: A catalog item shown in the list, with a stable identity when the source provides one, display name, display price, and optional image reference.
- **ProductListPage**: A discrete page of products returned by the remote catalog (page identity/cursor and whether more pages may exist).
- **ProductListViewState**: The user-visible aggregate of loading, content (accumulated products), empty, first-load error, and end-of-list / load-more error conditions.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: From Home, a user can open the Evroopt list and see the first page of product cards (name + price visible on each) in under 10 seconds on a typical home network when the remote catalog is available.
- **SC-002**: In a catalog with multiple pages, scrolling to the end loads additional products in under 5 seconds per page on a typical home network, without replacing the already visible list.
- **SC-003**: 100% of first-load failures in test runs show an explicit error and a working retry path (retry either succeeds with products/empty or shows error again).
- **SC-004**: 100% of product cards in successful loads show a name and a price (or the agreed price-unavailable fallback); no card is blank of both name and price.
- **SC-005**: With network disabled after a successful first page, attempting to load more keeps the first page visible and surfaces a recoverable load-more failure (no silent empty overwrite).
- **SC-006**: The same browse and pagination flows are demonstrable on both Android and iOS builds of the app.

## Assumptions

- This is a POC / internal demo: unofficial use of the Evroopt catalog exposed through Yandex Eda’s retail storefront is acceptable for v1; production partnership/ToS compliance is out of scope for this specification.
- Exact remote request shape, headers, and pagination tokens are planning/research concerns; the product requirement is page-based infinite scroll against that live catalog.
- Home may already contain other entry points (for example delivery address); the Evroopt button is an additional Home control and does not replace existing Home content.
- Guest (unauthenticated) users are the only audience for this POC.
- “Simplest pagination” means sequential next-page loading triggered by scroll proximity, not jump-to-page, prefetch of many pages, or complex cursors beyond what the source already exposes.
- No offline mode, no local catalog database, and no pull-to-refresh in this POC.
- Product detail navigation, search, categories, sorting, cart, and ordering are out of scope.
- Image loading failures are handled with placeholders; they do not count as list load failures.
- Price is shown as provided by the catalog for display; currency formatting follows whatever the source returns unless planning standardizes display.
- Platforms in scope: Android and iOS.
