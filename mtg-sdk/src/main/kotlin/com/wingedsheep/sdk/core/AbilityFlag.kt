package com.wingedsheep.sdk.core

import kotlinx.serialization.Serializable

/**
 * Non-keyword static ability flags.
 *
 * These are engine flags for abilities that are NOT true MTG keyword abilities
 * per the Comprehensive Rules (702.x), but instead represent static ability text
 * used as binary on/off flags by the engine.
 *
 * They are stored alongside keywords in the projected state's keyword set
 * (as strings) so the engine's hasKeyword() checks work uniformly.
 */
@Serializable
enum class AbilityFlag(val displayName: String) {
    /**
     * On a player: that player, not the attacking player, divides the combat damage of each blocked
     * creature attacking them among its blockers (Defensive Formation). Unlike a banding blocker
     * (CR 702.22j) it needs no particular blocker and covers every creature attacking that player. A
     * creature attacking a planeswalker they control or a battle they protect isn't attacking them,
     * so its controller still assigns.
     */
    DEFENDER_ASSIGNS_ATTACKER_DAMAGE("You assign the combat damage of creatures attacking you"),
    ADDITIONAL_VILLAINOUS_CHOICE("Opponents face each villainous choice an additional time"),
    ADDITIONAL_VOTE("While voting, you get an additional vote"),
    /**
     * Read only from a player: grant it to one with `Effects.GrantStaticAbility` (Illusion of Choice).
     * It does nothing on a permanent, unlike the other two voting flags.
     */
    CONTROL_VOTES("You choose how each player votes"),
    MAY_VOTE_AGAIN("While voting, you may vote an additional time"),
    ATTACKER_CHOOSES_BLOCKERS("The attacking player chooses how each creature blocks"),
    FULL_TEXT_OF_TOP_CREATURE("Has the full text of the top card of your graveyard if it is a creature card"),

    /** Intrinsic, removable prevention. Check the projected flag for each incoming damage event. */
    PREVENT_ALL_DAMAGE_TO_SELF("Prevent all damage that would be dealt to this permanent"),

    // ── Evasion flags ───────────────────────────────────────────
    MUST_ATTACK_WITH_OTHERS("If a creature you control attacks, this creature also attacks if able"),
    CANT_BE_BLOCKED("Can't be blocked"),
    CANT_BE_BLOCKED_BY_MORE_THAN_ONE("Can't be blocked by more than one creature"),

    // ── Untap restriction flags ─────────────────────────────────
    DOESNT_UNTAP("Doesn't untap during your untap step"),

    /**
     * "Can't become untapped." The stronger untap restriction (Blossombind, Kraken's
     * Eye of the Sea, …): unlike [DOESNT_UNTAP] — which only removes the permanent from
     * its controller's untap step (CR 502.3) — this blocks *every* source of untapping,
     * including explicit "untap target permanent" effects, provoke, and untap costs. It
     * is a continuous "can't" restriction, so it also subsumes the untap-step behavior.
     * Enforced universally in the shared untap atom (`untapOrConsumeStun`), which every
     * untap path routes through.
     */
    CANT_BECOME_UNTAPPED("Can't become untapped"),
    CANT_TAP_EXCEPT_TO_ATTACK("Can't become tapped except while being declared as an attacker"),

    /**
     * "Can't be the target of spells" — spells only, so abilities may still target this permanent.
     * That is what separates it from [com.wingedsheep.sdk.core.Keyword.SHROUD], which locks out
     * both. Read by `TargetValidator`, which is told whether the targeting object is a spell or an
     * ability via `TargetingSourceType`.
     *
     * For the conditional wording — Lurker's "can't be the target of spells **unless** it attacked
     * or blocked this turn" — grant this through a `ConditionalStaticAbility`, exactly as Goblin
     * Rock Sled gates `DOESNT_UNTAP`: the projector re-evaluates the gate continuously, so the
     * creature becomes targetable the moment it attacks or blocks.
     */
    CANT_BE_TARGETED_BY_SPELLS("Can't be the target of spells"),

    MAY_NOT_UNTAP("You may choose not to untap"),

    DRAW_FROM_BOTTOM("You draw cards from the bottom of your library"),
    CANT_BE_SACRIFICED_BY_OWN_TRIGGERS("Your triggered abilities can't cause you to sacrifice this"),
    CANT_BE_EXILED_BY_OWN_TRIGGERS("Your triggered abilities can't cause you to exile this"),

    /**
     * "If this would untap during its controller's untap step, remove a +1/+1
     * counter from it instead. If you do, untap it." (CR 614 replacement applied
     * during the untap step, CR 502.) Granted to a permanent (e.g. the creature
     * enchanted by Bewitching Leechcraft). During the untap step the engine tries
     * to remove a +1/+1 counter; the permanent untaps only if a counter was removed,
     * otherwise it stays tapped. Applies only to the natural untap step — explicit
     * "untap target permanent" effects are unaffected.
     */
    REMOVE_COUNTER_TO_UNTAP("If this would untap during your untap step, remove a +1/+1 counter from it instead; untap it only if you do"),

    // ── Counter restriction flags ───────────────────────────────
    CANT_RECEIVE_COUNTERS("Can't have counters put on it"),
    CANT_REMOVE_STUN_COUNTERS("Stun counters can't be removed from it"),

    /** Read in the departing zone. Retained counters are never placed again on the new object. */
    RETAIN_COUNTERS_EXCEPT_HAND_AND_LIBRARY("Counters remain on it as it moves to any zone other than a hand or library"),

    // ── Sacrifice restriction flags ─────────────────────────────
    CANT_BE_SACRIFICED("Can't be sacrificed"),

    /**
     * Can't be sacrificed to pay a cost of casting a spell or activating an ability, mana abilities
     * included — `CantBeSacrificed(scope = CASTING_AND_ACTIVATION_COSTS)` (Angel of Jubilation).
     * Read through the engine's `SacrificeCostLegality`, which every sacrifice-cost candidate pool,
     * validator and payment consults; sacrifices a resolving spell or ability performs ignore it.
     */
    CANT_BE_SACRIFICED_FOR_COSTS("Can't be sacrificed to cast spells or activate abilities"),

    // ── Cost-payment restriction flags ──────────────────────────
    /**
     * Can't be returned to its owner's hand to pay a beam me up cost (Marooned). Read by
     * `BeamMeUp.options` when it builds each offer's return pool; other return costs and bounce
     * effects ignore it.
     */
    CANT_BE_BEAMED_UP("Can't be beamed up"),

    // ── State-based action exemptions ───────────────────────────
    /**
     * "Planeswalkers you control aren't put into their owners' graveyards for having 0 loyalty"
     * (Sanctum Lurker). Exempts the permanent from the 0-loyalty state-based action (CR 704.5i),
     * which `PlaneswalkerLoyaltyCheck` skips for it. Only that one SBA — the planeswalker still dies
     * to destruction, sacrifice, or the legend rule, and a planeswalker that stops having the flag
     * while at 0 loyalty is put into the graveyard the next time state-based actions are checked.
     */
    SURVIVES_ZERO_LOYALTY("Isn't put into its owner's graveyard for having 0 loyalty"),

    /** Changes lethal-damage destruction only. Deathtouch and zero toughness have separate checks. */
    LETHAL_DAMAGE_FROM_SINGLE_SOURCE("Can't be destroyed by lethal damage unless a single source dealt it"),

    // ── Aura / control restriction flags ────────────────────────
    /**
     * Auras can't be put onto this permanent (CR 303.4). Enforced at Aura-cast target legality
     * in TargetValidator. Granted by effects like Guardian Beast.
     */
    CANT_BE_ENCHANTED("Can't be enchanted"),

    /** Equipment can't attach or stay attached. This doesn't restrict targeting by equip abilities. */
    CANT_BE_EQUIPPED("Can't be equipped"),

    /** A hand-zone permission to discard the card as a special action, even under activation locks. */
    MAY_DISCARD_SELF("You may discard this card any time you could cast an instant."),

    /** Prevents both direct and indirect phasing out (Spatial Binding). */
    CANT_PHASE_OUT("Can't phase out"),

    /**
     * Other players can't gain control of this permanent. Enforced in the control-change executors
     * (gain / exchange / by-most). Granted by effects like Guardian Beast.
     */
    CANT_GAIN_CONTROL("Can't be gained control of"),

    // ── Crew restriction flags ──────────────────────────────────
    /**
     * "This creature can't crew Vehicles" (Revoke Privileges, Bound in Gold, Intercessor's Arrest).
     * Crewing is tapping untapped creatures to pay a Vehicle's crew cost (CR 702.122a), so this
     * removes the creature from that cost's candidates: `CrewEnumerator` never offers it and
     * `CrewVehicleHandler` refuses a crew that names it. Crew only — saddling a Mount (CR 702.171)
     * is a different cost and stays open. Grant it to the Aura's host through the `GrantKeyword` static.
     */
    CANT_CREW("Can't crew Vehicles"),

    // ── Transform restriction flags ─────────────────────────────
    /**
     * "This permanent can't transform" (CR 701.27b — a permanent that can't transform simply
     * doesn't). Enforced in the single shared transform-in-place implementation
     * (`flipDfcInPlace`), so it blocks *every* cause: a `TransformEffect` one-shot, an
     * activated/triggered transform ability, and the daybound/nightbound day-change flips.
     * Granted to the enchanted creature by Bound by Moonsilver.
     */
    CANT_TRANSFORM("Can't transform"),

    // ── Designation restriction flags ───────────────────────────
    /**
     * "This creature can't become suspected" (CR 701.60 — Airtight Alibi). Enforced in the single
     * shared suspect implementation (`SuspectExecutor`), which is why suspect is **one** effect
     * rather than a composite of status + menace + can't-block: gating only the status half would
     * still land the menace and can't-block riders, leaving a creature that is not suspected but
     * carries suspect's downsides.
     *
     * Distinct from being un-suspected ([com.wingedsheep.sdk.scripting.effects.RemoveSuspectedEffect]):
     * this prevents the designation from ever attaching, so no "becomes suspected" trigger fires
     * either, where un-suspecting takes an existing designation away after the fact.
     */
    CANT_BECOME_SUSPECTED("Can't become suspected"),

    // ── Combat damage assignment flags ──────────────────────────
    ASSIGNS_COMBAT_DAMAGE_AS_TOUGHNESS("Assigns combat damage equal to its toughness rather than its power"),

    /**
     * "It assigns no combat damage this turn" — the Fallen Empires rider that trades a creature's
     * combat damage away for something else (Farrel's Zealot, Farrel's Mantle, Delif's Cone,
     * Delif's Cube).
     *
     * Distinct from preventing the damage: the creature assigns none at all, so nothing is dealt
     * for a prevention effect to see, no damage triggers fire, and lifelink/deathtouch have nothing
     * to attach to. Read at the single assignment chokepoint,
     * `CombatDamageUtils.getAssignedCombatDamage`, so it covers first strike, trample and the
     * ordered-blockers assignment alike. Grant it with a duration — the cards that print it all say
     * "this turn".
     */
    ASSIGNS_NO_COMBAT_DAMAGE("Assigns no combat damage this turn"),

    /**
     * "If this creature's power is negative, it assigns combat damage as though its power were
     * positive" (Loot, the Anomaly). A creature normally assigns combat damage equal to its power
     * and assigns none at all when that is 0 or less (CR 510.1a); with this flag a negative power
     * is read as its absolute value instead, so a -2/4 assigns 2. Only the amount *assigned* is
     * rewritten — the creature's power itself stays negative for every other purpose.
     *
     * Read at the single assignment chokepoint, `CombatDamageUtils.getAssignedCombatDamage`, so it
     * covers first strike, trample and ordered blockers alike. A projected flag, so "loses all
     * abilities" removes it.
     */
    ASSIGNS_COMBAT_DAMAGE_AS_ABSOLUTE_POWER("Assigns combat damage as though its power were positive"),

    // ── Summoning-sickness flags ────────────────────────────────
    /**
     * "You may activate abilities of this creature as though it had haste" — the
     * Thousand-Year Elixir / Shang-Chi, Master of Kung Fu permission.
     *
     * CR 302.6 gates two separate things on the same condition: a creature can't activate an
     * activated ability whose cost includes `{T}` or `{Q}`, *and* a creature can't attack. Haste
     * (CR 702.10b/c) lifts both. This flag lifts **only the ability half** — a creature carrying it
     * still can't attack the turn it arrives, which is exactly what "as though those creatures had
     * haste" (limited to activating abilities) means.
     *
     * So it is deliberately *not* [Keyword.HASTE]: grant it with
     * `GrantKeyword(AbilityFlag.MAY_ACTIVATE_ABILITIES_AS_THOUGH_HASTY, <filter>)` and the layer
     * system carries it like any other granted keyword. It is read only by
     * `SummoningSicknessRules` (the shared `{T}`/`{Q}` gate); `AttackRestrictionRules` keeps its own
     * plain haste check, so the attack half is structurally unaffected.
     */
    MAY_ACTIVATE_ABILITIES_AS_THOUGH_HASTY("You may activate its abilities as though it had haste"),
    /** An additional opening-hand option, independent of the number of mulligans already taken. */
    EXILE_HAND_BEFORE_MULLIGAN("You may exile your hand and draw that many cards before choosing whether to mulligan")
}
