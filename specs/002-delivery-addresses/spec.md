# Feature Specification: Delivery Addresses

**Feature Branch**: `002-delivery-addresses`

**Created**: 2026-12-01

**Status**: Draft

**Input**: User description: "delivery-addresses — экран выбора адреса доставки только по Беларуси (поиск с suggestions + карта, GPS при открытии); локальное сохранение без auth; поля city/street/house/building; max 10; один активный; удаление; ответы на open questions зафиксированы ниже"

## Clarifications

### Session 2026-12-01

- Q: Город, улица, дом и корпус на экране выбора адреса можно править вручную или они только заполняются из поиска/карты (до Save — только просмотр)? → A: Только просмотр; меняются лишь поиском/картой (вариант B)
- Q: После успешного Save куда должен попасть пользователь? → A: На Home screen; вход в фичу — кнопка с Home; на Home показывается «текущий адрес: [активный выбор]» (Home пока иначе пустой)
- Q: Если на Home уже есть сохранённые адреса, куда ведёт кнопка входа в фичу? → A: Открыть список/переключатель (оттуда — добавить или выбрать активный) (вариант A)
- Q: Когда GPS при открытии picker сработал, нужно ли сразу подставить адрес в поля или только карту и пин? → A: Только карта/пин; адрес — после поиска или нового tap/drag (вариант B)
- Q: После выбора другого активного адреса в списке куда переходить? → A: Сразу вернуться на Home (вариант A)

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Choose and save a delivery address (Priority: P1)

A guest user starts on a minimal Home screen, opens address selection from a button there, sees their current location when possible (otherwise a Belarus fallback centered on Minsk), picks an address via search suggestions or by tapping/dragging the map pin, and saves it when city, street, and house number are present. After Save they return to Home, where the active address is shown as the current delivery address.

**Why this priority**: Without a saved delivery address the app cannot take an order; this is the core value of the feature.

**Independent Test**: From Home with no saved addresses, open picker → GPS/fallback → select address → Save → land on Home showing «текущий адрес» with the saved values.

**Acceptance Scenarios**:

1. **Given** the app is open on Home with no saved addresses, **When** the user taps the address feature button, **Then** the saved-address list/switcher opens in an empty state with a primary action to open the address picker.
2. **Given** the app is open on Home with one or more saved addresses, **When** the user taps the address feature button, **Then** the saved-address list/switcher opens (not the picker directly).
3. **Given** location permission is granted and a fix is available, **When** the user opens the address picker, **Then** the map centers on the user’s approximate location and the pin reflects that point, without auto-filling city/street/house/building until the user searches or taps/drags the pin.
4. **Given** location is unavailable or denied, **When** the user opens the address picker, **Then** the map centers on Minsk (Belarus) and the user can still search or place the pin manually.
5. **Given** the user types in the search field, **When** matching Belarus addresses exist, **Then** a suggestion list appears and choosing one moves the pin/map to that address and fills city, street, house, and building when provided by the result.
6. **Given** the map is shown, **When** the user taps the map or drags the pin, **Then** the selected point updates and address fields are filled from that location when a Belarus address can be resolved.
7. **Given** city, street, and house are filled (building optional), **When** the user taps Save and fewer than 10 addresses exist, **Then** the address is stored locally, becomes the sole active address, and the user returns to Home.
8. **Given** Save just succeeded, **When** Home is shown, **Then** Home displays the current address line using the active address (e.g. city, street, house, and building if present).
9. **Given** city, street, or house is missing, **When** the user tries to Save, **Then** save is blocked and the user is told which required parts are missing; the user must pick another suggestion or move the pin (fields are not typed by hand).
10. **Given** the resolved or selected place is outside Belarus, **When** the user tries to use or save it, **Then** the address is rejected and the user is informed that only Belarus addresses are allowed.

---

### User Story 2 - Switch among saved addresses (Priority: P2)

A user who already has one or more saved addresses opens the address list/switcher, sees which address is active, and can make another saved address active.

**Why this priority**: Multi-address households and work/home switching are the next most common need after first save.

**Independent Test**: With two or more pre-seeded saved addresses, activate a non-active one and confirm exactly one remains active.

**Acceptance Scenarios**:

1. **Given** multiple saved addresses exist, **When** the user opens the switcher, **Then** all saved addresses are listed and the active one is clearly indicated.
2. **Given** an inactive saved address, **When** the user selects it as active, **Then** it becomes the only active address, the previously active address is no longer active, and the user returns to Home.
3. **Given** at least one saved address exists, **When** the user is on Home, **Then** Home shows that active address as the current delivery address.
4. **Given** the user is on Home with a current address shown, **When** they tap the address feature entry, **Then** the switcher opens so they can change the active address or add another (via picker) per other stories.

---

### User Story 3 - Delete a saved address (Priority: P3)

A user removes a saved address they no longer need. Active-address rules keep exactly one active address when any remain; if none remain, the user is guided back to the picker.

**Why this priority**: Cleanup is required for a usable multi-address list but is secondary to create and switch.

**Independent Test**: Delete active, inactive, and last-remaining addresses and verify active selection and empty-state CTA behavior.

**Acceptance Scenarios**:

1. **Given** an inactive saved address, **When** the user deletes it, **Then** it is removed and the current active address is unchanged.
2. **Given** an active address that is not the only saved address, **When** the user deletes it, **Then** the next address in the list becomes active; if there is no “next”, the first remaining address becomes active.
3. **Given** the only saved address is deleted, **When** deletion completes, **Then** there is no active address, Home no longer shows a current address (or shows empty/placeholder), and the UI shows a clear action that opens the address picker to add a new one.
4. **Given** the user is on the switcher, **When** they choose to add another address and fewer than 10 exist, **Then** they can open the picker and save an additional address (which becomes active).

---

### Edge Cases

- Location permission denied or GPS timeout: fall back to Minsk; search and map selection still work.
- GPS (or Minsk fallback) on open only moves camera/pin; address fields stay empty until search selection or an explicit tap/drag resolve.
- No network: previously saved addresses remain visible and switchable; search, map tiles, and location-to-address resolution show a recoverable error; Save of a newly resolved remote address is not possible until connectivity returns.
- Empty or very short search query: no suggestions (or a prompt to keep typing); no spurious errors.
- Search or pin resolution returns incomplete data (missing city/street/house): Save stays disabled until required fields are present via another search selection or pin move; users cannot type those fields manually.
- Attempt to save when 10 addresses already exist: Save blocked with a clear limit message; user may delete one first.
- Duplicate of an existing address (same city, street, house, and building): do not create a second row; treat as selecting/activating the existing address.
- Rapid pin moves / overlapping search requests: UI settles on the latest user intent without saving stale intermediate results.
- App restart: all saved addresses and the active flag persist on device.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Users MUST be able to open an address picker that shows a searchable text field and an interactive map together.
- **FR-020**: The app MUST provide a Home screen as the main entry; for this feature v1 Home MAY otherwise be empty aside from the address entry control and current-address display.
- **FR-021**: Home MUST include a control that navigates to the saved-address list/switcher (not directly to the picker).
- **FR-022**: After a successful Save from the picker, the user MUST return to Home.
- **FR-023**: When an active address exists, Home MUST show it as the current address (user-visible label such as «текущий адрес» plus the address text); when none exists, Home MUST not claim a current address.
- **FR-024**: From the saved-address list/switcher, users MUST be able to open the address picker to add an address (when under the 10-address limit).
- **FR-025**: When no saved addresses exist, the list/switcher MUST show an empty state whose primary action opens the address picker.
- **FR-002**: On picker open, the system MUST attempt to use the device’s current location to center the map and place the pin; if location cannot be used, the map MUST center on Minsk, Belarus. Initial GPS (or fallback) placement MUST NOT by itself fill address fields; city/street/house/building are filled only after the user selects a search suggestion or taps/drags the pin (which then resolves the point).
- **FR-003**: Users MUST be able to receive Belarus-only address suggestions while typing and select one to update the map pin and address fields.
- **FR-004**: Users MUST be able to select a point by tapping the map and by dragging the pin; the selection MUST update address fields when a Belarus address can be resolved.
- **FR-005**: The system MUST reject selection or save of addresses outside Belarus.
- **FR-006**: Users MUST be able to save an address only when city, street, and house are present; building/corpus MAY be empty.
- **FR-019**: On the address picker, city, street, house, and building MUST be display-only; users MUST change them only by selecting a search suggestion or by tapping/dragging the map pin (no manual typing into those fields in v1).
- **FR-007**: Saved addresses MUST be stored only on the local device (no account or cloud sync in this feature).
- **FR-008**: Each saved address MUST retain separately: city, street, house, optional building, geographic coordinates, and whether it is active.
- **FR-009**: Users MUST be able to keep at most 10 saved addresses.
- **FR-010**: At most one saved address MUST be active at any time; when at least one address exists after a successful save or switch, exactly one MUST be active.
- **FR-011**: A newly saved address MUST become the active address immediately.
- **FR-012**: Users MUST be able to view saved addresses and switch which one is active.
- **FR-026**: After the user selects a different active address in the list/switcher, the user MUST return to Home with the updated current address shown.
- **FR-013**: Users MUST be able to delete a saved address.
- **FR-014**: When the active address is deleted and others remain, the system MUST activate the next address in list order, or the first remaining address if there is no next.
- **FR-015**: When the last saved address is deleted, the system MUST show an empty state with a primary action that opens the address picker.
- **FR-016**: Users MUST NOT be able to edit an already saved address in place in v1 (delete and create a new one instead).
- **FR-017**: If the user attempts to save an address that duplicates an existing one (same city, street, house, and building), the system MUST NOT create another copy and MUST activate the existing match.
- **FR-018**: Map display and address lookup for this feature MUST rely on free/no-paid-map-provider constraints suitable for Belarus coverage (concrete providers chosen in planning).

### Key Entities

- **DeliveryAddress**: A user-saved delivery location with city, street, house, optional building, coordinates, active flag, and stable identity for list/delete/switch.
- **AddressDraft**: The in-progress picker selection (search text, suggestions, pin position, resolved field values) before Save; resolved city/street/house/building are display-only in the draft; not persisted as a saved address until Save succeeds.
- **ActiveAddressSelection**: The single currently chosen delivery address among saved ones (or empty when none exist).

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A first-time user can go from Home → picker → select and save a valid Belarus address (search or map) and see that address on Home in under 2 minutes on a typical home network.
- **SC-002**: At least 95% of successful save attempts in usability checks result in return to Home with the new address shown as current without a second manual switch.
- **SC-003**: With 2–10 saved addresses, switching the active address returns the user to Home with the updated current address in under 5 seconds and survives app restart.
- **SC-004**: 100% of attempted saves missing city, street, or house are blocked before storage.
- **SC-005**: 100% of attempted saves beyond 10 addresses are blocked with a user-visible reason.
- **SC-006**: After deleting the last address, 100% of observed sessions show a clear path back to the address picker without a stuck “active” address.
- **SC-007**: When location is denied, users can still complete save using search or map with Minsk as the starting map center.

## Assumptions

- Target platforms are Android and iOS for the Food App guest (unauthenticated) flow.
- Home is the shell entry screen for v1 of this feature; other Home content (catalog, cart, etc.) is out of scope here.
- Home’s address button always opens the list/switcher; the picker is reached from the switcher (including empty-state CTA).
- “Building” means optional building/corpus (`корпус`); apartment, entrance, floor, and courier notes are out of scope for v1.
- Address field values on the picker come only from search or map resolution in v1; manual free-text editing of city/street/house/building is out of scope.
- List order for “next” after deleting the active address is the visible saved-address list order (stable, deterministic).
- Duplicate matching is exact on normalized city + street + house + building (empty building equals empty building).
- Offline use of already saved addresses is required; creating new addresses from live search/map requires connectivity.
- Free map tiles and free address search/geocoding with Belarus filtering are acceptable product constraints; vendor selection is deferred to planning.
- No authentication, cloud backup, sharing addresses across devices, delivery zones, routing, or ETA in v1.
- Editing a saved address is out of scope; users delete and re-add.
- Default fallback map center without GPS is Minsk.
- Concrete map/geocoder products and local storage technology are planning concerns, not specification requirements beyond FR-007/FR-008/FR-018.
