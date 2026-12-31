# Enhanced interface

[Русский](README.ru.md) · [Player guide](../../README.md#interface) · [All guides](../README.md)

## Tabs and input

The table shows today’s Enhanced layout. For the [planned editions](../editions/README.md), Extended keeps this order. Classic goes directly from Shop to Blueprints and omits the Refinery action, prompts and Core Yield row. Both keep the same Status tabs.

| Screen | Left to right, with internal indices | Where to change it |
| --- | --- | --- |
| Hangar | Ship (0) → Shop (1) → Refinery (5) → Blueprints (2) | [HangarWindow](../../src/Main/HangarWindow.java) routes input through Refinery. [HangarList](../../src/Main/HangarList.java) draws the order in `HANGAR_TABS`. |
| Status | Status (0) → Medals (1) → Statistics (2) | [StatusPanel](../../src/Main/StatusPanel.java) handles input and draws the profile and statistics. [StatusWindow](../../src/Main/StatusWindow.java) defines the order and draws the medal list. |

Hangar indices 3 and 4 open equipment selection and ingredient delivery. Both hide the tab strip. Only Shop and ingredient delivery show trade columns. StatusWindow currently inherits HangarList and overrides `showsTradeColumns()` because index 1 means Medals there. When changing tabs, check both input and drawing. The number of tabs cannot identify the screen.

## Layout

- Both screens use `drawTabRow()`. Adjacent tabs have a one-pixel black gap between blue borders. The active tab keeps the striped background.
- In the Hangar, `listTop()` accounts for the tab strip and any column headings. Scrolling and drawing must use the same starting position. [TabbedWindow_](../../src/Main/TabbedWindow_.java) stores the last visible row offset in `displayedEntriesCount`, so 12 means 13 visible rows.
- `rowTop()` distributes a small height shortage across row gaps. A selected item must retain its full 37 × 15 highlight and at least two background pixels above the cargo border. Move the icon, highlight and text together.

## Checks

1. At 640 × 320, fill each list and scroll to its last item. Expect 13 rows in Ship and Blueprints and 12 in Shop. Count category headers as rows. Check the bottom gap, wraparound and return to the last item. Repeat at a shorter height to catch clipping.
2. Navigate both ways through Refinery. Enter and leave the two detail views. Verify that headers, selection and scrolling follow the current view.
3. Run the [Status UI checks](../../tests/README.md#medals). Check that Statistics updates playing time, that only Medals opens medal Info and that [Explorer](../medals/README.md) still shows station progress.
