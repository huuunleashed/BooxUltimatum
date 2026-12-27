[All guides](../README.md) · [Sleep screen](sleep.md) · [Reversible changes](system.md)

# Find out where the charge went

Start with **Battery → Today**. Check how much time the log covers before interpreting a warning. A new installation needs time to collect readings. The figures below are examples from one Note Air6 C.

<img src="../screenshots/battery.png" width="440" alt="Today shows the current level, an estimate and a chart with screen and power activity">

**Today** gives a verdict and the readings behind it. Use the arrows below the chart to step through events. The time-left estimate uses your recent routine and can change with it. It needs enough history to make an estimate.

## Did a change help?

1. In **History**, add a mark when you change a setting. Use a short description you’ll recognise later.
2. Choose a window such as **7 days**. **Compare battery drain** puts the last seven days beside the seven days before them.
3. Compare **In use** with **In use** and **Asleep** with **Asleep**. Look at the time recorded under each rate. Each needs at least an hour off the charger in that state.
4. Tap **Copy figures** if you want to keep the comparison. A difference alone can’t tell you which setting caused it. Check changes in apps, lighting and use.

<img src="../screenshots/battery-history.png" width="530" alt="History shows the previous and last seven days in adjacent columns with separate hourly rates for use and sleep">

## Look closer

<p align="center"><img src="../screenshots/battery-causes.png" width="340" alt="Causes separates the time and charge used in each state"> <img src="../screenshots/battery-health.png" width="340" alt="Health shows full charge, design capacity, learned capacity and condition"></p>

- **Causes** groups the charge used by state. The app breakdown attributes periods to the app in front. It cannot isolate all background work. Usage access helps identify the foreground app.
- **Health** shows what Android reports and the capacity BooxUltimatum learned from the charge counter. Either Android value may be missing. A full charge above design capacity can occur. These numbers alone don’t measure battery wear.
- **Charging protection** on the tested tablet stops charging at 80 %. BooxUltimatum cannot set a different limit.

## If the battery drops while the tablet sleeps

Read the finding on **Today**. A processor that stayed awake and a screen whose electronics stayed on are different observations. Note whether Android restarted unexpectedly. If the notification recommends restarting the tablet, a full restart also means starting [Shizuku](access.md) again if you use it.

**Refresh the sleep screen while asleep** is an optional precaution after a period without refreshes. It briefly wakes the tablet. Whether it prevents the reported fault is unconfirmed. The morning report can help you see what happened overnight.

The log records changes such as screen, charge level and power connection. Review [what a report includes](privacy.md) before sharing it.

[How the battery log works](../10-battery.md) · [Investigating a tablet that won’t rest](../11-not-resting.md)
