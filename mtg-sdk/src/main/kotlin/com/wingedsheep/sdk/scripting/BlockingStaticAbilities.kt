package com.wingedsheep.sdk.scripting

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.util.pluralNounPhrase
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * This creature can't be blocked.
 * Used for cards with unconditional unblockability or conditional via ConditionalStaticAbility.
 *
 * **Spell the `filter` on an Aura or an Equipment.** Every ability in this file defaults `filter` to
 * [GroupFilter.source], while [com.wingedsheep.sdk.scripting.GrantKeyword] and
 * [com.wingedsheep.sdk.scripting.ModifyStats] — the statics an attachment is otherwise made of —
 * default to [GroupFilter.attachedCreature]. Two neighbouring families with opposite defaults for the
 * same omitted field, so a card that omits it here reads as a restriction on the *Aura*, which never
 * blocks or is blocked: the ability is silently inert and the board looks right. Argentum Assay's
 * combat-restriction band found Air Bladder that way, and the card-level
 * `flags(AbilityFlag.CANT_BE_BLOCKED)` shortcut had put the same no-op on Cloak of Mists, Whispersilk
 * Cloak and My Precious. The unconditional form on a *creature* is the flag; on an attachment it is
 * this type with `GroupFilter.attachedCreature()`, and there is no flag that can say it.
 */
@SerialName("CantBeBlocked")
@Serializable
data class CantBeBlocked(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "This creature can't be blocked."

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can't be blocked by creatures matching the filter.
 * Unified type replacing CantBeBlockedByColor, CantBeBlockedByPower,
 * CantBeBlockedByPowerOrLess, and CantBeBlockedBySubtype.
 *
 * Examples:
 * - Can't be blocked by Walls: `CantBeBlockedBy(GameObjectFilter.Creature.withSubtype("Wall"))`
 * - Can't be blocked by creatures with power 2+: `CantBeBlockedBy(GameObjectFilter.Creature.powerAtLeast(2))`
 * - Can't be blocked by black/red creatures: `CantBeBlockedBy(GameObjectFilter.Creature.withAnyColor(BLACK, RED))`
 *
 * @property blockerFilter Filter describing which creatures cannot block this creature
 * @property filter What this ability applies to
 */
@SerialName("CantBeBlockedBy")
@Serializable
data class CantBeBlockedBy(
    val blockerFilter: GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked by ${blockerFilter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newBlockerFilter = blockerFilter.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newBlockerFilter === blockerFilter && newFilter === filter) this
        else copy(blockerFilter = newBlockerFilter, filter = newFilter)
    }
}

/**
 * This creature can't be blocked except by creatures matching the filter.
 * Unified type replacing CantBeBlockedExceptByKeyword.
 *
 * Examples:
 * - Can't be blocked except by flyers: `CantBeBlockedExceptBy(GameObjectFilter.Creature.withKeyword(FLYING))`
 *
 * @property blockerFilter Filter describing which creatures CAN block this creature
 * @property filter What this ability applies to
 */
@SerialName("CantBeBlockedExceptBy")
@Serializable
data class CantBeBlockedExceptBy(
    val blockerFilter: GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked except by ${blockerFilter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newBlockerFilter = blockerFilter.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newBlockerFilter === blockerFilter && newFilter === filter) this
        else copy(blockerFilter = newBlockerFilter, filter = newFilter)
    }
}

/**
 * This creature can't be blocked except by [minBlockers] or more creatures — a generalization of
 * menace (which is the [minBlockers] = 2 case). It may still be left unblocked; the restriction only
 * applies once at least one creature blocks it. Enforced at block declaration, like menace.
 *
 * Example: Troll of Khazad-dûm — `CantBeBlockedByFewerThan(3)` ("can't be blocked except by three or
 * more creatures").
 *
 * @property minBlockers The minimum number of creatures required to block (if blocked at all).
 * @property filter What this ability applies to (default: the source creature).
 */
@SerialName("CantBeBlockedByFewerThan")
@Serializable
data class CantBeBlockedByFewerThan(
    val minBlockers: Int,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked except by $minBlockers or more creatures"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can't be blocked unless **every** creature the defending player controls blocks
 * it (Tromokratis). Like [CantBeBlockedByFewerThan] it may be left unblocked and is enforced over
 * the whole block declaration: once anything blocks it, each creature the defending player controls
 * — tapped or otherwise unable to block included — must be among its blockers, so a single creature
 * that can't or doesn't block it makes it unblockable.
 *
 * @property filter What this ability applies to (default: the source creature).
 */
@SerialName("CantBeBlockedUnlessAllDefendersBlock")
@Serializable
data class CantBeBlockedUnlessAllDefendersBlock(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked unless all creatures defending player controls block it"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can only block creatures matching a filter.
 * Generalized "can block only X creatures" — used for the Spirit token from Realm of Koh
 * ("can't block or be blocked by non-Spirit creatures") and any analogous restriction.
 *
 * Examples:
 * - Spirits only: `CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.withSubtype("Spirit"))`
 * - Power 3 or less: `CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.powerAtMost(3))`
 *
 * Applied via projected state, so it works on tokens as well as registered cards.
 *
 * @property blockerFilter Filter describing which creatures this creature is allowed to block
 * @property filter The group of creatures this restriction applies to (default: source)
 */
@SerialName("CanOnlyBlockCreaturesWith")
@Serializable
data class CanOnlyBlockCreaturesWith(
    val blockerFilter: GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can block only ${blockerFilter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newBlockerFilter = blockerFilter.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newBlockerFilter === blockerFilter && newFilter === filter) this
        else copy(blockerFilter = newBlockerFilter, filter = newFilter)
    }
}

/**
 * What a [CanBlockAsThough] permission pretends, for one blocker/attacker pair, when blocks are
 * checked: that the blocker has a keyword it lacks ([BlockerHas]), or that the attacker lacks a
 * keyword it has ([AttackerLacks]). For shadow the two are not interchangeable — Heartwood Dryad's "can block
 * creatures with shadow as though it had shadow" and Aetherflame Wall's "can block creatures with
 * shadow as though they didn't have shadow" differ when the blocker itself has shadow: the Dryad
 * still blocks shadow creatures, the Wall then blocks nothing (Aetherflame Wall's ruling).
 *
 * Only the keywords a blocking rule consults are accepted, so a permission is never silently inert:
 * [BlockerHas] takes reach (CR 702.17b) or shadow (CR 702.28b); [AttackerLacks] takes shadow or any
 * landwalk ([Keyword.LANDWALK], CR 702.14c).
 */
@Serializable
sealed interface BlockingAssumption {
    /** "… as though it had [keyword]" — the blocker counts as having [keyword] against these attackers. */
    @SerialName("BlockerHas")
    @Serializable
    data class BlockerHas(val keyword: Keyword) : BlockingAssumption {
        init {
            require(keyword in SUPPORTED) { "BlockerHas supports ${SUPPORTED.joinToString()}, not $keyword" }
        }

        companion object {
            val SUPPORTED = setOf(Keyword.REACH, Keyword.SHADOW)
        }
    }

    /**
     * "… as though they didn't have [keywords]" — these attackers count as lacking [keywords] against the
     * blocker. One keyword has its own constructor; "landwalk abilities" is the whole family,
     * `AttackerLacks(Keyword.LANDWALK)`, which also covers a landwalk with no keyword of its own
     * ([CantBeBlockedIfDefenderControls] with `landwalk = true`, Zombie Musher's snow landwalk).
     */
    @SerialName("AttackerLacks")
    @Serializable
    data class AttackerLacks(val keywords: Set<Keyword>) : BlockingAssumption {
        constructor(keyword: Keyword) : this(setOf(keyword))

        init {
            require(keywords.isNotEmpty() && SUPPORTED.containsAll(keywords)) {
                "AttackerLacks supports ${SUPPORTED.joinToString()}, not $keywords"
            }
        }

        companion object {
            val SUPPORTED = Keyword.LANDWALK + Keyword.SHADOW
        }
    }
}

/**
 * Creatures matching [filter] can block attackers matching [attackers] as though [assumption] held —
 * a block permission scoped by the *attacker*:
 * - "This creature can block Dragons as though it had reach" (Dragon Hunter):
 *   `CanBlockAsThough(GameObjectFilter.Creature.withSubtype("Dragon"), BlockingAssumption.BlockerHas(Keyword.REACH))`.
 * - "This creature can block creatures with shadow as though they didn't have shadow" (Aetherflame
 *   Wall): `CanBlockAsThough(GameObjectFilter.Creature.withKeyword(Keyword.SHADOW), BlockingAssumption.AttackerLacks(Keyword.SHADOW))`.
 * - "… as though it had shadow" (Heartwood Dryad): the same with `BlockerHas(Keyword.SHADOW)`.
 * - "… can block creatures with landwalk abilities as though they didn't have those abilities" (Street
 *   Savvy): `CanBlockAsThough(GameObjectFilter.Creature, BlockingAssumption.AttackerLacks(Keyword.LANDWALK), GroupFilter.attachedCreature())`.
 *   Only an attacker with a landwalk is affected, so the attacker filter stays at all creatures. This is
 *   the blocker's permission; [SuppressLandwalkForGroup] lets *every* creature block the walker.
 *
 * Not [GrantKeyword] (which changes the creature for every attacker and for "creatures with reach")
 * and not [CanOnlyBlockCreaturesWith] (a restriction on the blocker, the opposite polarity). It answers
 * exactly the keyword question of the blocking rule that keyword drives — flying/reach (CR 702.9b
 * / 702.17b), shadow (CR 702.28b), landwalk (CR 702.14c) — and nothing else: no creature gains or loses the keyword, a reach
 * assumption doesn't satisfy "can't be blocked except by creatures with flying" (Treetop Rangers'
 * ruling), and every other blocking restriction still applies.
 *
 * Read at block declaration through `CombatStaticScan` by `BlockAsThough` (the engine's `FlyingRule`,
 * `ShadowRule` and landwalk rules, and the AI's `CombatMath`), never through projection. [attackers] is matched with
 * the holder as predicate source, so `youControl()` means the holder's controller; [filter] picks the
 * covered blockers (default: this creature — spell it `GroupFilter.attachedCreature()` on an Aura).
 */
@SerialName("CanBlockAsThough")
@Serializable
data class CanBlockAsThough(
    val attackers: GameObjectFilter,
    val assumption: BlockingAssumption,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = run {
        // One blocker ("this creature", "enchanted creature") reads "it had"; a group reads "they had".
        val single = filter.scope is Scope.Self || filter.scope is Scope.AttachedTo
        val asThough = when (assumption) {
            is BlockingAssumption.BlockerHas ->
                "as though ${if (single) "it" else "they"} had ${assumption.keyword.displayName.lowercase()}"
            is BlockingAssumption.AttackerLacks -> "as though they didn't have ${describeIgnoredKeywords(assumption.keywords)}"
        }
        val who = when (filter.scope) {
            is Scope.Self -> "can block"
            is Scope.AttachedTo -> "${filter.description.replaceFirstChar { it.uppercase() }} can block"
            else -> "${pluralNounPhrase(filter.description).replaceFirstChar { it.uppercase() }} can block"
        }
        "$who ${pluralNounPhrase(attackers.description)} $asThough"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newAttackers = attackers.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        val newAssumption = when (assumption) {
            is BlockingAssumption.BlockerHas -> assumption
            is BlockingAssumption.AttackerLacks -> assumption.copy(keywords = rewriteLandwalks(assumption.keywords, replacer))
        }
        return if (newAttackers !== attackers || newFilter !== filter || newAssumption != assumption) {
            copy(attackers = newAttackers, assumption = newAssumption, filter = newFilter)
        } else this
    }
}

/** "landwalk abilities" for the whole family, otherwise the keywords by name. */
private fun describeIgnoredKeywords(keywords: Set<Keyword>): String =
    if (keywords == Keyword.LANDWALK) "landwalk abilities" else keywords.joinToString(" or ") { it.displayName.lowercase() }

/**
 * [keywords] after a text change (Magical Hack): a basic landwalk names a land type, so it is rewritten
 * the way the keyword itself is. The whole family is printed as "landwalk abilities", which names no
 * land type, so it stays whole (CR 612.2).
 */
private fun rewriteLandwalks(keywords: Set<Keyword>, replacer: TextReplacer): Set<Keyword> {
    if (keywords.containsAll(Keyword.LANDWALK)) return keywords
    return keywords.mapTo(LinkedHashSet()) { walk ->
        val landType = Subtype.ALL_BASIC_LAND_TYPES.firstOrNull { "${it.uppercase()}WALK" == walk.name }
            ?: return@mapTo walk
        Keyword.entries.firstOrNull { it.name == "${replacer.replaceCreatureType(landType).uppercase()}WALK" } ?: walk
    }
}

/**
 * This creature can't block creatures with power greater than this creature's power.
 * Used for cards like Spitfire Handler.
 *
 * The comparison uses projected power (accounts for buffs/debuffs).
 *
 * @property filter What this ability applies to (typically SourceCreature)
 */
@SerialName("CantBlockCreaturesWithGreaterPower")
@Serializable
data class CantBlockCreaturesWithGreaterPower(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't block creatures with power greater than this creature's power"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Creatures with power less than this permanent's power can't block the creatures [filter] covers.
 * Self-scoped (the default) it is Formation Breaker's "can't be blocked by creatures with power less
 * than this creature's power"; group-scoped it is Champion of Lambholt's "creatures with power less
 * than this creature's power can't block creatures you control". The threshold is always the
 * *source's* power — for the self form the source is the attacker. The attacker-side dual of
 * [CantBlockCreaturesWithGreaterPower].
 *
 * The comparison uses projected power for both the source and each potential blocker, so it
 * accounts for buffs/debuffs that change power.
 *
 * @property filter What this ability applies to ([GroupFilter.source] or a battlefield group)
 */
@SerialName("CantBeBlockedByCreaturesWithLessPower")
@Serializable
data class CantBeBlockedByCreaturesWithLessPower(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String =
        if (filter.scope is com.wingedsheep.sdk.scripting.filters.unified.Scope.Self) {
            "can't be blocked by creatures with power less than this creature's power"
        } else {
            "creatures with power less than this creature's power can't block ${filter.description}"
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can't be blocked by more than N creatures.
 * Used for Charging Rhino: "can't be blocked by more than one creature."
 *
 * @property maxBlockers The maximum number of creatures that can block this creature
 * @property filter What this ability applies to
 */
@SerialName("CantBeBlockedByMoreThan")
@Serializable
data class CantBeBlockedByMoreThan(
    val maxBlockers: Int,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked by more than ${
        if (maxBlockers == 1) "one creature" else "$maxBlockers creatures"
    }"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * Creatures matching [filter] can't be blocked while every stat in [properties] is at most
 * [maxValue] — the "small creatures slip through" evasion, in both the scopes it is printed in:
 *
 * - **Tetsuko Umezawa, Fugitive** — "Creatures you control with power or toughness 1 or less can't
 *   be blocked": `CantBeBlockedWhilePropertyAtMost(1)`, the defaults.
 * - **Stature, Size Shifter** — "Stature can't be blocked if her power is 1 or less":
 *   `CantBeBlockedWhilePropertyAtMost(1, setOf(EntityNumericProperty.Power), GroupFilter.source())`.
 *
 * **Do not spell this as `ConditionalStaticAbility(CantBeBlocked(), <power comparison>)`** — it
 * silently never switches off. A `CantBeBlocked` grant is a Layer 6 ability modification, but power
 * is settled in Layer 7; at the moment the Layer 6 effect is applied the projection has no power for
 * the permanent yet and the condition falls back to its *printed* P/T, so the gate answers "yes"
 * forever however big the creature gets. This ability is instead resolved in a post-layer pass in
 * `StateProjector` that runs after every P/T layer, so it reads final projected stats and is re-asked
 * on each projection — the evasion comes back if the creature shrinks again.
 *
 * @property maxValue The highest value at which the evasion still applies
 * @property properties Which stats to test; the evasion applies when *any* of them is at most
 *   [maxValue] ("power **or** toughness"). Only [EntityNumericProperty.Power] and
 *   [EntityNumericProperty.Toughness] are meaningful — no other property is settled in the layers.
 * @property filter Whose creatures it applies to. Defaults to the ability's controller's creatures
 *   (a lord); use [GroupFilter.source] for a creature that only grants it to itself, or
 *   [GroupFilter.attachedCreature] for an Equipment (Thieves' Tools). [description] renders those
 *   three printed shapes; another filter would need a wording branch here.
 */
@SerialName("CantBeBlockedWhilePropertyAtMost")
@Serializable
data class CantBeBlockedWhilePropertyAtMost(
    val maxValue: Int,
    val properties: Set<EntityNumericProperty> =
        setOf(EntityNumericProperty.Power, EntityNumericProperty.Toughness),
    val filter: GroupFilter = GroupFilter.AllCreaturesYouControl
) : StaticAbility {
    /** "power", "toughness", or "power or toughness" — always in that printed order. */
    val propertyDescription: String
        get() = listOfNotNull(
            EntityNumericProperty.Power.description.takeIf { EntityNumericProperty.Power in properties },
            EntityNumericProperty.Toughness.description.takeIf { EntityNumericProperty.Toughness in properties }
        ).joinToString(" or ")

    override val description: String =
        when (filter.scope) {
            is Scope.Self -> "This creature can't be blocked if its $propertyDescription is $maxValue or less"
            is Scope.AttachedTo ->
                "Equipped creature can't be blocked as long as its $propertyDescription is $maxValue or less"
            else -> "Creatures you control with $propertyDescription $maxValue or less can't be blocked"
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can't be blocked if its controller has cast a spell matching
 * the given filter this turn. Used for Relic Runner: "can't be blocked if you've
 * cast a historic spell this turn."
 *
 * The engine tracks spell records per player per turn in
 * `GameState.spellsCastThisTurnByPlayer`. The block evasion rule evaluates the filter
 * against those records.
 *
 * @property spellFilter The filter that cast spells must match to grant unblockability
 * @property filter What this ability applies to
 */
@SerialName("CantBeBlockedIfCastSpellType")
@Serializable
data class CantBeBlockedIfCastSpellType(
    val spellFilter: GameObjectFilter,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked if you've cast a ${spellFilter.description} spell this turn"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newSpellFilter = spellFilter.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newSpellFilter === spellFilter && newFilter === filter) this
        else copy(spellFilter = newSpellFilter, filter = newFilter)
    }
}

/**
 * This creature can block any number of creatures.
 * Used for Ironfist Crusher and similar cards.
 *
 * @property filter What this ability applies to
 */
@SerialName("CanBlockAnyNumber")
@Serializable
data class CanBlockAnyNumber(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can block any number of creatures"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility =
        copy(filter = filter.applyTextReplacement(replacer))
}

/** Each attacking creature creates a separate blocking requirement for matching blockers. */
@SerialName("MustBlockEachAttacker")
@Serializable
data class MustBlockEachAttacker(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "blocks each attacking creature if able"
    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility =
        copy(filter = filter.applyTextReplacement(replacer))
}

/**
 * Grants "can block an additional N creatures" to a group of creatures.
 * Used for Brave the Sands and similar cards.
 * Cumulative: multiple instances stack (e.g., two Brave the Sands = block 3 creatures).
 *
 * @property count Number of additional creatures that can be blocked (default 1)
 * @property filter The group of creatures that gain the ability
 */
@SerialName("CanBlockAdditionalForCreatureGroup")
@Serializable
data class CanBlockAdditionalForCreatureGroup(
    val count: Int = 1,
    val filter: GroupFilter,
    /**
     * When set, replaces [count] with a value the engine re-reads on every projection, so the
     * extra blocks track the game state — "can block an additional creature each combat for each
     * Equipment attached to this creature" (Kemba's Legion) is
     * `dynamicCount = DynamicAmounts.equipmentAttachedToSelf()`. When set, [count] is ignored;
     * null uses the fixed [count].
     */
    val dynamicCount: DynamicAmount? = null
) : StaticAbility {
    override val description: String = if (dynamicCount != null) {
        "${filter.description} can block an additional X creatures each combat, where X is ${dynamicCount.description}"
    } else {
        "${filter.description} can block an additional $count creature${if (count > 1) "s" else ""} each combat"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newDynamicCount = dynamicCount?.applyTextReplacement(replacer)
        return if (newFilter === filter && newDynamicCount === dynamicCount) this
        else copy(filter = newFilter, dynamicCount = newDynamicCount)
    }
}

/**
 * This creature can't be blocked unless defending player controls N or more
 * creatures that share a creature type.
 * Used for Graxiplon: "can't be blocked unless defending player controls
 * three or more creatures that share a creature type."
 *
 * @property minSharedCount The minimum number of creatures sharing a type required to allow blocking
 * @property filter What this ability applies to
 */
@SerialName("CantBeBlockedUnlessDefenderSharesCreatureType")
@Serializable
data class CantBeBlockedUnlessDefenderSharesCreatureType(
    val minSharedCount: Int,
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String = "can't be blocked unless defending player controls $minSharedCount or more creatures that share a creature type"

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter === filter) this else copy(filter = newFilter)
    }
}

/**
 * This creature can't be blocked as long as the **defending player** controls at least
 * [minCount] permanents matching [permanentFilter] — the landwalk shape generalized past land
 * types. Neurok Spy: "can't be blocked as long as defending player controls an artifact."
 *
 * Defender-relative, not "any opponent": the count is taken against the player (or the controller
 * of the planeswalker/battle) this creature is attacking, so in a multiplayer pod attacking a
 * player with no artifact leaves the Spy blockable even while another opponent has ten.
 * `Conditions.OpponentControls(...)` is the existential mirror and is *not* a substitute here.
 *
 * The basic landwalk keywords ([com.wingedsheep.sdk.core.Keyword.FORESTWALK] and friends) keep
 * their own keyword-driven fast path in the engine rather than desugaring to this; use this type
 * for the non-land members of the family.
 *
 * @property permanentFilter What the defending player must control for the evasion to switch on.
 * @property minCount How many matching permanents the defending player needs (default 1, "an X").
 * @property filter What this ability applies to (default: the source creature).
 */
@SerialName("CantBeBlockedIfDefenderControls")
@Serializable
data class CantBeBlockedIfDefenderControls(
    val permanentFilter: GameObjectFilter,
    val minCount: Int = 1,
    val filter: GroupFilter = GroupFilter.source(),
    /** A chosen land subtype, including types without a dedicated keyword such as Gate. */
    val landwalk: Boolean = false
) : StaticAbility {
    override val description: String = if (minCount == 1) {
        "can't be blocked as long as defending player controls ${permanentFilter.description}"
    } else {
        "can't be blocked as long as defending player controls $minCount or more ${permanentFilter.description}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newPermanentFilter = permanentFilter.applyTextReplacement(replacer)
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newPermanentFilter === permanentFilter && newFilter === filter) this
        else copy(permanentFilter = newPermanentFilter, filter = newFilter)
    }
}

/**
 * Creatures matching [filter] can block as though they were untapped — lifting the "untapped
 * creature" requirement of CR 509.1a for them and nothing else.
 *
 *  - Battlefield scope — "Tapped creatures you control can block as though they were untapped."
 *    (Masako the Humorless): `CanBlockAsThoughUntapped(GroupFilter.AllCreaturesYouControl)`. The
 *    group filter is matched against the would-be blocker with the permanent carrying this ability
 *    as predicate source, so `youControl()` means that permanent's controller.
 *  - Self scope (the default) — "This creature can block as though it were untapped."
 *
 * Per Masako's ruling it lets a tapped creature block only if it could otherwise block: every other
 * restriction (can't block, flying/reach evasion, menace…) still applies. Blocking doesn't untap the
 * creature, and a tapped blocker deals and receives combat damage normally.
 *
 * Read at block declaration by `TappedBlockBypass`, never through projection — it's a rule
 * modification, not a characteristic. Because it makes a tapped creature *able* to block, a block
 * requirement (Lure, provoke) applies to it too (CR 509.1c).
 */
@SerialName("CanBlockAsThoughUntapped")
@Serializable
data class CanBlockAsThoughUntapped(
    val filter: GroupFilter = GroupFilter.source()
) : StaticAbility {
    override val description: String =
        if (filter.scope is Scope.Self) {
            "can block as though it were untapped"
        } else {
            "Tapped ${filter.description} can block as though they were untapped"
        }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Creatures matching [filter] can be blocked as though they didn't have [landwalks] — the landwalk
 * evasion of CR 702.14 is ignored for them, and nothing else about the keywords changes.
 *
 *  - Battlefield scope (the default) — "Creatures with swampwalk can be blocked as though they
 *    didn't have swampwalk." (Quagmire, Ur-Drago): `SuppressLandwalkForGroup(Keyword.SWAMPWALK)`.
 *    "Creatures with swampwalk" is implied by the keyword, so the filter stays at all creatures.
 *    The group filter is matched against the attacker with the permanent carrying this ability as
 *    predicate source, so `youControl()` means that permanent's controller.
 *  - Self / attached scopes — "This creature can be blocked as though it didn't have <X>walk."
 *    `GroupFilter.source()` is also the shape to hand `Effects.GrantStaticAbility` for "target
 *    creature can be blocked as though it didn't have <X>walk this turn".
 *
 * One printed sentence is one instance: Lord Magnus's two sentences are two instances, while a
 * single sentence naming several landwalks takes them all in [landwalks].
 *
 * The creature still *has* the keyword: it still counts for "creatures with swampwalk" and can
 * still be granted or lose it. Only the block-legality check changes, so it's read at block
 * declaration by `LandwalkSuppression`, never through projection. A text change (Magical Hack)
 * rewrites the land type a basic landwalk names, the way it rewrites the keyword itself.
 *
 * "Can be blocked" lifts the evasion for every blocker; "*this* creature can block creatures with
 * landwalk as though …" (Street Savvy) is the blocker's permission, [CanBlockAsThough].
 *
 * Closest neighbours: [SuppressTargetingKeywordForGroup] suppresses a keyword for *targeting*, and
 * [CanBlockAsThoughUntapped] lifts one blocking rule for the *blocker*; neither reads an attacker's
 * evasion keyword.
 *
 * @property landwalks Landwalk keywords (members of [Keyword.LANDWALK]) whose evasion is ignored.
 * @property filter Which attacking creatures lose the evasion (default: all creatures).
 */
@SerialName("SuppressLandwalkForGroup")
@Serializable
data class SuppressLandwalkForGroup(
    val landwalks: Set<Keyword>,
    val filter: GroupFilter = GroupFilter.AllCreatures
) : StaticAbility {
    constructor(landwalk: Keyword, filter: GroupFilter = GroupFilter.AllCreatures) : this(setOf(landwalk), filter)

    init {
        require(landwalks.isNotEmpty() && landwalks.all { it in Keyword.LANDWALK }) {
            "SuppressLandwalkForGroup needs landwalk keywords, got $landwalks"
        }
    }

    override val description: String = run {
        val walks = if (landwalks == Keyword.LANDWALK) "landwalk" else landwalks.joinToString(" or ") { it.displayName.lowercase() }
        when (filter.scope) {
            is Scope.Self -> "can be blocked as though it didn't have $walks"
            is Scope.AttachedTo -> "Enchanted creature can be blocked as though it didn't have $walks"
            else -> if (filter == GroupFilter.AllCreatures) {
                "Creatures with $walks can be blocked as though they didn't have $walks"
            } else {
                "${filter.description.replaceFirstChar { it.uppercase() }} can be blocked as though they didn't have $walks"
            }
        }
    }

    override fun applyTextReplacement(replacer: TextReplacer): StaticAbility {
        val newFilter = filter.applyTextReplacement(replacer)
        val newLandwalks = rewriteLandwalks(landwalks, replacer)
        return if (newFilter === filter && newLandwalks == landwalks) this
        else copy(landwalks = newLandwalks, filter = newFilter)
    }
}
