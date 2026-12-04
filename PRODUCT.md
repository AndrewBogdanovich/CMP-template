# Food App — Product Context

## Users
People planning meals and shopping groceries in one mobile app (Android + iOS).

## Purpose
Browse local recipes, pick delivery addresses, and open retail product catalogs without leaving the app.

## Operating context
Phone-first, often one-handed, mixed lighting (kitchen / outdoors). Offline recipes; catalog needs network + address.

## Principles
1. Clarity over chrome density — titles live in AppBar, content is scannable.
2. Cool muted steel-blue + slate; never mint/green wash or orange accents.
3. Follow-system theme with explicit Light/Dark override in Settings.
4. Native toggles/checkboxes; custom look via tokens + Material 3 surfaces.
5. Empty / loading / error states are first-class, not afterthoughts.

## Accessibility
Readable contrast on AppBar and body; 48dp-ish touch targets on primary actions; don't rely on color alone for selected chips.
