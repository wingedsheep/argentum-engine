package com.wingedsheep.sdk.scripting.targets

import com.wingedsheep.sdk.model.EntityId
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.values.CardNumericProperty
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import com.wingedsheep.sdk.scripting.util.numberToWord
import com.wingedsheep.sdk.scripting.util.pluralNounPhrase
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * An aggregate cap on a multi-target choice: the chosen targets' summed [property] may not exceed
 * [amount] — "… with total mana value 6 or less" (Kairi, the Swirling Sky), "… with total power 10
 * or less" (Nethroi, Apex of Death). Each target counts its *current* value (power projected on the
 * battlefield; off it, the card's own power with a `*` evaluated by its characteristic-defining
 * ability, CR 604.3); an object without the property counts 0.
 *
 * [amount] is resolved as the targets are chosen (so `DynamicAmount.XValue` reads the X just paid)
 * and enforced by `TargetValidator` (authoritative) and, on an interactive target pause, against
 * the cap and per-candidate values baked into the decision. Because a value can change while the
 * spell or ability waits, the cap restricts the *set*: when the still-legal targets of the
 * requirement exceed it at resolution (CR 608.2b), every one of them is illegal (Nethroi's ruling).
 * The cap-on-a-sum sibling of [TargetObject.sameNumericProperty] / [TargetObject.differentNumericProperty],
 * over the same [CardNumericProperty] axis.
 */
@Serializable
data class TotalCap(val property: CardNumericProperty, val amount: DynamicAmount) : TextReplaceable<TotalCap> {
    /** "total power 10 or less". */
    val description: String get() = "total ${property.description} ${amount.description} or less"

    override fun applyTextReplacement(replacer: TextReplacer): TotalCap {
        val newAmount = amount.applyTextReplacement(replacer)
        return if (newAmount !== amount) copy(amount = newAmount) else this
    }

    companion object {
        /** "… with total mana value [amount] or less". */
        fun manaValue(amount: DynamicAmount) = TotalCap(CardNumericProperty.MANA_VALUE, amount)

        /** "… with total power [amount] or less". */
        fun power(amount: DynamicAmount) = TotalCap(CardNumericProperty.POWER, amount)
    }
}

/**
 * Who chooses the target(s) for a [TargetRequirement].
 *
 * Defaults to [Controller] — the player casting the spell or activating the ability picks the
 * target, as in the overwhelming majority of cards. [Opponent] models the rare "… of an
 * opponent's choice" wording (Cuombajj Witches): the target is still a real target of the
 * controller's spell/ability — announced at the same time, equally respondable, and its legality
 * (hexproof/protection/shroud) is evaluated relative to the *controller*, per CR 115 — but it is
 * an opponent who selects which legal object/player it is. In a multiplayer game the controller
 * first chooses which opponent makes the selection (CR 601.7a / 602.3a), and that selection happens
 * after the controller's own choices (CR 601.7b / 602.3b: the controller goes first, then the other
 * player).
 *
 * [TriggeringPlayer], [DefendingPlayer] and [ControllerOfTriggeringEntity] hand a triggered
 * ability's choice to the player named by the event, the defender of the attacking creature,
 * or the controller of the object that triggered the ability, respectively.
 *
 * The chooser is orthogonal to legality: target-finding and validation ignore it (they always run
 * relative to the controller) — except [ControllingOpponent], which binds the filter to the chosen
 * opponent. Only the announcement layer reads it, to route the selection
 * decision to the right player.
 */
@Serializable
enum class TargetChooser {
    Controller,
    Opponent,

    /**
     * "Target creature an opponent controls, and that opponent chooses target creature"
     * (Mogg Assassin). The first target fixes the opponent, but places no restriction on
     * which legal creature they may choose, including the one already chosen.
     */
    OpponentControllingFirstTarget,

    /**
     * "Target creature **of an opponent's choice they control**" (Magus of the Arena, Preacher): the
     * ability's controller picks an opponent, and that opponent picks among what *they* control.
     * [Opponent] lets the chosen opponent pick anything the filter allows, so with three or more
     * players it would let one opponent point at another's creature.
     *
     * The one case that also narrows legality: only an opponent controlling a legal target can be
     * the one to choose, and the target has to stay under that opponent's control — at resolution,
     * and for any new target an effect gives it. Only a [TargetObject] with a single mandatory
     * target and an `opponentControls()` filter takes it, and only a non-modal spell's
     * own targets and the activated- and triggered-ability announcement paths honor it: at most one
     * on a spell or an activated ability, the only target of a triggered one, never on a mode.
     */
    ControllingOpponent,

    /**
     * The player the trigger names decides — "that player … of their choice" (Quicksilver
     * Fountain). Resolves the way every other reader of the triggering player does
     * (`triggeringPlayerId ?: triggeringEntityId`), so a step trigger's active player and a
     * trigger that names a distinct player both land on the same case.
     */
    TriggeringPlayer,

    /** "Target creature of defending player's choice" (Erithizon). The attacker determines the defender. */
    DefendingPlayer,

    /**
     * The controller of the permanent that caused the trigger decides — "its controller chooses
     * target permanent …" (Confusion in the Ranks). Distinct from [TriggeringPlayer], which treats
     * the triggering entity itself as the deciding player.
     */
    ControllerOfTriggeringEntity,

    /**
     * Nobody decides — "target creature an opponent controls **chosen at random**" (Scab-Clan
     * Giant), "any target chosen at random" (Goblin Test Pilot). As the triggered ability is put on
     * the stack, or the activated ability is announced (before its costs are paid), the engine draws
     * one legal target uniformly from the game's seeded RNG with no decision; it is still a real
     * target (hexproof and protection keep a creature out of the draw, and an illegal target at
     * resolution fizzles the ability, CR 608.2b). Only a single mandatory target can be drawn —
     * [TargetObject] and [AnyTarget] reject any other count, and it must be the ability's only
     * target requirement — and only the triggered- and activated-ability announcement paths honor
     * it (`CardLinter` fails it anywhere else).
     */
    Random
}

/**
 * Defines what can be targeted by a spell or ability.
 * Each TargetRequirement specifies the valid targets and any restrictions.
 *
 * TargetRequirements are data objects - validation is handled by TargetValidator
 * which checks targets against GameState.
 *
 * Target count semantics:
 * - count = maximum number of targets
 * - minCount = minimum number of targets (defaults to count if not specified)
 * - optional = if true, minCount becomes 0 ("up to X" targets)
 *
 * Examples:
 * - "target creature": count=1, minCount=1
 * - "up to two target creatures": count=2, optional=true (minCount becomes 0)
 * - "one or two target creatures": count=2, minCount=1
 */
@Serializable
sealed interface TargetRequirement : TextReplaceable<TargetRequirement> {
    val description: String
    val count: Int get() = 1  // Maximum targets
    val minCount: Int get() = count  // Minimum targets (defaults to count)
    val optional: Boolean get() = false  // If true, minCount becomes 0
    /**
     * Who selects this requirement's target(s). Defaults to [TargetChooser.Controller]; set to
     * [TargetChooser.Opponent] for "… of an opponent's choice" wording. See [TargetChooser].
     * Honored at announcement by the activated-ability path (Cuombajj Witches), the triggered-ability
     * path (Mausoleum Turnkey) and a non-modal spell's own targets (Evangelize); a requirement whose chooser is an opponent should
     * appear after the controller-chosen requirements in a script.
     */
    val chooser: TargetChooser get() = TargetChooser.Controller
    /**
     * If true, the target count has no upper bound — "any number of target ...".
     * The practical maximum is the number of legal targets, which the engine surfaces
     * to the client; validation imposes no cap. [count] is left at its default and ignored.
     * Use this instead of a large placeholder [count]. The minimum is 0 ("any number"), except
     * on [TargetObject], whose `minCount` keeps a floor: `minCount = 1` is "one or more target
     * creatures" (Touch of Darkness).
     */
    val unlimited: Boolean get() = false
    /** Named identifier for this target requirement. When set, enables BoundVariable resolution. */
    val id: String? get() = null
    /**
     * A target count only knowable at cast or trigger time — "up to X target creatures", "each of
     * up to X targets". When set it is the maximum and the static [count] is only a placeholder;
     * the engine resolves it (X is announced before targets are chosen, CR 601.2b–c) and locks it
     * in once targets are chosen. Null — the default — means the static [count] is the cap.
     * Carried by [TargetObject] and [AnyTarget]; other shapes don't take it yet.
     */
    val dynamicMaxCount: DynamicAmount? get() = null
    /**
     * The dynamic floor paired with [dynamicMaxCount] — "X target creatures", exactly X. Only
     * [TargetObject] carries it; null means [effectiveMinCount] is the floor.
     */
    val dynamicMinCount: DynamicAmount? get() = null

    /** Effective minimum after considering optional/unlimited flags */
    val effectiveMinCount: Int get() = if (optional || unlimited) 0 else minCount

    /**
     * True when this requirement takes exactly one target and declining it is not legal.
     *
     * The engine may fill such a requirement without asking whenever exactly one legal object
     * exists — every other shape leaves the player a real choice, including "up to one target",
     * whose empty selection stays legal no matter how few objects are on the battlefield
     * (CR 601.2c). Read this rather than re-deriving it: the two spellings drifted apart once
     * already.
     */
    val requiresExactlyOneTarget: Boolean get() = count == 1 && effectiveMinCount == 1
}

// =============================================================================
// Player Targeting
// =============================================================================

/**
 * Target player (any player).
 *
 * [restriction], when non-null, is a [Condition] that each candidate player must satisfy to be a
 * legal target ("target player who lost life this turn", "target player with 10 or less life").
 * It is evaluated against each player with [Player.Candidate] bound to that player, both when
 * enumerating legal targets and — per CR 608.2b — re-checked at resolution, so a target whose
 * restriction stopped holding is removed. Author it through the `Conditions.candidate*` facade.
 * Because condition descriptions don't read as English relative clauses, pass
 * [descriptionOverride] (e.g. "target player who lost life this turn") whenever [restriction] is set.
 */
@SerialName("TargetPlayer")
@Serializable
data class TargetPlayer(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val unlimited: Boolean = false,
    override val id: String? = null,
    val restriction: Condition? = null,
    private val descriptionOverride: String? = null,
    override val chooser: TargetChooser = TargetChooser.Controller
) : TargetRequirement {
    init {
        require(chooser == TargetChooser.Controller || chooser == TargetChooser.TriggeringPlayer)
    }
    override val description: String = descriptionOverride
        ?: when {
            unlimited -> "any number of target players"
            count == 1 -> "target player"
            else -> "${numberToWord(count)} target players"
        }

    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newRestriction !== restriction) copy(restriction = newRestriction) else this
    }
}

/**
 * Target opponent only.
 *
 * See [TargetPlayer.restriction] — [restriction] applies the same per-candidate gate, scoped to
 * opponents of the controller.
 *
 * [restriction] is a gate every candidate must pass, checked as the target is chosen and again on
 * resolution (CR 608.2b). With [restrictionOnlyWhenChosen] it is checked only as the target is
 * chosen: "target opponent who has more life than you do **as you activate this ability**" (Keeper
 * of the Flame) stays a legal target when the comparison stops holding.
 */
@SerialName("TargetOpponent")
@Serializable
data class TargetOpponent(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val unlimited: Boolean = false,
    override val id: String? = null,
    val restriction: Condition? = null,
    private val descriptionOverride: String? = null,
    override val chooser: TargetChooser = TargetChooser.Controller,
    val restrictionOnlyWhenChosen: Boolean = false
) : TargetRequirement {
    init {
        require(chooser == TargetChooser.Controller || chooser == TargetChooser.Random)
        require(chooser != TargetChooser.Random || isSingleMandatoryTarget(count, minCount, optional, unlimited, null)) {
            RANDOM_CHOOSER_SHAPE
        }
        require(!restrictionOnlyWhenChosen || restriction != null) { "restrictionOnlyWhenChosen needs a restriction" }
    }

    override val description: String = descriptionOverride
        ?: when {
            chooser == TargetChooser.Random -> "target opponent chosen at random"
            unlimited -> "any number of target opponents"
            count == 1 -> "target opponent"
            else -> "target $count opponents"
        }

    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newRestriction = restriction?.applyTextReplacement(replacer)
        return if (newRestriction !== restriction) copy(restriction = newRestriction) else this
    }
}

// =============================================================================
// Combined Targeting
// =============================================================================

/**
 * "Any target" - can target any creature, player, planeswalker, or battle.
 */
@SerialName("AnyTarget")
@Serializable
data class AnyTarget(
    override val count: Int = 1,
    override val minCount: Int = count,
    override val optional: Boolean = false,
    override val id: String? = null,
    override val chooser: TargetChooser = TargetChooser.Controller,
    private val descriptionOverride: String? = null,
    /** Additional predicates shared by permanent and player candidates. */
    val filter: GameObjectFilter = GameObjectFilter.Any,
    /** "Any number of targets" (Fireball) — no upper bound, minimum 0. See [TargetRequirement.unlimited]. */
    override val unlimited: Boolean = false,
    /**
     * "Each of up to X targets" (Crackle with Power) — see [TargetRequirement.dynamicMaxCount].
     * Author it with `optional = true` so fewer (or none) may be chosen.
     */
    override val dynamicMaxCount: DynamicAmount? = null,
    /**
     * The dynamic floor, exactly as on [TargetObject.dynamicMinCount]: set to the same amount as
     * [dynamicMaxCount] for an exact count — "choose any target, then another target for each time
     * this spell was kicked" (Comet Storm) is exactly 1 + the kick count. Author it through
     * `Targets.AnyExactly(count)`.
     */
    override val dynamicMinCount: DynamicAmount? = null,
) : TargetRequirement {
    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val replaced = filter.applyTextReplacement(replacer)
        val newDynamicMaxCount = dynamicMaxCount?.applyTextReplacement(replacer)
        val newDynamicMinCount = dynamicMinCount?.applyTextReplacement(replacer)
        return if (replaced !== filter || newDynamicMaxCount !== dynamicMaxCount ||
            newDynamicMinCount !== dynamicMinCount)
            copy(filter = replaced, dynamicMaxCount = newDynamicMaxCount,
                dynamicMinCount = newDynamicMinCount) else this
    }

    /** A [dynamicMinCount] is unknown until read and may resolve to 0, so the static floor is 0. */
    override val effectiveMinCount: Int
        get() = if (optional || unlimited || dynamicMinCount != null) 0 else minCount

    override val description: String = descriptionOverride
        ?: buildString {
            append(
                when {
                    unlimited -> "any number of targets"
                    dynamicMaxCount != null && dynamicMinCount == dynamicMaxCount -> "${dynamicMaxCount.description} targets"
                    dynamicMaxCount != null -> "up to ${dynamicMaxCount.description} targets"
                    count == 1 -> "any target"
                    minCount < count -> "${countRange(maxOf(minCount, 1), count)} targets"
                    else -> "${numberToWord(count)} targets"
                }
            )
            if (filter != GameObjectFilter.Any) append(" that ${filter.description}")
            if (chooser == TargetChooser.Opponent) append(" of an opponent's choice")
            if (chooser == TargetChooser.Random) append(" chosen at random")
        }

    init {
        require(chooser != TargetChooser.Random ||
            (isSingleMandatoryTarget(count, minCount, optional, unlimited, dynamicMaxCount) && dynamicMinCount == null)) {
            RANDOM_CHOOSER_SHAPE
        }
        require(chooser != TargetChooser.ControllingOpponent) {
            "TargetChooser.ControllingOpponent needs a TargetObject: a player is nobody's to control"
        }
    }
}

/** A [TargetChooser.Random] draw picks exactly one mandatory target. */
private fun isSingleMandatoryTarget(count: Int, minCount: Int, optional: Boolean, unlimited: Boolean, dynamicMax: DynamicAmount?) =
    count == 1 && minCount == 1 && !optional && !unlimited && dynamicMax == null

private const val RANDOM_CHOOSER_SHAPE =
    "TargetChooser.Random draws exactly one mandatory target: count and minCount must be 1, not optional, unlimited or dynamic"

/**
 * "Target creature or player" - classic burn spell targeting.
 */
@SerialName("TargetCreatureOrPlayer")
@Serializable
data class TargetCreatureOrPlayer(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null
) : TargetRequirement {
    override val description: String = if (count == 1) "target creature or player" else "$count targets (creatures or players)"
}

/**
 * "Target permanent or player" — any permanent on the battlefield, or any player.
 *
 * The general member of the "object or player" family: [permanentFilter] decides which permanents
 * qualify, so the same type covers "target permanent or player" (Powerful Broker, the default),
 * "target artifact or player", and so on. The narrower [TargetCreatureOrPlayer] predates it and is
 * kept as-is because it is the serialized form of already-shipped cards; new "… or player" wordings
 * that aren't exactly "creature or player" should use this requirement.
 *
 * [TargetCreatureOrPlayer] is a strict special case (`permanentFilter = TargetFilter.Creature`) and
 * the engine currently validates it through a parallel implementation, which can drift. The
 * intended cleanup is to keep its `@SerialName` and type but have its validator delegate here —
 * anti-drift at zero serialization cost — once its face-down special case (CR 708.2) is confirmed
 * to survive the general path. Not done in this change.
 *
 * **Before adding a sixth "… or player" type, read `backlog/target-union-with-arms.md`.**
 * That scoping doc proposes collapsing this whole family — [AnyTarget], [TargetCreatureOrPlayer],
 * [TargetPlayerOrPlaneswalker], [TargetOpponentOrPlaneswalker] and this type — into one
 * `TargetUnion(arms)` where each arm carries its own criteria. This requirement is the closest
 * existing type to that shape (it is the only member of the family with a criteria slot, and the
 * proposal's central complaint about the others is that they have none), so it is the intended
 * migration target: a new "X or player" wording should be `TargetPermanentOrPlayer(permanentFilter
 * = …)` rather than another bespoke type, and if it genuinely cannot be, that is the signal to build
 * `TargetUnion` instead of extending the family again.
 *
 * Legality is the union of the two halves — a permanent target is checked for
 * hexproof/shroud/protection like any permanent, a player target like any player — and, being a
 * target, it is chosen on announcement (CR 601.2c) and re-checked on resolution (CR 608.2b).
 *
 * [opponentsOnly] narrows the player half to the controller's opponents — "target opponent or
 * battle" (Ayara, Widow of the Realm). Opponency is team-aware: a Two-Headed Giant teammate is not
 * a legal pick.
 */
@SerialName("TargetPermanentOrPlayer")
@Serializable
data class TargetPermanentOrPlayer(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null,
    val permanentFilter: TargetFilter = TargetFilter.Permanent,
    private val descriptionOverride: String? = null,
    val opponentsOnly: Boolean = false
) : TargetRequirement {
    override val description: String = descriptionOverride
        ?: run {
            val noun = permanentFilter.description
            val player = if (opponentsOnly) "opponent" else "player"
            when {
                // "target opponent or battle" — the player half leads, as printed.
                count == 1 && opponentsOnly -> "target $player or $noun"
                count == 1 -> "target $noun or $player"
                // Suffixing "s" only reads correctly for a bare noun; a longer filter
                // description ("artifact creature you control") would come out as
                // "... you controls". Leave those singular and let a card pass a
                // descriptionOverride if it needs better.
                !noun.contains(' ') -> "$count targets (${noun}s or ${player}s)"
                else -> "$count targets ($noun or $player)"
            }
        }

    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newFilter = permanentFilter.applyTextReplacement(replacer)
        return if (newFilter !== permanentFilter) copy(permanentFilter = newFilter) else this
    }
}

/**
 * "Target opponent or planeswalker" - can target an opponent or any planeswalker.
 */
@SerialName("TargetOpponentOrPlaneswalker")
@Serializable
data class TargetOpponentOrPlaneswalker(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null
) : TargetRequirement {
    override val description: String = if (count == 1) "target opponent or planeswalker" else "$count targets (opponents or planeswalkers)"
}

/**
 * "Target player or planeswalker" - can target any player or any planeswalker.
 */
@SerialName("TargetPlayerOrPlaneswalker")
@Serializable
data class TargetPlayerOrPlaneswalker(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null
) : TargetRequirement {
    override val description: String = if (count == 1) "target player or planeswalker" else "$count targets (players or planeswalkers)"
}

/**
 * "Target creature or planeswalker" - modern burn spell targeting.
 */
@SerialName("TargetCreatureOrPlaneswalker")
@Serializable
data class TargetCreatureOrPlaneswalker(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null
) : TargetRequirement {
    override val description: String = if (count == 1) "target creature or planeswalker" else "$count targets (creatures or planeswalkers)"
}

// =============================================================================
// Spell or Permanent Targeting
// =============================================================================

/**
 * "Target spell or permanent" - can target spells on the stack or permanents
 * on the battlefield.
 *
 * Used by text-changing effects like Artificial Evolution and bounce-to-library
 * effects like Swat Away ("target spell or creature").
 *
 * The two halves are filtered independently, and either may be left null to mean
 * "anything of that kind":
 *  - [permanentFilter] restricts the battlefield half. For "target spell or creature",
 *    pass [GameObjectFilter.Creature].
 *  - [spellFilter] restricts the stack half. Most printed cards in this shape don't
 *    restrict it (the lace effects, Artificial Evolution, Venser, Shaper Savant), but
 *    some do: Divide by Zero's "target spell or permanent with mana value 1 or greater"
 *    and Aether Gust's "target spell or permanent that's red or green" apply one
 *    restriction to *both* halves, which is spelled here by passing the same filter twice.
 *
 * A filter is matched against a spell on the stack the same way it is against a permanent,
 * via the predicate evaluator; stack entities have no projection entry, so the matchers fall
 * back to the base card characteristics on their own.
 */
@SerialName("TargetSpellOrPermanent")
@Serializable
data class TargetSpellOrPermanent(
    override val count: Int = 1,
    override val optional: Boolean = false,
    override val id: String? = null,
    val permanentFilter: GameObjectFilter? = null,
    val spellFilter: GameObjectFilter? = null,
    /**
     * Printed wording, when the generated one reads badly. A restriction that applies to
     * *both* halves is printed once ("target spell or permanent with mana value 1 or greater")
     * but has to be passed to each filter separately, and the generated text then repeats it on
     * both sides. Same escape hatch [TargetPermanentOrPlayer] carries, for the same reason.
     */
    private val descriptionOverride: String? = null
) : TargetRequirement {
    override val description: String = descriptionOverride ?: run {
        val permanentNoun = permanentFilter?.description ?: "permanent"
        val spellNoun = spellFilter?.let { "spell ${it.description}" } ?: "spell"
        if (count == 1) "target $spellNoun or $permanentNoun"
        else "$count target ${spellNoun}s or ${permanentNoun}s"
    }
    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newPermanentFilter = permanentFilter?.applyTextReplacement(replacer)
        val newSpellFilter = spellFilter?.applyTextReplacement(replacer)
        return if (newPermanentFilter !== permanentFilter || newSpellFilter !== spellFilter) {
            copy(permanentFilter = newPermanentFilter, spellFilter = newSpellFilter)
        } else this
    }
}

// =============================================================================
// Card Targeting (other zones)
// =============================================================================

// =============================================================================
// Generic Object Targeting
// =============================================================================

/**
 * Target any game object matching a filter.
 * Generalizes zone-specific targeting — the TargetFilter's zone field
 * determines which zone to look in.
 *
 * @param count Maximum number of targets when [dynamicMaxCount] is null. Ignored
 *   otherwise — the resolved dynamic value is authoritative.
 * @param optional If true, allows 0 targets ("up to X" style targeting)
 * @param filter Determines what can be targeted and in which zone
 * @param dynamicMaxCount When non-null, the engine evaluates this at the moment the
 *   spell/ability goes on the stack and uses the resolved value as the maximum number
 *   of targets. Used for "up to X target ..." where X is determined by board state,
 *   like Prismabasher's Vivid trigger ("up to X target creatures you control",
 *   X = colors among permanents you control).
 * @param dynamicMinCount The dynamic sibling of [minCount]: when non-null, the resolved value is
 *   the *minimum* number of targets. "X target creatures" (Icy Blast, Distorting Wake) is exactly
 *   X — `dynamicMinCount` and [dynamicMaxCount] both set to X — where "up to X target creatures" is
 *   [dynamicMaxCount] alone with `optional = true`. Author it through the DSL's
 *   `targets(filter, exactly = X)` rather than by hand. X is announced before targets are chosen
 *   (CR 601.2b, 601.2c), so the engine resolves the bound with the announced X at every
 *   authoritative site: cast validation, the trigger snapshot (CR 603.3d), legal-action
 *   enumeration. Until it is resolved the requirement's static [effectiveMinCount] is 0 — X may be
 *   0, and X = 0 means zero targets. Meaningless without [dynamicMaxCount], and contradicts
 *   `optional`/`unlimited`; `CardLinter` rejects both shapes.
 */
@SerialName("TargetObject")
@Serializable
data class TargetObject(
    override val count: Int = 1,
    override val unlimited: Boolean = false,
    /**
     * The fewest targets that may be chosen. Defaults to [count] for a fixed count and to 0 for
     * [unlimited] ("any number of target …"); an [unlimited] requirement with `minCount = 1` is
     * "one or more target …" — no upper bound, but it can't be cast or put on the stack without at
     * least one legal target (CR 601.2c).
     */
    override val minCount: Int = if (unlimited) 0 else count,
    override val optional: Boolean = false,
    val filter: TargetFilter,
    override val id: String? = null,
    override val dynamicMaxCount: DynamicAmount? = null,
    override val dynamicMinCount: DynamicAmount? = null,
    /**
     * When true and more than one target is chosen for this requirement, every chosen
     * target must be controlled by the same player ("two target creatures controlled by
     * the same player"). Enforced cross-target by `TargetValidator` at cast time; a no-op
     * for single-target requirements. Defaults to false.
     */
    val sameController: Boolean = false,
    /**
     * When true and more than one target is chosen for this requirement, every chosen
     * card target must be owned by the same player — i.e. drawn "from a single graveyard"
     * (Arashin Sunshield: "exile up to two target cards from a single graveyard").
     * Enforced cross-target by `TargetValidator` against each `ChosenTarget.Card`'s owner;
     * a no-op for single-target requirements and for non-card targets. Defaults to false.
     */
    val sameOwner: Boolean = false,
    /** One target (or up to one) per owner represented by cards matching [filter]. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val ownerDistribution: OwnerDistribution? = null,
    /** Include the caster's owner group and those opponents who meet this condition when the
     * spell is cast. This controls the number of targets, not their legality at resolution. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val otherOwnerCondition: Condition? = null,
    /**
     * With [ownerDistribution], group the candidates by their *projected controller* instead of their
     * owner — "for each opponent, destroy target noncreature permanent that player controls" (Sylvan
     * Primordial): one target per player who controls a legal candidate, so a stolen permanent counts
     * for the player controlling it now. Meaningless (and rejected) without [ownerDistribution].
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val distributeByController: Boolean = false,
    /**
     * All targets in this requirement must have equal values of this property, both when chosen
     * and when resolving. Battlefield characteristics use projected state; other zones use the
     * card's characteristics. COUNTERS compares the total number of counters of every kind.
     * Null imposes no equality restriction. Zero or one target satisfies the restriction.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val sameNumericProperty: com.wingedsheep.sdk.scripting.values.CardNumericProperty? = null,
    /**
     * All targets in this requirement must have pairwise **different** values of this property —
     * "X target cards with different mana values from your graveyard" (Long Rest). The inverse of
     * [sameNumericProperty], read the same way (projected on the battlefield, the card elsewhere).
     * At announcement the candidates are offered as one exclusive pool per value (pick at most one
     * from each), so the count is capped at the number of distinct values; at resolution two
     * targets that now share a value are both illegal. Null imposes no restriction.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val differentNumericProperty: com.wingedsheep.sdk.scripting.values.CardNumericProperty? = null,
    /**
     * When true and more than one target is chosen for this requirement, the chosen targets must
     * all share at least one creature type with one another — "two target creatures you control
     * that share a creature type" (Secret Tunnel), "two target creature cards that share a creature
     * type" (Unbury). Enforced cross-target by `TargetValidator`: a permanent reads its *projected*
     * creature subtypes (so granted/changed types via continuous effects count), a card in another
     * zone its printed creature types (a changeling card has all of them, CR 702.73a). A no-op for
     * single-target requirements. Defaults to false.
     */
    val sameCreatureType: Boolean = false,
    /**
     * When true and more than one target is chosen for this requirement, **no two** chosen targets
     * may share a creature type — "two target creatures that share no creature types" (Rivals'
     * Duel). The pairwise inverse of [sameCreatureType], read the same way: a permanent's
     * *projected* creature subtypes, a card's printed creature types (a changeling has all of
     * them, CR 702.73a, so it shares a type with every creature that has one). A target with no
     * creature type shares none. Enforced cross-target by `TargetValidator` (authoritative); a
     * targeting pause offers the candidates as server-computed `exclusiveGroups`, one per creature
     * type held by two or more of them; at resolution two targets that now share a type are both
     * illegal. A no-op for single-target requirements. Defaults to false.
     */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val noSharedCreatureType: Boolean = false,
    /**
     * When true and more than one target is chosen for this requirement, the chosen permanent
     * targets must all share at least one **card type** (CR 205.2a — artifact, creature,
     * enchantment, planeswalker, …) with one another — "two target nonland permanents that share a
     * card type" (Burglar's Plot). The card-type sibling of [sameCreatureType]: enforced
     * cross-target by `TargetValidator` using each permanent's *projected* types (so an animated
     * land counts as a creature) with supertypes sieved out (two legendary permanents don't share
     * a card type by being legendary). A no-op for single-target requirements and for non-permanent
     * targets. Defaults to false.
     */
    val sameCardType: Boolean = false,
    /**
     * When non-null, the chosen targets for this requirement must have a **combined value of one
     * numeric property no greater than an amount** — "any number of target creature cards with
     * total mana value X or less" (Fire Lord Sozin), "… with total power 10 or less" (Nethroi, Apex
     * of Death). See [TotalCap]. `null` (the default) imposes no aggregate cap. Distinct from
     * `dynamicMaxCount`, which caps the *count* of targets, not their summed values.
     */
    val totalAtMost: TotalCap? = null,
    /**
     * When true and more than one target is chosen for this requirement, every chosen target must
     * have a **different name** from the others — "up to six target creature cards with different
     * names" (Behold the Sinister Six!). Enforced cross-target by `TargetValidator` (authoritative)
     * and the interactive `DecisionValidators`, grouping by each target's *projected* card name; a
     * no-op for single-target requirements. Defaults to false.
     */
    val differentNames: Boolean = false,
    /**
     * When true and more than one target is chosen for this requirement, every chosen target must
     * be controlled by a **different player** — the "one per player" distribution wording, whose
     * canonical shape is "for each other player, exile **up to one** target creature that player
     * controls" (Kaya, Spirits' Justice). The exact inverse of [sameController], and it composes
     * with `optional = true` + `dynamicMaxCount = DynamicAmount.PlayerCount(Player.EachOpponent)`
     * to spell that clause completely: the count says *how many* players are in scope, this says
     * *at most one each*, and `optional` is the "up to". Enforced cross-target by `TargetValidator`
     * (authoritative) and the interactive `DecisionValidators`, grouping by each permanent's
     * *projected* controller so a control-change effect is respected; a no-op for single-target
     * requirements and for non-permanent targets. Defaults to false.
     */
    val differentControllers: Boolean = false,
    /**
     * When true, the chosen targets must be **at most one of each card type** — "up to one target
     * nonland card of each card type from your graveyard" (Uldaros Theorix). It is one instance of
     * the word "target", so a card can be chosen only once (CR 115.3) and counts toward exactly
     * one of its card types: the set is legal when each chosen card can be paired with a
     * *different* card type it has (CR 205.2a — supertypes and subtypes don't count). An artifact
     * creature may therefore fill either the artifact or the creature slot, and an artifact
     * creature plus a creature is legal (artifact + creature), while two plain creatures are not.
     * Pair with `unlimited = true` — the pairing rule itself bounds the count. Enforced
     * cross-target by `TargetValidator` (authoritative) and the interactive `DecisionValidators`;
     * card types are read from projected state on the battlefield and from the card elsewhere.
     */
    val onePerCardType: Boolean = false,
    /**
     * When true, the chosen targets must be **at most one of each colour** — "for each color,
     * return up to one target creature card of that color from your graveyard" (Rogues' Gallery).
     * The colour sibling of [onePerCardType], with the same pairing rule: one instance of the word
     * "target", each chosen object claims exactly one of its colours, so a multicoloured card fills
     * one colour slot (a white-blue card plus a white card is legal — the first claims blue). A
     * colourless object has no colour to claim and is never a legal target. Pair with
     * `unlimited = true` — the five colours bound the count. Colours are read from projected state
     * on the battlefield and from the card elsewhere.
     */
    val onePerColor: Boolean = false,
    /**
     * Who picks which legal object this requirement lands on. See [TargetChooser] — the target
     * stays the *controller's* target either way (legality, respondability and CR 115 all still
     * run relative to the controller); only the selection decision is routed elsewhere
     * (and [TargetChooser.ControllingOpponent] also binds [filter] to the chosen opponent).
     * [TargetChooser.TriggeringPlayer], [TargetChooser.DefendingPlayer] and [TargetChooser.ControllerOfTriggeringEntity] are honored
     * on triggered abilities, [TargetChooser.Opponent] and [TargetChooser.ControllingOpponent] on
     * triggered and activated ones and on a non-modal spell's own targets; `CardLinter` fails a card that puts one in a context the engine
     * doesn't route.
     */
    override val chooser: TargetChooser = TargetChooser.Controller
) : TargetRequirement {
    init {
        require(otherOwnerCondition == null || (ownerDistribution != null && !distributeByController)) {
            "An opposing owner's condition requires per-owner targets"
        }
        require(!distributeByController || ownerDistribution != null) {
            "distributeByController only regroups an ownerDistribution requirement"
        }
        // Both are announced as exclusive pools (one pick per value / per owner) and an equality
        // restriction contradicts a difference one, so they don't combine on one requirement.
        require(differentNumericProperty == null || (sameNumericProperty == null && ownerDistribution == null &&
            !onePerCardType && !onePerColor)) {
            "differentNumericProperty doesn't combine with sameNumericProperty, ownerDistribution or one-per-category targets"
        }
        require(chooser != TargetChooser.Random ||
            (isSingleMandatoryTarget(count, minCount, optional, unlimited, dynamicMaxCount) && dynamicMinCount == null &&
                ownerDistribution == null && !onePerCardType && !onePerColor)) {
            RANDOM_CHOOSER_SHAPE
        }
        require(chooser != TargetChooser.ControllingOpponent ||
            (isSingleMandatoryTarget(count, minCount, optional, unlimited, dynamicMaxCount) && dynamicMinCount == null &&
                ownerDistribution == null && !filter.isUnion &&
                filter.baseFilter.controllerPredicate == ControllerPredicate.ControlledByOpponent)) {
            "TargetChooser.ControllingOpponent takes exactly one mandatory target with an opponentControls() filter"
        }
    }

    /**
     * A [dynamicMinCount] is unknown until X (or the board) is read, and may resolve to 0, so the
     * static floor is 0 — the authoritative sites resolve the real one (see [dynamicMinCount]).
     */
    override val effectiveMinCount: Int
        get() = if (optional || dynamicMinCount != null || ownerDistribution == OwnerDistribution.UP_TO_ONE) 0 else minCount

    /** True for the exact dynamic shape — "X target creatures": [dynamicMinCount] equals [dynamicMaxCount]. */
    val exactDynamicCount: Boolean get() = dynamicMaxCount != null && dynamicMinCount == dynamicMaxCount

    /**
     * Derived from the requirement's shape and [filter] alone — never from [id], which is only the
     * binding key effects read the chosen target through. This string is the targeting prompt the
     * client shows, so it has to say what is actually legal ("target artifact or tapped creature"),
     * not whatever name the author bound the handle under.
     */
    override val description: String = run {
        val noun = filter.targetPhrase()
        val plural = filter.targetPhrase(plural = true)
        // "another target creature" — the source is excluded; several read "other target creatures"
        val other = filter.excludeSelf
        val perOpponent = differentControllers &&
            dynamicMaxCount == DynamicAmount.PlayerCount(com.wingedsheep.sdk.scripting.references.Player.EachOpponent)
        val target = if (other) "other target" else "target"
        val base = when {
            ownerDistribution != null -> "${if (ownerDistribution == OwnerDistribution.UP_TO_ONE) "up to one" else "one"} $target $noun per " +
                if (distributeByController) "eligible controller" else "eligible owner"
            onePerCardType -> "up to one $target $noun of each card type"
            onePerColor -> "up to one $target $noun of each color"
            unlimited && minCount > 0 && dynamicMaxCount != null ->
                "${numberToWord(minCount)} to ${dynamicMaxCount.description} $target $plural"
            unlimited && minCount > 0 -> "${numberToWord(minCount)} or more $target $plural"
            unlimited -> "any number of $target $plural"
            // "for each opponent, up to one target creature that player controls"
            perOpponent -> "up to one $target ${noun.removeSuffix(" an opponent controls")} per opponent"
            // "X target creatures" — exactly X; "up to X target creatures" — at most X.
            dynamicMaxCount != null && dynamicMinCount == dynamicMaxCount ->
                "${dynamicMaxCount.description} $target $plural"
            dynamicMaxCount != null -> "up to ${dynamicMaxCount.description} $target $plural"
            optional && count == 1 -> "up to one $target $noun"
            optional || minCount == 0 -> "up to ${numberToWord(count)} $target $plural"
            minCount < count -> "${countRange(minCount, count)} $target $plural"
            count == 1 -> if (other) "another target $noun" else "target $noun"
            else -> "${numberToWord(count)} $target $plural"
        }
        val qualified = when {
            sameController -> "$base controlled by the same player"
            differentControllers && !perOpponent -> "$base controlled by different players"
            sameOwner && base.endsWith(" in an opponent's graveyard") ->
                base.removeSuffix(" in an opponent's graveyard") + " from one opponent's graveyard"
            sameOwner -> "${base.removeSuffix(" in a graveyard")} from a single graveyard"
            sameCreatureType -> "$base that share a creature type"
            noSharedCreatureType -> "$base that share no creature types"
            sameCardType -> "$base that share a card type"
            else -> base
        }
        val numericQualified = sameNumericProperty?.let { "$qualified with equal ${it.description}" }
            ?: differentNumericProperty?.let { "$qualified with different ${it.pluralDescription}" } ?: qualified
        val capped = totalAtMost?.let { "$numericQualified with ${it.description}" } ?: numericQualified
        if (chooser == TargetChooser.Random) "$capped chosen at random" else capped
    }

    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newFilter = filter.applyTextReplacement(replacer)
        val newOwnerCondition = otherOwnerCondition?.applyTextReplacement(replacer)
        val newDynamicMaxCount = dynamicMaxCount?.applyTextReplacement(replacer)
        val newDynamicMinCount = dynamicMinCount?.applyTextReplacement(replacer)
        val newTotalAtMost = totalAtMost?.applyTextReplacement(replacer)
        return if (newFilter === filter && newOwnerCondition === otherOwnerCondition &&
            newDynamicMaxCount === dynamicMaxCount && newDynamicMinCount === dynamicMinCount &&
            newTotalAtMost === totalAtMost) this
        else copy(filter = newFilter, otherOwnerCondition = newOwnerCondition, dynamicMaxCount = newDynamicMaxCount,
            dynamicMinCount = newDynamicMinCount, totalAtMost = newTotalAtMost)
    }
}

// =============================================================================
// Special Targeting
// =============================================================================

/**
 * Marks a target as needing to be different from other targets of the same spell or
 * ability — used for "any other target" / "another target" wording. Validation
 * delegates to [baseRequirement] and additionally rejects any chosen target that
 * matches a target chosen for an earlier requirement of the same cast/activation.
 *
 * If [excludeSourceId] is set (or sourceId is provided at validation time), that id
 * is also excluded — useful for "another target spell" semantics.
 *
 * If [excludeAttachedCreature] is set, the creature the source is attached to (its
 * Aura/Equipment target) is excluded instead of the source itself — used for "enchanted
 * creature deals damage … to any other target" wording, where the dealer is the attached
 * creature rather than the ability's source permanent.
 *
 * If [excludeSource] is false, only the distinctness from earlier targets applies — "a second
 * target permanent" (Nesting Grounds) differs from the first target but may be the source itself.
 */
@SerialName("TargetOther")
@Serializable
data class TargetOther(
    val baseRequirement: TargetRequirement,
    val excludeSourceId: EntityId? = null,
    val excludeAttachedCreature: Boolean = false,
    override val id: String? = null,
    val excludeSource: Boolean = true
) : TargetRequirement {
    /** "another target creature", "any other target", "up to one other target creature". */
    override val description: String = baseRequirement.description.let { base ->
        when {
            !excludeSource && base.startsWith("target ") -> "a second $base"
            base.contains("other target") || base.contains("another target") -> base
            base.startsWith("target ") -> "another " + base
            base.startsWith("any target") -> base.replaceFirst("any target", "any other target")
            else -> base.replaceFirst(" target ", " other target ")
        }
    }
    // Every count-shaping field is delegated, not just `count`: this wrapper only adds a
    // distinctness rule, so dropping any of them silently reshapes how many targets the wrapped
    // requirement accepts — an "any number of other target …" requirement would collapse to a
    // single mandatory target (`unlimited` lost ⇒ count 1, minCount 1).
    override val count: Int = baseRequirement.count
    override val minCount: Int = baseRequirement.minCount
    override val optional: Boolean = baseRequirement.optional
    override val unlimited: Boolean = baseRequirement.unlimited
    override val chooser: TargetChooser = baseRequirement.chooser
    override val dynamicMaxCount: DynamicAmount? get() = baseRequirement.dynamicMaxCount
    override val dynamicMinCount: DynamicAmount? get() = baseRequirement.dynamicMinCount
    override val effectiveMinCount: Int get() = baseRequirement.effectiveMinCount

    override fun applyTextReplacement(replacer: TextReplacer): TargetRequirement {
        val newBase = baseRequirement.applyTextReplacement(replacer)
        return if (newBase !== baseRequirement) copy(baseRequirement = newBase) else this
    }
}

/**
 * Return a copy of this requirement whose maximum [count] is narrowed to [newCount], clamping
 * [minCount] down so it never exceeds the new maximum. A no-op when [newCount] already equals
 * [count].
 *
 * Used when a chosen target set is smaller than a requirement's declared maximum (a partially
 * filled "up to N" slot). The flattened target↔requirement index walks
 * (`StackResolver.getRequirementForTargetIndex`, `EffectContext.buildNamedTargets`) advance by
 * `count`, so an over-wide requirement would absorb a *later* slot's targets and validate them
 * against the wrong filter. Shrinking the requirement to the targets actually chosen keeps those
 * walks aligned.
 */
fun TargetRequirement.withCount(newCount: Int): TargetRequirement {
    if (newCount == count && dynamicMinCount == null) return this
    val clampedMin = minOf(minCount, newCount)
    // A dynamic minimum is settled once the number of targets is (CR 601.2c): the bound
    // requirement takes exactly the targets chosen, and becomes the static shape.
    return when (this) {
        is TargetPlayer -> copy(count = newCount)
        is TargetOpponent -> copy(count = newCount)
        is AnyTarget -> if (dynamicMinCount != null) {
            copy(count = newCount, minCount = newCount, dynamicMinCount = null, dynamicMaxCount = null)
        } else copy(count = newCount, minCount = clampedMin)
        is TargetCreatureOrPlayer -> copy(count = newCount)
        is TargetPermanentOrPlayer -> copy(count = newCount)
        is TargetOpponentOrPlaneswalker -> copy(count = newCount)
        is TargetPlayerOrPlaneswalker -> copy(count = newCount)
        is TargetCreatureOrPlaneswalker -> copy(count = newCount)
        is TargetSpellOrPermanent -> copy(count = newCount)
        is TargetObject -> if (dynamicMinCount != null) {
            copy(count = newCount, minCount = newCount, dynamicMinCount = null, dynamicMaxCount = null)
        } else copy(count = newCount, minCount = clampedMin)
        is TargetOther -> copy(baseRequirement = baseRequirement.withCount(newCount))
    }
}

/**
 * A copy of this requirement that may be left unchosen — "up to one target …". Used by the DSL's
 * `target(requirement, optional = true)`.
 */
fun TargetRequirement.withOptional(): TargetRequirement = when (this) {
    is TargetPlayer -> copy(optional = true)
    is TargetOpponent -> copy(optional = true)
    is AnyTarget -> copy(optional = true)
    is TargetCreatureOrPlayer -> copy(optional = true)
    is TargetPermanentOrPlayer -> copy(optional = true)
    is TargetOpponentOrPlaneswalker -> copy(optional = true)
    is TargetPlayerOrPlaneswalker -> copy(optional = true)
    is TargetCreatureOrPlaneswalker -> copy(optional = true)
    is TargetSpellOrPermanent -> copy(optional = true)
    is TargetObject -> copy(optional = true)
    is TargetOther -> copy(baseRequirement = baseRequirement.withOptional())
}

/**
 * Create a copy of this TargetRequirement with the given id set.
 * Used by the DSL to stamp an id onto requirements passed to target(name, requirement).
 */
fun TargetRequirement.withId(name: String): TargetRequirement = when (this) {
    is TargetPlayer -> copy(id = name)
    is TargetOpponent -> copy(id = name)
    is AnyTarget -> copy(id = name)
    is TargetCreatureOrPlayer -> copy(id = name)
    is TargetPermanentOrPlayer -> copy(id = name)
    is TargetOpponentOrPlaneswalker -> copy(id = name)
    is TargetPlayerOrPlaneswalker -> copy(id = name)
    is TargetCreatureOrPlaneswalker -> copy(id = name)
    is TargetSpellOrPermanent -> copy(id = name)
    is TargetObject -> copy(id = name)
    is TargetOther -> copy(id = name)
}

/** "one or two", "one, two, or three" — the oracle wording for a bounded target count range. */
private fun countRange(min: Int, max: Int): String {
    val words = (min..max).map(::numberToWord)
    return when (words.size) {
        2 -> "${words[0]} or ${words[1]}"
        in 3..4 -> words.dropLast(1).joinToString(", ") + ", or " + words.last()
        else -> "$min to $max"
    }
}
