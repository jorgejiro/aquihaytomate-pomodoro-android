package com.jjrapps.aquihaytomate.domain.model

/**
 * Everything the user can configure. Defaults and bounds live in the companion object so that the
 * DataStore setters, the duration sheet and the tests all coerce against the same numbers.
 *
 * Durations are stored in minutes because that is the unit the user picks; the engine works in
 * milliseconds and converts through [durationMsFor].
 */
data class TimerSettings(
    val focusMinutes: Int = DEFAULT_FOCUS_MINUTES,
    val shortBreakMinutes: Int = DEFAULT_SHORT_BREAK_MINUTES,
    val longBreakMinutes: Int = DEFAULT_LONG_BREAK_MINUTES,
    val pomodorosPerCycle: Int = DEFAULT_POMODOROS_PER_CYCLE,
    /**
     * Chain straight into the break when a pomodoro ends. **Off by default** since 1.7: a fresh install
     * waits for the user at the end of every slot. Installs from before then that never touched the switch
     * keep it on — see `SettingsDataSource`.
     */
    val autoStartBreak: Boolean = false,
    /**
     * Chain straight into the next pomodoro when a break ends. Off by default, and a separate switch from
     * [autoStartBreak]: a break often runs long on purpose.
     */
    val autoStartFocus: Boolean = false,
    /** Sound when a pomodoro ends. The bell by default: bright and long enough to be heard. */
    val focusAlertSound: AlertSound = AlertSound.DEFAULT_FOCUS,
    /** Sound when a break ends. The bowl by default, so the two ends do not sound alike. */
    val breakAlertSound: AlertSound = AlertSound.DEFAULT_BREAK,
    /** How many times the pomodoro's sound plays back to back. See [alertRepeatsFor]. */
    val focusAlertRepeats: Int = DEFAULT_ALERT_REPEATS,
    /** Same for the break's sound, and independent on purpose. See [alertRepeatsFor]. */
    val breakAlertRepeats: Int = DEFAULT_ALERT_REPEATS,
    val vibrationSeconds: Int = DEFAULT_VIBRATION_SECONDS,
    /**
     * Vibration only, switched on in Settings: no sound at the end of a slot until Settings turns it off.
     * See [vibrationOnlyActive].
     */
    val vibrationOnly: Boolean = false,
    /**
     * Vibration only, switched on from the Timer screen. It lasts until the app is closed and opened again
     * from scratch: `MainActivity` clears it on a cold launch. Persisted rather than held in memory so a
     * slot that ends after Android has quietly killed the process in the background still honours it.
     */
    val vibrationOnlySession: Boolean = false,
    /** Whether a running pomodoro ticks like a clock. Off by default. See `TickPolicy`. */
    val tickEnabled: Boolean = false,
    val tickSound: TickSound = TickSound.DEFAULT,
    /** When the Timer screen holds the display awake. Plugged in by default; see [KeepScreenOnMode]. */
    val keepScreenOn: KeepScreenOnMode = KeepScreenOnMode.DEFAULT,
    val dailyGoal: Int = DEFAULT_DAILY_GOAL,
    val widgetBackground: WidgetBackground = WidgetBackground.DEFAULT,
    val language: AppLanguage = AppLanguage.DEFAULT,
    val liquidAnimationEnabled: Boolean = true,
    val onboardingDone: Boolean = false,
) {

    fun durationMinutesFor(type: SlotType): Int = when (type) {
        SlotType.FOCUS -> focusMinutes
        SlotType.SHORT_BREAK -> shortBreakMinutes
        SlotType.LONG_BREAK -> longBreakMinutes
    }

    fun durationMsFor(type: SlotType): Long = durationMinutesFor(type) * MINUTE_MS

    /**
     * The sound for the slot that has just **ended**, not the one coming up.
     *
     * Two sounds rather than one because the two moments say opposite things: a pomodoro ending is a
     * reward and a break ending is an order. With a single sound, whoever wants a gentle chime for the
     * pomodoro gets the same chime asking them to go back to work, which is exactly what nobody notices.
     *
     * Keyed on the slot that ended so `CompleteSlotUseCase` and anything else that alerts cannot
     * disagree, the same reason [autoStartsInto] exists.
     */
    fun alertSoundFor(finishedType: SlotType): AlertSound =
        if (finishedType.isBreak) breakAlertSound else focusAlertSound

    /**
     * How many times the alert sound plays back to back for the slot that has just **ended**.
     *
     * Twice by default. It goes up to ten because how many repeats it takes to be impossible to miss
     * depends on the sound, the room and the person — the same reason there are two of these and not one:
     * getting up from the desk and coming back to it are not equally easy to sleep through.
     *
     * Keyed on the slot that ended, exactly like [alertSoundFor], so the repeat count and the sound it
     * repeats cannot end up describing different moments.
     */
    fun alertRepeatsFor(finishedType: SlotType): Int =
        if (finishedType.isBreak) breakAlertRepeats else focusAlertRepeats

    /** Vibration disabled is expressed as zero seconds, not as a separate flag. */
    val vibrationEnabled: Boolean get() = vibrationSeconds > 0

    /** Whether the end of a slot vibrates without sound, from either of the two switches. */
    val vibrationOnlyActive: Boolean get() = vibrationOnly || vibrationOnlySession

    /**
     * The sound that actually plays when [finishedType] ends: the chosen one, or none in vibration-only
     * mode. [alertSoundFor] stays the user's choice, which is what Settings shows.
     */
    fun alertSoundToPlay(finishedType: SlotType): AlertSound =
        if (vibrationOnlyActive) AlertSound.SILENT else alertSoundFor(finishedType)

    /**
     * How long the end of a slot vibrates. In vibration-only mode the vibration is the whole alert, so
     * with vibration set to off it falls back to the default rather than ending the slot in silence.
     */
    val alertVibrationSeconds: Int
        get() = if (vibrationOnlyActive && !vibrationEnabled) DEFAULT_VIBRATION_SECONDS else vibrationSeconds

    /**
     * Whether the timer should start [nextType] by itself instead of waiting for the user.
     *
     * Two settings rather than one because the two directions are not the same decision: rolling into the
     * break the moment a pomodoro ends is what you want — the break is earned and its clock should already
     * be running while you get up. Rolling back into work is not, because a break often runs long on
     * purpose. Asked as one switch, whoever wants the first has to give up the second.
     *
     * Keyed on the slot coming up, and used by both `CompleteSlotUseCase` and `SkipSlotUseCase`, so
     * finishing a slot and skipping it cannot disagree.
     */
    fun autoStartsInto(nextType: SlotType): Boolean =
        if (nextType.isBreak) autoStartBreak else autoStartFocus

    companion object {
        const val MINUTE_MS = 60_000L

        const val DEFAULT_FOCUS_MINUTES = 25
        const val DEFAULT_SHORT_BREAK_MINUTES = 5
        const val DEFAULT_LONG_BREAK_MINUTES = 15
        const val DEFAULT_POMODOROS_PER_CYCLE = 4
        const val DEFAULT_VIBRATION_SECONDS = 5
        const val DEFAULT_DAILY_GOAL = 8

        /**
         * **Twice**, for both ends of the slot. A single play is easy to miss from the next room, and
         * chained without a gap two plays read as one longer alert rather than as two alerts — so the
         * default that gets noticed costs nothing in clarity. It was one play until 1.3.1, which is what
         * the app did before the setting existed; the onboarding now asks about it on its own page.
         */
        const val DEFAULT_ALERT_REPEATS = 2

        const val MIN_FOCUS_MINUTES = 1
        const val MAX_FOCUS_MINUTES = 180
        const val MIN_SHORT_BREAK_MINUTES = 1
        const val MAX_SHORT_BREAK_MINUTES = 60
        const val MIN_LONG_BREAK_MINUTES = 1
        const val MAX_LONG_BREAK_MINUTES = 120
        const val MIN_POMODOROS_PER_CYCLE = 2
        const val MAX_POMODOROS_PER_CYCLE = 12
        const val MIN_VIBRATION_SECONDS = 0
        const val MAX_VIBRATION_SECONDS = 30
        const val MIN_DAILY_GOAL = 1
        const val MAX_DAILY_GOAL = 24
        const val MIN_ALERT_REPEATS = 1
        const val MAX_ALERT_REPEATS = 10

        val FOCUS_MINUTES_RANGE = MIN_FOCUS_MINUTES..MAX_FOCUS_MINUTES
        val SHORT_BREAK_MINUTES_RANGE = MIN_SHORT_BREAK_MINUTES..MAX_SHORT_BREAK_MINUTES
        val LONG_BREAK_MINUTES_RANGE = MIN_LONG_BREAK_MINUTES..MAX_LONG_BREAK_MINUTES
        val POMODOROS_PER_CYCLE_RANGE = MIN_POMODOROS_PER_CYCLE..MAX_POMODOROS_PER_CYCLE
        val VIBRATION_SECONDS_RANGE = MIN_VIBRATION_SECONDS..MAX_VIBRATION_SECONDS
        val DAILY_GOAL_RANGE = MIN_DAILY_GOAL..MAX_DAILY_GOAL
        val ALERT_REPEATS_RANGE = MIN_ALERT_REPEATS..MAX_ALERT_REPEATS

        fun minutesRangeFor(type: SlotType): IntRange = when (type) {
            SlotType.FOCUS -> FOCUS_MINUTES_RANGE
            SlotType.SHORT_BREAK -> SHORT_BREAK_MINUTES_RANGE
            SlotType.LONG_BREAK -> LONG_BREAK_MINUTES_RANGE
        }
    }
}
