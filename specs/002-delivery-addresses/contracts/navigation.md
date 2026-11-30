# Contract: Navigation (Delivery Addresses)

## Routes

| Route id | Screen | Module |
|----------|--------|--------|
| `home` | HomeScreen | `:feature:home` |
| `addressList` | AddressListScreen | `:feature:addresses` |
| `addressPicker` | AddressPickerScreen | `:feature:addresses` |

Start destination: `home`.

## Transitions

| From | Trigger | To | Stack behavior |
|------|---------|-----|----------------|
| Home | Tap address entry control | `addressList` | push |
| AddressList | Empty CTA / Add (if count &lt; 10) | `addressPicker` | push |
| AddressPicker | Successful Save | `home` | popUpTo `home` inclusive=false (clear list+picker) |
| AddressPicker | System/back without save | previous (`addressList`) | pop |
| AddressList | Select different active address | `home` | popUpTo `home` |
| AddressList | Back | `home` | pop |
| AddressList | After delete last | stay on list (empty state) | — |

## Home display contract

- If `observeActive()` emits address → show «текущий адрес: {formatted}»
- If none → do not show a fake address (placeholder OK, e.g. «Адрес не выбран»)
- Home otherwise empty for this feature v1 aside from entry control + current line

## Labels / side effects (Stores → Nav)

Prefer Store `Label` / one-shot events:

| Label | Nav action |
|-------|------------|
| `OpenAddressList` | navigate `addressList` |
| `OpenAddressPicker` | navigate `addressPicker` |
| `NavigateHome` | popUpTo `home` |
| `ShowError(message)` | snackbar / inline (no nav) |
