package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustAttackDefender
import com.wingedsheep.sdk.scripting.conditions.Condition
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate
import com.wingedsheep.sdk.scripting.effects.Effect
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import com.wingedsheep.sdk.scripting.text.replaceKeywordText
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// =============================================================================
// Damage Prevention
// =============================================================================

/**
 * The scope of damage a prevention shield applies to.
 */
@Serializable
enum class PreventionScope {
    AllDamage,
    CombatOnly
}

/**
 * The direction of damage prevention relative to the target entity.
 */
@Serializable
enum class PreventionDirection {
    /** Shield protects the target from receiving damage. */
    ToTarget,
    /** Shield prevents the target from dealing damage. */
    FromTarget,
    /** Shield prevents damage both to and from the target. */
    Both
}

/**
 * Which damage sources a prevention shield covers.
 *
 * Two shapes, one filter vocabulary: [Matching] covers every source that matches, re-evaluated
 * each time damage would be dealt; [Chosen] has the controller pick one source at resolution from
 * those that match. A quality that belongs to the source ("by creatures with flying", "an artifact
 * source of your choice", "a creature of the chosen type") is always a [GameObjectFilter].
 */
@Serializable
sealed interface PreventionSourceFilter : TextReplaceable<PreventionSourceFilter> {
    /** Any damage source. */
    @SerialName("AnySource") @Serializable data object AnySource : PreventionSourceFilter

    /**
     * Only damage from sources matching [filter], evaluated against projected state whenever damage
     * would be dealt — "by creatures" (Ethereal Haze), "by attacking creatures" (Heavy Fog),
     * "by non-Soldier creatures". A chosen-value predicate ("a creature of the chosen type",
     * Circle of Solace) is bound to the choice when the shield is created.
     */
    @SerialName("PreventFromMatching") @Serializable
    data class Matching(val filter: GameObjectFilter) : PreventionSourceFilter {
        override fun applyTextReplacement(replacer: TextReplacer): PreventionSourceFilter {
            val newFilter = filter.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /**
     * The controller chooses one damage source at resolution among permanents and spells matching
     * [eligible] — "a source of your choice" (Samite Ministration), "an artifact source of your
     * choice" (Circle of Protection: Artifacts), "a source of your choice that shares a color with
     * the mana spent" (Protective Sphere: only colored sources qualify). [eligible] is evaluated
     * relative to the ability's source, so it can name something hanging off it (Mourner's Shield).
     */
    @SerialName("PreventFromChosen") @Serializable
    data class Chosen(val eligible: GameObjectFilter = GameObjectFilter.Any) : PreventionSourceFilter {
        override fun applyTextReplacement(replacer: TextReplacer): PreventionSourceFilter {
            val newEligible = eligible.applyTextReplacement(replacer)
            return if (newEligible !== eligible) copy(eligible = newEligible) else this
        }
    }

    /**
     * Only damage dealt by the one object [source] names, bound to that object's id at resolution
     * — so it is the *object* that is covered (CR 400.7: once it changes zones it is a new object
     * the shield never sees), not anything matching it. Two readings, both on a single recipient
     * ([PreventDamageEffect.target], `direction = ToTarget`):
     * - all damage from it for the shield's duration — "prevent all damage that would be dealt to
     *   this creature by target creature this turn" (Stonewise Fortifier: `source =
     *   ContextTarget(0)`, `target = Self`);
     * - with `nextInstanceOnly`, just the next instance from it, capped at an `amount` when one is
     *   given and spent by that instance either way — "~ deals 2 damage to that player. Prevent X
     *   of that damage" (Power Leak: `source = Self`), so a paid surplus never lingers.
     *
     * The [Chosen] cousin picks the object at resolution instead of reading it off a target or
     * the ability's source; [Matching] re-judges every source by a filter. Any other shape (a
     * group, a reaction, halving) fails at resolution. Resolves to nothing — no shield — when
     * [source] names no object.
     */
    @SerialName("PreventFromSpecific") @Serializable
    data class Specific(val source: EffectTarget) : PreventionSourceFilter

    /**
     * Only damage that a spell or ability targeting the recipient would cause a source to deal —
     * "If a spell or ability that targets that creature would cause a source to deal damage to
     * that creature this turn, prevent that damage" (Silhouette). The test is on the *cause*, not
     * the source: the resolving spell or ability must have the recipient among its targets, while
     * the damage may come from another object (a creature told to deal damage by an ability).
     * Combat damage and damage from untargeted spells ("each creature") are never covered.
     * Needs a single recipient, all damage, no amount.
     */
    @SerialName("PreventFromTargetingRecipient") @Serializable
    data object TargetingRecipient : PreventionSourceFilter
}

/**
 * Unified damage prevention effect.
 *
 * Replaces all previous prevention effect types with a single parametrized type that can express
 * any combination of: amount-based vs prevent-all, combat-only vs all-damage, directional
 * prevention, source filtering, and damage reflection.
 *
 * Cards build it through `Effects.PreventDamage` (or one of the few named shorthands beside it),
 * whose parameters mirror these fields. Examples:
 * - "Prevent the next 3 damage to target creature" → `PreventDamageEffect(target, amount=3)`
 * - "Prevent all combat damage this turn" → `PreventDamageEffect(scope=CombatOnly)`
 * - "Prevent all damage target would deal" → `PreventDamageEffect(target, direction=FromTarget)`
 * - "Prevent combat damage to and by target" → `PreventDamageEffect(target, scope=CombatOnly, direction=Both)`
 * - "Choose a source, prevent it, then react" → `PreventDamageEffect(sourceFilter=Chosen(), onPrevented=…)`
 *
 * A [PreventionSourceFilter.Matching] shield names its recipients through [recipientGroup] /
 * [recipientGroupIncludesController] ("to you by attacking creatures"), names none with
 * [PreventionDirection.FromTarget] ("by creatures"), or — with [nextInstanceOnly] — protects the
 * single [target] ("the next time a creature of the chosen type would deal damage to you"). Without
 * it, a `Matching` shield over an explicit single [target] prevents all the damage those sources would
 * deal it; "to you by …" is [recipientGroupIncludesController], and an [amount], halving or life-gaining
 * one fails at resolution.
 *
 * @property target The entity the shield is attached to (protected or silenced, depending on direction).
 *   Ignored when [recipientGroup] is set.
 * @property recipientGroup When non-null, the shield protects **every** permanent matching this group
 *   (evaluated against projected state at the moment damage would be dealt, with the shield's
 *   controller as the "you" reference) rather than a single [target] entity — "prevent all damage that
 *   would be dealt to creatures you control this turn". This is the recipient-side analogue of
 *   [PreventionSourceFilter.Matching] (which filters the *source* of damage): one new field, so the
 *   next "prevent all damage to artifacts / to each opponent's creatures" card needs only a
 *   filter, not a new effect. Only meaningful with [PreventionDirection.ToTarget]; honours
 *   [scope] (all damage vs combat-only), [duration], and a [PreventionSourceFilter.Matching]
 *   [sourceFilter] ("… by creatures").
 * @property recipientGroupIncludesController Extends a [recipientGroup] shield to also protect the
 *   shield's controller — the "you and" in "prevent all damage that would be dealt to **you and**
 *   creatures you control this turn by creatures" (Eerie Interference, Riot Control). A player is
 *   not a permanent, so it can never be expressed by the permanent filter itself; this keeps the whole
 *   recipient set on one shield instead of splitting it across two effects with divergent scopes.
 *   Set **without** a [recipientGroup] it names the controller alone — "prevent all damage that
 *   would be dealt to you this turn by creatures with flying" (Scarecrow) is this flag plus a
 *   [PreventionSourceFilter.Matching], i.e. the same recipient-side shield with an empty permanent
 *   half rather than a second effect shape.
 * @property amount Amount of damage to prevent; null means prevent all
 * @property scope Whether to prevent all damage or only combat damage
 * @property direction Whether to prevent damage TO the target, FROM the target, or BOTH
 * @property sourceFilter Filter on which damage sources are affected
 * @property onPrevented An arbitrary follow-up effect run when a single-instance chosen-source shield
 *   ([PreventionSourceFilter.Chosen]), a [PreventionDirection.FromTarget] source shield, or a
 *   recipient-side shield ([recipientGroup] / [recipientGroupIncludesController]) prevents an
 *   instance of damage. On a recipient-side shield it runs once per damage instance prevented, as
 *   the rest of the replacement (no stack), with that instance's amount and the shield's own card
 *   as the effect source — "for each 1 damage prevented this way, create a 2/1 … Inkling"
 *   (Inkshield: `PreventDamage(combatOnly = true, alsoToYou = true, onPrevented = CreateToken(count =
 *   preventedDamage(), …))`). On a prevent-all or [amount] shield over a single [target] it runs once
 *   for all the damage prevented at once, with the total — "for each 1 damage prevented this way, put
 *   a +1/+1 counter on that creature" (Brace for Impact). Any other shape with an [onPrevented] fails at resolution. It runs with the prevented
 *   amount bound as `DynamicAmount.ContextProperty(PREVENTED_DAMAGE_AMOUNT)` and the prevented source's
 *   controller reachable as `EffectTarget.ControllerOfTriggeringEntity`, with the shield's own card as
 *   the effect source. This is plain effect composition — Deflecting Palm reflects
 *   (`DealDamage(ControllerOfTriggeringEntity, preventedAmount)`); New Way Forward reflects and draws
 *   (`Composite(DealDamage(…), DrawCards(preventedAmount))`). Null = pure prevention.
 * @property gainLifeFromColors If non-empty, whenever damage from a source of one of these colors is
 *   prevented by this shield, the shield's controller gains that much life (Samite Ministration)
 * @property duration When the shield expires
 */
@SerialName("PreventDamageShield")
@Serializable
data class PreventDamageEffect(
    val target: EffectTarget = EffectTarget.Controller,
    val recipientGroup: GameObjectFilter? = null,
    val recipientGroupIncludesController: Boolean = false,
    val amount: DynamicAmount? = null,
    val scope: PreventionScope = PreventionScope.AllDamage,
    val direction: PreventionDirection = PreventionDirection.ToTarget,
    val sourceFilter: PreventionSourceFilter = PreventionSourceFilter.AnySource,
    val onPrevented: Effect? = null,
    val gainLifeFromColors: Set<Color> = emptySet(),
    val duration: Duration = Duration.EndOfTurn,
    /**
     * When false, the damage is **not** actually prevented — it is still dealt in full — but the
     * shield is still consumed and the [onPrevented] reaction still fires with the captured amount.
     * Models "the next time a source would deal damage to you, instead it still deals that damage
     * and ~ deals that much to its controller" (Eye for an Eye). Only meaningful with a
     * `Chosen` source filter + an [onPrevented] reaction; defaults to true (ordinary prevention).
     */
    val preventDamage: Boolean = true,
    /**
     * When true and [amount] is null, the shield prevents only the **next instance** of damage to
     * [target] from a covered source, then is consumed — from the chosen source (the Circle of
     * Protection family: "the next time … would deal damage to you this turn, prevent that
     * damage") or from the first source matching a [PreventionSourceFilter.Matching] filter (Circle
     * of Solace). When false (default), an amount-less chosen-source shield prevents **all** damage
     * from that source for its [duration] (Samite Ministration). This is orthogonal to which
     * sources are covered ([sourceFilter]) — set it explicitly rather than inferring it from the
     * filter. With [PreventionSourceFilter.Specific] an [amount] caps what the single instance
     * loses ("prevent X of that damage" — Power Leak); the shield is spent by that instance either way.
     */
    val nextInstanceOnly: Boolean = false,
    /**
     * With [nextInstanceOnly], prevent only **half** the instance, rounded down, instead of all of
     * it — Dark Sphere's "prevent half that damage, rounded down". The rest is dealt and the shield
     * is consumed either way, so a 1-damage instance halves to 0 prevented and still spends it.
     */
    val halvePreventedDamage: Boolean = false,
    /**
     * "You gain life equal to the damage prevented this way" (Chant of Vitu-Ghazi). Each time the
     * shield prevents damage, the shield's controller gains that much life — once per damage
     * event, so a combat damage step's simultaneous instances give one combined gain (the 2005
     * ruling: "you gain life each time that shield prevents 1 or more damage"). The amount is what
     * the shield *actually* prevented, never a precomputed total, so damage some other effect
     * prevented or replaced first gains nothing.
     *
     * Honoured by a targeted source shield ("prevent all damage target spell would deal this
     * turn", Hallow), by the source-side group shield — [PreventionSourceFilter.Matching] with
     * [PreventionDirection.FromTarget] and no [recipientGroup] ("prevent all damage that would be
     * dealt by creatures this turn") — and by the [amount] shield on a single [target] with
     * [PreventionSourceFilter.AnySource] ("prevent the next 3 damage that would be dealt to any
     * target this turn", Candles' Glow). The Samite Ministration colour-scoped cousin is
     * [gainLifeFromColors].
     */
    val gainLifeFromPrevented: Boolean = false,
    /**
     * Narrow the recipients to **players**: only damage that would be dealt to a player is
     * prevented, and damage to a creature, planeswalker or battle neither is prevented nor spends
     * the shield — "the next time target creature would deal combat damage to one or more players
     * this combat, prevent that damage" (Ria Ivor, Bane of Bladehold). Honoured by the
     * source-side prevent-and-react shield ([PreventionDirection.FromTarget] with an [onPrevented]
     * reaction), which also honours [scope] and [duration]; any other lowering rejects it rather
     * than prevent damage to the wrong recipients.
     */
    val toPlayersOnly: Boolean = false,
    /**
     * [amount] is one pool split among **all** of the spell or ability's targets, instead of a
     * shield on [target] — "prevent the next 5 damage that would be dealt this turn to any number of
     * targets, divided as you choose" (Angel of Salvation, Remedy, Embolden). The split is announced
     * with the targets, at least 1 each (CR 601.2d), like [DividedDamageEffect]'s; each target then
     * carries its own shield for its share, so a target that became illegal takes its share with it.
     * [target] is ignored. Only a [PreventionDirection.ToTarget] amount shield over
     * [PreventionSourceFilter.AnySource] divides; [scope] and [gainLifeFromPrevented] ride every share.
     */
    val dividedAmongTargets: Boolean = false
) : Effect {
    override val description: String = buildString {
        append("Prevent ")
        if (amount != null) {
            append("the next ${amount.description} ")
        } else {
            append("all ")
        }
        when (scope) {
            PreventionScope.CombatOnly -> append("combat damage ")
            PreventionScope.AllDamage -> append("damage ")
        }
        when {
            dividedAmongTargets -> append("that would be dealt to any number of targets, divided as you choose,")
            recipientGroup != null -> {
                append("that would be dealt to ")
                if (recipientGroupIncludesController) append("you and ")
                append(recipientGroup.description.replaceFirstChar { it.lowercase() })
            }
            direction == PreventionDirection.ToTarget -> append("that would be dealt to ${target.description}")
            direction == PreventionDirection.FromTarget -> {
                append("${target.description} would deal")
                if (toPlayersOnly) append(" to players")
            }
            else -> append("that would be dealt to and dealt by ${target.description}")
        }
        when (sourceFilter) {
            PreventionSourceFilter.AnySource -> {}
            is PreventionSourceFilter.Chosen -> {
                if (sourceFilter.eligible == GameObjectFilter.Any) {
                    append(" by a source of your choice")
                } else {
                    val quality = sourceFilter.eligible.description.replaceFirstChar { it.lowercase() }
                    val article = if (quality.firstOrNull()?.lowercaseChar() in listOf('a', 'e', 'i', 'o', 'u')) "an" else "a"
                    append(" by $article $quality source of your choice")
                }
            }
            is PreventionSourceFilter.Matching ->
                append(" by ${sourceFilter.filter.description.replaceFirstChar { it.lowercase() }}")
            is PreventionSourceFilter.Specific -> append(" by ${sourceFilter.source.description}")
            PreventionSourceFilter.TargetingRecipient -> append(" by spells or abilities that target it")
        }
        append(" this turn")
        onPrevented?.let { append(". When damage is prevented this way, ${it.description}") }
        if (gainLifeFromPrevented) append(". You gain life equal to the damage prevented this way")
        if (gainLifeFromColors.isNotEmpty()) {
            val colorList = gainLifeFromColors.joinToString(" or ") { it.displayName.lowercase() }
            append(". Whenever damage from a $colorList source is prevented this way this turn, you gain that much life")
        }
    }

    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        if (amount == null) return description
        // Undeterminable: [description] already renders the amount by name, so leave it as-is.
        val resolved = resolver(amount) ?: return description
        return description.replace(amount.description, resolved.toString())
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAmount = amount?.applyTextReplacement(replacer)
        val newFilter = sourceFilter.applyTextReplacement(replacer)
        val newOnPrevented = onPrevented?.applyTextReplacement(replacer)
        val newRecipientGroup = recipientGroup?.applyTextReplacement(replacer)
        val newLifeColors = gainLifeFromColors.replaceColorWords(replacer)
        return if (newAmount !== amount || newFilter !== sourceFilter || newOnPrevented !== onPrevented ||
            newRecipientGroup !== recipientGroup || newLifeColors != gainLifeFromColors
        ) {
            copy(
                amount = newAmount,
                sourceFilter = newFilter,
                onPrevented = newOnPrevented,
                recipientGroup = newRecipientGroup,
                gainLifeFromColors = newLifeColors,
            )
        } else {
            this
        }
    }
}

// =============================================================================
// Combat Effects
// =============================================================================

/**
 * Provoke effect: untap target creature and force it to block the source creature if able.
 * "You may have target creature defending player controls untap and block it if able."
 *
 * @property target The creature to provoke (untap and force to block)
 */
@SerialName("Provoke")
@Serializable
data class ProvokeEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "Target creature defending player controls untaps and blocks ${target.description} if able"
}

/**
 * Target creature must be blocked this turn.
 *
 * @property target The creature that must be blocked
 * @property allCreatures If true, ALL creatures able to block it must do so (Lure/Alluring Scent).
 *   If false, at least one creature must block it if able (Gaea's Protector).
 */
@SerialName("MustBeBlocked")
@Serializable
data class MustBeBlockedEffect(
    val target: EffectTarget,
    val allCreatures: Boolean = true,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String get() {
        val period = when (duration) {
            Duration.EndOfCombat -> "this combat"
            Duration.EndOfTurn -> "this turn"
            else -> duration.description
        }
        return if (allCreatures) "All creatures able to block ${target.description} $period do so"
            else "${target.description} must be blocked $period if able"
    }
}

/**
 * Force creatures to attack during target player's next turn.
 * Used for Taunt: "During target player's next turn, creatures that player controls attack you if able."
 */
@SerialName("Taunt")
@Serializable
data class TauntEffect(
    val target: EffectTarget = EffectTarget.PlayerRef(Player.TargetPlayer)
) : Effect {
    override val description: String =
        "During ${target.description}'s next turn, creatures they control attack you if able"
}

/**
 * Grant evasion to a group of creatures until end of turn.
 * "Black creatures you control can't be blocked this turn except by black creatures."
 * Used for Dread Charge.
 *
 * @property filter Which creatures gain the evasion
 * @property canOnlyBeBlockedByColor The color of creatures that can block them
 * @property duration How long the effect lasts
 */
@SerialName("GrantCantBeBlockedExceptByColor")
@Serializable
data class GrantCantBeBlockedExceptByColorEffect(
    val filter: GroupFilter,
    val canOnlyBeBlockedByColor: Color,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${filter.description} can't be blocked")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
        append(" except by ${canOnlyBeBlockedByColor.displayName.lowercase()} creatures")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCanOnlyBeBlockedByColor = replacer.replaceColor(canOnlyBeBlockedByColor)
        return if (newFilter !== filter || newCanOnlyBeBlockedByColor != canOnlyBeBlockedByColor)
            copy(filter = newFilter, canOnlyBeBlockedByColor = newCanOnlyBeBlockedByColor) else this
    }
}

/**
 * Grant "can't be blocked by creatures of the chosen color" to a target. Must
 * run inside a [com.wingedsheep.sdk.scripting.effects.ChooseColorThenEffect] —
 * the executor reads the chosen color from the effect context.
 */
@SerialName("GrantCantBeBlockedByChosenColor")
@Serializable
data class GrantCantBeBlockedByChosenColorEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} can't be blocked by creatures of the chosen color")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
    }
}

/**
 * Force a target creature to block a specific attacker this combat if able.
 * Unlike Provoke, this does NOT untap the target creature.
 * "Target creature defending player controls blocks this creature this combat if able."
 *
 * [attacker] is the creature that must be blocked. It defaults to [EffectTarget.Self] — the
 * ability's own source, which is the Avalanche Tusker shape ("blocks **it**", the attacking
 * permanent that carries the trigger). An ANY-bound trigger that fires off *another* attacker and
 * pins the blocker to that one instead passes [EffectTarget.TriggeringEntity]: Tolsimir, Midnight's
 * Light says "whenever a Wolf you control attacks … target creature an opponent controls blocks
 * **that Wolf** this combat if able", where the Wolf is the triggering entity and Tolsimir is the
 * source. Any creature the effect context can name works. The named creature need not be attacking
 * yet: an activated "blocks this creature this turn if able" (Sisters of Stone Death) may resolve
 * before attackers are declared, and the requirement is then read once it attacks — the
 * block-declaration validator ignores it while the named creature isn't attacking (CR 509.1c).
 *
 * [attacker] is only *referenced*, never affected, so when it is a spell target that has become
 * illegal by resolution the requirement still names it (CR 608.2b; Feral Contest: "the second
 * targeted creature is still affected by the blocking restriction") — unless it has changed zones
 * since it was chosen. An illegal [target] (the blocker) gets no requirement.
 *
 * @property target The creature forced to block
 * @property attacker The attacking creature that must be blocked (read as a reference)
 */
@SerialName("ForceBlock")
@Serializable
data class ForceBlockEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val attacker: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String = if (attacker == EffectTarget.Self) {
        "Target creature blocks ${target.description} this combat if able"
    } else {
        "${target.description} blocks ${attacker.description} this combat if able"
    }
}

/**
 * "[filter] attack each combat if able" for [duration] — Kardur, Doomscourge's "until your next
 * turn, creatures your opponents control attack each combat if able and attack a player other than
 * you if able" ([MustAttackDefender.PlayerOtherThanYou]).
 *
 * The durational, group-wide counterpart of the printed [com.wingedsheep.sdk.scripting.MustAttack]
 * static. A rule-modifying effect, so — like [CantAttackGroupEffect] — it reaches every creature
 * matching [filter] when attackers are declared, including ones that arrived after it resolved
 * (CR 611.2c). [MarkMustAttackEffect] is the per-object sibling: it marks the creatures it names
 * and never reaches a later one. "You" in the filter and in [defender] is the effect's controller,
 * fixed when it resolves.
 *
 * [MustAttackDefender.Source] names the effect's source permanent as the defender — Gideon Jura's
 * "+2: During target opponent's next turn, creatures that player controls attack Gideon Jura if
 * able" is `MustAttackGroup(<creatures target opponent controls>, MustAttackDefender.Source,
 * Duration.DuringAffectedPlayersNextTurn)`.
 *
 * [Duration.DuringAffectedPlayersNextTurn] keys the window to the one player whose creatures
 * [filter] names — "creatures that player controls" — so the filter's controller predicate must
 * name a single player bound at resolution (target player or opponent, triggering player, or a
 * referenced player). The effect lies dormant until that player's next turn begins and ends at
 * that turn's cleanup.
 *
 * [MustAttackDefender.EnchantedCreatureController] names a player through an attached source, which
 * a resolved effect doesn't have, so it isn't accepted here.
 */
@SerialName("MustAttackGroup")
@Serializable
data class MustAttackGroupEffect(
    val filter: GroupFilter,
    val defender: MustAttackDefender = MustAttackDefender.Any,
    val duration: Duration = Duration.EndOfTurn,
    /** A particular player the whole group must attack, resolved once as the rule is created. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val namedPlayer: EffectTarget? = null
) : Effect {
    init {
        require(defender != MustAttackDefender.EnchantedCreatureController && defender != MustAttackDefender.OpponentWithMostLife && defender != MustAttackDefender.NotedPlayer) {
            "MustAttackGroupEffect can't name enchanted creature's controller"
        }
        require(duration != Duration.DuringAffectedPlayersNextTurn || namesOnePlayer(filter)) {
            "MustAttackGroupEffect during that player's next turn needs a filter naming that player's creatures"
        }
    }

    override val description: String = defender.describe(filter.description).let { requirement ->
        if (duration.description.isEmpty()) requirement
        else "${duration.description.replaceFirstChar { it.uppercase() }}, ${requirement.replaceFirstChar { it.lowercase() }}"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }

    private companion object {
        fun namesOnePlayer(filter: GroupFilter): Boolean = when (val controller = filter.baseFilter.controllerPredicate) {
            ControllerPredicate.ControlledByTargetPlayer,
            ControllerPredicate.ControlledByTargetOpponent,
            ControllerPredicate.ControlledByTriggeringPlayer -> true
            // Only a player fixed when the effect resolves can key the window.
            is ControllerPredicate.ControlledByReferencedPlayer -> when (val target = controller.target) {
                is EffectTarget.SpecificEntity, is EffectTarget.ContextTarget,
                is EffectTarget.BoundVariable, is EffectTarget.PipelineTarget -> true
                is EffectTarget.PlayerRef -> target.player in setOf(
                    Player.TargetPlayer, Player.TargetOpponent, Player.TriggeringPlayer,
                    Player.ChosenOpponent, Player.ChosenPlayer
                )
                else -> false
            }
            else -> false
        }
    }
}

/**
 * All creatures matching a filter can't attack for [duration].
 * Used for Meekstone, Silent Arbiter, Propaganda-style effects.
 *
 * Creates a floating effect that dynamically applies to all creatures matching the filter,
 * including those entering the battlefield after the effect resolves (Rule 611.2c).
 *
 * @property filter Which creatures can't attack (e.g., GroupFilter.AllCreaturesOpponentsControl)
 * @property duration How long the restriction lasts
 * @property exceptCollection A pipeline collection whose creatures may still attack ("other creatures
 *   can't attack", Oracle en-Vec)
 * @property duringTurnOf The player whose turn a [Duration.DuringAffectedPlayersNextTurn] waits for
 */
@SerialName("CantAttackGroup")
@Serializable
data class CantAttackGroupEffect(
    val filter: GroupFilter,
    val duration: Duration = Duration.EndOfTurn,
    val exceptCollection: String? = null,
    val duringTurnOf: EffectTarget? = null
) : Effect {
    override val description: String = buildString {
        append(filter.description)
        if (exceptCollection != null) append(" other than the chosen ones")
        append(" can't attack ${duration.asWindow()}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * "Attacking doesn't cause [filter] creatures to tap" for [duration] — Johan's "attacking doesn't
 * cause creatures you control to tap this combat if Johan is untapped".
 *
 * Not vigilance: the affected creatures gain no ability (CR 702.20a makes vigilance a static ability a
 * "loses all abilities" effect removes, and a "creatures with vigilance" count must not see these).
 * It is a rule-modifying effect, so — like [CantAttackGroupEffect] — it applies to every creature
 * matching [filter] when attackers are declared, including ones that arrived after it resolved
 * (CR 611.2c). It is read at the one place declaring attackers taps them, next to the vigilance check.
 *
 * @property filter Which creatures don't tap to attack (e.g. creatures you control)
 * @property duration How long it lasts — Johan's is [Duration.EndOfCombat]
 * @property condition When non-null, the effect only applies while it holds, re-asked when
 *   attackers are declared — Johan's "if Johan is untapped" is `Conditions.SourceMatches(GameObjectFilter.Any.untapped().onBattlefield())`,
 *   whose source is the permanent that created the effect.
 */
@SerialName("AttacksWithoutTappingGroup")
@Serializable
data class AttacksWithoutTappingGroupEffect(
    val filter: GroupFilter,
    val duration: Duration = Duration.EndOfCombat,
    val condition: Condition? = null
) : Effect {
    override val description: String = buildString {
        append("attacking doesn't cause ${filter.description} to tap")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
        // Condition descriptions usually carry their own "if" ("if this is untapped").
        condition?.description?.let { append(if (it.startsWith("if ")) " $it" else " if $it") }
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        val newCondition = condition?.applyTextReplacement(replacer)
        return if (newFilter === filter && newCondition === condition) this
        else copy(filter = newFilter, condition = newCondition)
    }
}

/**
 * All creatures matching a filter can't block this turn.
 * Used for Barrage of Boulders: "creatures can't block this turn."
 *
 * Unlike CantBlockTargetCreaturesEffect which operates on targeted creatures,
 * this applies to all creatures matching a filter on the battlefield at resolution.
 *
 * @property filter Which creatures can't block (e.g., GroupFilter.AllCreatures)
 * @property duration How long the restriction lasts
 */
@SerialName("CantBlockGroup")
@Serializable
data class CantBlockGroupEffect(
    val filter: GroupFilter,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "${filter.description} can't block this turn"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * All creatures matching a filter block this turn if able — Brutal Hordechief's "creatures your
 * opponents control block this turn if able".
 *
 * The durational, group-wide counterpart of the printed [com.wingedsheep.sdk.scripting.MustBlock]
 * static (Grand Melee), and the group sibling of [MarkMustBlockEffect], which marks one
 * creature and never reaches a later one. A rule-modifying effect, so — like [CantBlockGroupEffect]
 * — it binds every creature matching [filter] when blockers are declared, including ones that
 * arrived after it resolved (Rule 611.2c). "You" in [filter] is the effect's controller, fixed when
 * it resolves.
 *
 * @property filter Which creatures must block (e.g., GroupFilter.AllCreaturesOpponentsControl)
 * @property duration How long the requirement lasts
 */
@SerialName("MustBlockGroup")
@Serializable
data class MustBlockGroupEffect(
    val filter: GroupFilter,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    // GroupFilter's generic description ("all an opponent controls creatures") reads badly as a
    // sentence subject, and this text becomes the ability's button label — name the common groups.
    override val description: String = when (filter) {
        GroupFilter.AllCreatures -> "creatures"
        GroupFilter.AllCreaturesYouControl -> "creatures you control"
        GroupFilter.AllCreaturesOpponentsControl -> "creatures your opponents control"
        else -> filter.description
    }.let { group ->
        if (duration == Duration.EndOfTurn || duration.description.isEmpty()) "${group.replaceFirstChar { it.uppercase() }} block this turn if able"
        else "${duration.description.replaceFirstChar { it.uppercase() }}, $group block each combat if able"
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * All creatures matching a filter can't be blocked this turn.
 * Used for Jace, Arcane Strategist's −7: "Creatures you control can't be blocked this turn."
 *
 * The group sibling of granting [com.wingedsheep.sdk.core.AbilityFlag.CANT_BE_BLOCKED] to one
 * creature. "Can't be blocked" changes no characteristic, so per Rule 611.2c the affected set is
 * not locked in at resolution: a creature that matches later in the turn (cast with haste, a
 * crewed Vehicle, one you gain control of) can't be blocked either. "You" in [filter] stays the
 * controller of the resolving spell or ability, even after its source leaves the battlefield.
 *
 * @property filter Which creatures can't be blocked (e.g., GroupFilter.AllCreaturesYouControl)
 * @property duration How long the evasion lasts
 */
@SerialName("CantBeBlockedGroup")
@Serializable
data class CantBeBlockedGroupEffect(
    val filter: GroupFilter,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "${filter.description} can't be blocked this turn"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newFilter = filter.applyTextReplacement(replacer)
        return if (newFilter !== filter) copy(filter = newFilter) else this
    }
}

/**
 * Grant a creature an evasion restriction until end of turn: it "can't be blocked except by
 * creatures matching [blockerFilter]." The one-shot, floating-effect counterpart to the static
 * [com.wingedsheep.sdk.scripting.CantBeBlockedExceptBy] ability (and the filter-based sibling of
 * [GrantCantBeBlockedExceptByColorEffect], which is restricted to a single color).
 *
 * Resolves through the same projected `cantBeBlockedExceptByFilters` channel the static ability
 * uses, so the existing block-evasion rule enforces it for free. Used by Resilient Roadrunner
 * ("{3}: This creature can't be blocked this turn except by creatures with haste.") and any
 * future activated/triggered grant that names a blocker filter.
 *
 * For multi-target spells, wrap in ForEachTargetEffect with EffectTarget.ContextTarget(0).
 *
 * @property target The creature that gains the restriction
 * @property blockerFilter Only creatures matching this filter may block the target
 * @property duration How long the restriction lasts
 */
@SerialName("GrantCantBeBlockedExceptBy")
@Serializable
data class GrantCantBeBlockedExceptByEffect(
    val target: EffectTarget,
    val blockerFilter: GameObjectFilter,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = buildString {
        append("${target.description} can't be blocked")
        if (duration.description.isNotEmpty()) append(" ${duration.description}")
        append(" except by ${blockerFilter.description}")
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newBlockerFilter = blockerFilter.applyTextReplacement(replacer)
        return if (newBlockerFilter === blockerFilter) this else copy(blockerFilter = newBlockerFilter)
    }
}

/**
 * Target creature can't block this turn — either at all, or only [attacker].
 *
 * For multi-target spells, wrap in ForEachTargetEffect with EffectTarget.ContextTarget(0).
 *
 * @property target The creature that can't block
 * @property attacker When set, the restriction is *pairwise*: [target] may still block anything
 *   else, it just can't block this one creature ("target creature can't block this creature this
 *   turn" — Screeching Griffin, where [attacker] is [EffectTarget.Self]). The mirror of
 *   `MustBlockSpecificAttacker` (provoke) on the restriction side. Null (the default) is the
 *   blanket "can't block at all" the card pool spells far more often.
 * @property duration How long the restriction lasts
 */
@SerialName("CantBlockTargetCreatures")
@Serializable
data class CantBlockEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn,
    val attacker: EffectTarget? = null
) : Effect {
    override val description: String =
        if (attacker == null) "${target.description} can't block this turn"
        else "${target.description} can't block ${attacker.description} this turn"
}

/**
 * Target creature can't attack this turn.
 *
 * @property target The creature that can't attack
 * @property duration How long the restriction lasts
 */
@SerialName("CantAttack")
@Serializable
data class CantAttackEffect(
    val target: EffectTarget,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "${target.description} can't attack this turn"
}

/**
 * Remove a creature from combat.
 * Removes all combat-related components (attacking, blocking, blocked, damage assignment).
 * Also cleans up any blockers that were blocking the removed creature.
 * Used for Gustcloak creatures: "you may untap it and remove it from combat."
 *
 * @property unblockSoleBlockedAttackers When true, any attacker the target was sole blocker
 *   of becomes unblocked — its `BlockedComponent` and damage-assignment components are
 *   cleared. Defaults to false (modern CR 509.1h: a blocked creature stays blocked even if
 *   all blockers leave combat). Set to true for cards like Ydwen Efreet whose oracle text
 *   explicitly overrides 509.1h: "Creatures it was blocking that had become blocked by only
 *   this creature this combat become unblocked."
 */
@SerialName("RemoveFromCombat")
@Serializable
data class RemoveFromCombatEffect(
    val target: EffectTarget,
    val unblockSoleBlockedAttackers: Boolean = false
) : Effect {
    override val description: String = buildString {
        append("Remove ${target.description} from combat")
        if (unblockSoleBlockedAttackers) {
            append(". Creatures it was blocking that had become blocked by only this creature ")
            append("this combat become unblocked")
        }
    }
}

/**
 * Mark a creature as required to attack if able, for the [window] named — "target creature
 * attacks this turn if able", "that creature attacks during its controller's next combat phase
 * if able" (Sizzling Soloist) or "… attacks Gideon during its controller's next turn if able"
 * (Gideon, Battle-Forged). It marks only the objects it names; a group requirement that must
 * also reach creatures arriving later ("creatures your opponents control attack … if able",
 * CR 611.2c) is [MustAttackGroupEffect].
 *
 * The requirement is on the creature, not on any effect source: it survives the source leaving
 * the battlefield. With no [defender] it doesn't care which defender the creature attacks.
 *
 * [defender] names the **defender** the creature must attack: a player — "a token that's a copy of
 * this card that attacks that opponent this turn if able" (encore, CR 702.141a) — or a planeswalker —
 * "target creature an opponent controls attacks Gideon during its controller's next turn if able"
 * (Gideon, Battle-Forged, usually [EffectTarget.Self]). The creature is then bound only while it
 * could attack that defender at no cost (CR 508.1d): attacking anything else (a named player's
 * planeswalker or battle, another player) breaks the requirement; if it can't attack that defender
 * at all (the player has left the game, the planeswalker has left the battlefield or stopped being
 * a planeswalker, a "can't attack you" effect protects them), it is under no requirement and may
 * attack anyone or not attack. Only [MustAttackWindow.ControllersNextCombat] takes no defender.
 *
 * @property target The creature to mark (typically EffectTarget.IterationEntity within ForEachInGroup)
 * @property window How long the requirement binds — see [MustAttackWindow].
 * @property defender The player or planeswalker it must attack, resolved when the effect resolves;
 *   null for any defender.
 */
@SerialName("MarkMustAttack")
@Serializable
data class MarkMustAttackEffect(
    val target: EffectTarget = EffectTarget.Self,
    val window: MustAttackWindow = MustAttackWindow.ThisTurn,
    val defender: EffectTarget? = null
) : Effect {
    init {
        require(defender == null || window != MustAttackWindow.ControllersNextCombat) {
            "MarkMustAttackEffect names no defender for MustAttackWindow.$window"
        }
    }

    override val description: String = buildString {
        append("${target.description} attacks ")
        if (defender != null) append("${defender.description} ")
        append("${window.phrase} if able")
    }
}

/** When a [MarkMustAttackEffect] requirement binds. */
@Serializable
enum class MustAttackWindow(val phrase: String) {
    /** Every combat of the current turn; gone in the cleanup step. */
    ThisTurn("this turn"),

    ThroughYourNextTurn("until the end of your next turn"),

    /**
     * Only the combat phase in progress ("attacks this combat if able", Boros Battleshaper); gone
     * when that combat phase ends, so an extra combat phase later in the turn is not bound.
     */
    ThisCombat("this combat"),

    /**
     * The next combat phase of the creature's controller — the one in progress counts only if
     * attackers haven't been declared in it yet. The requirement ends with that combat phase
     * whether or not the creature could attack, and lasts across turns until it comes.
     */
    ControllersNextCombat("during its controller's next combat phase"),

    /**
     * Every combat of the next turn of whoever controls the creature when that turn begins (Gideon,
     * Battle-Forged). The requirement waits across turns — through a change of control, to the new
     * controller's next turn — and a mark landing during its controller's own turn waits for that
     * player's following turn. It ends with that turn's cleanup.
     */
    ControllersNextTurn("during its controller's next turn")
}

/**
 * Mark a creature as required to block if able for [duration] — "target creature blocks this turn
 * if able" (Culvert Ambusher, [Duration.EndOfTurn]) or "… blocks this combat if able" (Boros
 * Battleshaper, [Duration.EndOfCombat], which an extra combat phase later in the turn doesn't inherit).
 *
 * The blocking mirror of [MarkMustAttackEffect], and the *unrestricted* sibling of
 * [ForceBlockEffect]: this requires the creature to block **some** attacker, not a named one, and
 * the ability's source need not be attacking (or even be a creature). It is the one-shot,
 * per-object form of the static [com.wingedsheep.sdk.scripting.MustBlock] (Grand Melee) — both
 * project the same "must block" requirement that the block-declaration validator enforces.
 *
 * Only a *requirement*, never a guarantee (CR 509.1c): a creature that is tapped, that can't block,
 * or whose every possible block is illegal simply doesn't block, and its controller is never forced
 * to pay a cost associated with blocking.
 *
 * @property target The creature to mark (typically `EffectTarget.ContextTarget(0)` — the ability's target)
 * @property duration How long the requirement binds.
 */
@SerialName("MarkMustBlock")
@Serializable
data class MarkMustBlockEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String = "${target.description} blocks ${
        when (duration) {
            Duration.EndOfTurn -> "this turn"
            Duration.EndOfCombat -> "this combat"
            else -> duration.description
        }
    } if able"
}

/**
 * Goad a target creature (CR 701.15).
 *
 * Until the goader's next turn, the targeted creature is goaded: it attacks each
 * combat if able and attacks a player other than the goader if able. Multiple
 * players can goad the same creature — each adds a separate "attack a player other
 * than that goader" requirement (CR 701.15c). A player goading a creature they've
 * already goaded does nothing (CR 701.15d). The goaded designation is neither an
 * ability nor part of the permanent's copiable values (CR 701.15b).
 *
 * The goader of record is the controller of this effect at resolution; the engine
 * captures it via `EffectContext.controllerId`.
 *
 * @property target The creature being goaded (typically [EffectTarget.ContextTarget] 0
 *   when paired with a TargetCreature requirement).
 */
@SerialName("Goad")
@Serializable
data class GoadEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    /** Pipeline output containing the target only when this player newly goaded it. */
    val storeGoadedAs: String? = null,
    val remove: Boolean = false,
    val duration: Duration = Duration.UntilYourNextTurn
) : Effect {
    init {
        require(duration == Duration.UntilYourNextTurn || duration == Duration.Permanent)
    }
    override val description: String = when {
        remove -> "${target.description} is no longer goaded"
        duration == Duration.Permanent -> "Goad ${target.description} for the rest of the game"
        else -> "Goad ${target.description}"
    }
}

/**
 * Let a creature attack this turn as though it didn't have defender.
 * Adds a transient marker the attack-restriction rules honor, cleaned up at end of turn.
 *
 * This is the activated/temporary counterpart to the static [CanAttackDespiteDefender]
 * ability: cards like Krotiq Nestguard ("{2}{G}: This creature can attack this turn as
 * though it didn't have defender.") grant the permission for one turn rather than
 * permanently.
 *
 * @property target The creature gaining the permission (typically EffectTarget.Self).
 */
@SerialName("CanAttackDespiteDefenderThisTurn")
@Serializable
data class CanAttackDespiteDefenderThisTurnEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String =
        "${target.description} can attack this turn as though it didn't have defender"
}

/**
 * Controls when a [RedirectNextDamageEffect] shield is used up. Only meaningful when [amount] is
 * `null`; a capacity-limited shield (`amount != null`) is always used up once its capacity reaches 0.
 * See CR 510.2 (combat damage is dealt simultaneously) and CR 614.9 (redirection effects).
 */
@Serializable
enum class RedirectScope {
    /**
     * Used up after redirecting the next single instance of damage (one source → one recipient).
     * "The next time a source of your choice would deal damage to you…" (Beacon of Destiny).
     */
    NEXT_INSTANCE,

    /**
     * Used up after redirecting every instance of damage dealt in the next *simultaneous moment* —
     * e.g. all combat damage dealt in one combat damage step (CR 510.2). The shield catches the whole
     * batch, then is consumed once. "The next time damage would be dealt to X and/or you…" (Glarecaster).
     */
    NEXT_BATCH,

    /**
     * Never self-consumed; redirects every applicable instance until the shield's [Duration] expires.
     * "All damage that would be dealt to it this turn…" (Karona's Zealot).
     */
    CONTINUOUS,
}

/**
 * Swap what two blocking creatures are blocking — Sorrow's Path's "if each of those creatures could
 * block all creatures that the other is blocking, remove both of them from combat. Each one then
 * blocks all creatures the other was blocking."
 *
 * Both targets must still be blocking creatures controlled by the same *opponent* of the
 * activating player when this resolves — the printed line allows neither a split pair nor your
 * own blockers — and the swap only happens if it would be **legal both ways**: each creature is
 * checked against every attacker it is about to block, through the same evasion rules that govern
 * a normal block declaration. A creature that couldn't have blocked a flier by declaring can't be
 * handed one here either. When the check fails the effect does nothing, which is the printed
 * behaviour and most of this card's reputation.
 *
 * [CombatDeclaration.ATTACKERS] instead exchanges which of two blocked attackers each
 * blocker is blocking (General Jarkeld). Blockers already on both stay on both. Neither
 * creature stops attacking or blocking and no second declaration takes place.
 */
@SerialName("SwapBlockingAssignments")
@Serializable
data class SwapBlockingAssignmentsEffect(
    val targets: CombatDeclaration = CombatDeclaration.BLOCKERS
) : Effect {
    override val description: String = when (targets) {
        CombatDeclaration.BLOCKERS ->
            "If each of those creatures could block all creatures that the other is blocking, remove " +
                "both of them from combat. Each one then blocks all creatures the other was blocking"
        CombatDeclaration.ATTACKERS ->
            "If each of those creatures could be blocked by all creatures blocking the other, each creature " +
                "blocking exactly one of them stops blocking it and is blocking the other"
    }
}

/**
 * Redirect damage that would be dealt to the protected targets (or a filtered class) for a duration.
 * "The next time damage would be dealt to [protected targets] this turn,
 *  that damage is dealt to [redirectTo] instead" (Glarecaster); "until your next turn, all damage that
 *  would be dealt to creatures you control is dealt to that creature instead" (Ascent of the Worthy).
 *
 * @property protectedTargets The entities protected by this redirection shield (e.g., Self + Controller)
 * @property redirectTo The target that will receive the redirected damage (chosen at activation)
 * @property amount If set, only redirect up to this much damage ("the next 1 damage", Hazduhr the
 *   Abbot's "the next X damage"), evaluated once as the shield is made. Null = redirect all.
 * @property scope When the shield is used up (only meaningful when [amount] is null). See [RedirectScope].
 * @property protectedFilter Protect every permanent matching this filter, in addition to any
 *   [protectedTargets] — Blood of the Martyr's "any creature" ([GameObjectFilter.Creature]),
 *   Ascent of the Worthy's "creatures you control" (`Creature.youControl()`, "you" being the
 *   shield's controller), Gideon's Sacrifice's "you and permanents you control" (`Controller`
 *   listed, `Permanent.youControl()` filtered). Matched against projected state at damage time,
 *   so permanents that arrive later are covered, a player only when listed, and damage already
 *   headed for [redirectTo] stays there. Null = protect [protectedTargets] alone.
 * @property duration How long the shield lasts — "this turn" ([Duration.EndOfTurn], the default)
 *   or "until your next turn" ([Duration.UntilYourNextTurn], Ascent of the Worthy).
 * @property fromSource Redirect only damage dealt by this one object — "all damage that would be
 *   dealt to you this turn by target attacking creature" (Shimian Night Stalker). Resolved to that
 *   *object* at resolution (CR 400.7: the same card returning later is a different source). With
 *   [fromSource] set, an empty [protectedTargets] means **any recipient** — "all damage that would
 *   be dealt this turn by target sorcery spell is dealt to that spell's controller instead"
 *   (Reverberation). Null = damage from every source.
 * @property sourceFilter Redirect only damage whose source matches this filter **when the damage
 *   would be dealt** — a class of sources, unlike [fromSource]'s one object. Kjeldoran Royal Guard's
 *   "all combat damage that would be dealt to you by unblocked creatures this turn" is
 *   `GameObjectFilter.Creature.unblocked()`: activated before blockers, it still catches the
 *   creatures that end up unblocked. "You" in the filter is the shield's controller. Null = any source.
 * @property damageType Redirect only combat ([DamageType.Combat]) or only noncombat damage.
 *   [DamageType.Any] (the default) redirects both.
 */
@SerialName("RedirectNextDamage")
@Serializable
data class RedirectNextDamageEffect(
    val protectedTargets: List<EffectTarget>,
    val redirectTo: EffectTarget,
    val amount: DynamicAmount? = null,
    val scope: RedirectScope = RedirectScope.NEXT_INSTANCE,
    val protectedFilter: GameObjectFilter? = null,
    /**
     * Make the redirection a **"you may"** (Blood of the Martyr) instead of a mandatory replacement.
     * The shield's controller is asked once per damage instance the shield could catch, before any
     * of that damage is dealt, and answers for each instance separately — so a board-wide sweep can
     * be soaked up for one creature and declined for the next.
     *
     * A path that deals damage without going through the choice pre-pass treats the shield as
     * **declined** rather than redirecting silently; see
     * `com.wingedsheep.engine.handlers.effects.damage.OptionalDamageRedirect`.
     */
    val optional: Boolean = false,
    val fromSource: EffectTarget? = null,
    val duration: Duration = Duration.EndOfTurn,
    val sourceFilter: GameObjectFilter? = null,
    val damageType: DamageType = DamageType.Any
) : Effect {
    override fun runtimeDescription(resolver: (DynamicAmount) -> Int?): String {
        val capacity = amount ?: return description
        return resolver(capacity)?.let { description.replaceFirst(capacity.description, it.toString()) } ?: description
    }

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val capacity = amount?.applyTextReplacement(replacer)
        val recipients = protectedFilter?.applyTextReplacement(replacer)
        val sources = sourceFilter?.applyTextReplacement(replacer)
        if (capacity === amount && recipients === protectedFilter && sources === sourceFilter) return this
        return copy(amount = capacity, protectedFilter = recipients, sourceFilter = sources)
    }

    override val description: String = buildString {
        append(if (scope == RedirectScope.CONTINUOUS) "All " else "The next ")
        if (amount != null) append("${amount.description} ")
        if (damageType != DamageType.Any) append("${damageType.description} ")
        val recipients = when {
            protectedFilter != null -> (protectedTargets.map { it.description } +
                protectedFilter.pluralPermanentDescription).joinToString(" and ")
            protectedTargets.isEmpty() -> null
            else -> protectedTargets.joinToString(" and/or ") { it.description }
        }
        append("damage that would be dealt")
        if (recipients != null) append(" to $recipients")
        append(if (duration == Duration.EndOfTurn) " this turn" else " ${duration.description}")
        if (fromSource != null) append(" by ${fromSource.description}")
        if (sourceFilter != null) append(" by ${sourceFilter.pluralPermanentDescription}")
        if (optional) {
            append(" may be dealt to ${redirectTo.description} instead")
        } else {
            append(" is dealt to ${redirectTo.description} instead")
        }
    }
}

/**
 * Grant a creature "can't attack or block unless its controller pays {X} for each [creature type]
 * on the battlefield" until end of turn.
 * Used for Whipgrass Entangler and similar effects.
 *
 * @property target The creature gaining the restriction
 * @property creatureType The creature type to count (e.g., "Cleric")
 * @property manaCostPer The mana cost per creature of that type (e.g., "{1}")
 * @property duration How long the restriction lasts
 */
@SerialName("GrantAttackBlockTaxPerCreatureType")
@Serializable
data class GrantAttackBlockTaxPerCreatureTypeEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val creatureType: String,
    val manaCostPer: String,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String =
        "Target creature gains \"This creature can't attack or block unless its controller pays $manaCostPer for each $creatureType on the battlefield.\""

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newType = replacer.replaceCreatureType(creatureType)
        return if (newType != creatureType) copy(creatureType = newType) else this
    }
}

/**
 * Redirect a creature's combat damage to its controller.
 * "The next time [creature] would deal combat damage this turn,
 *  it deals that damage to you instead."
 * Used for Goblin Psychopath and similar coin-flip combat redirection.
 *
 * Creates a floating effect that is consumed after the first combat damage event.
 *
 * @property target The creature whose combat damage is redirected (typically Self)
 */
/**
 * Grant a keyword to all attacking creatures that were blocked by the target creature.
 * "Creatures that were blocked by that creature this combat gain [keyword] until end of turn."
 * Used for Ride Down and similar combat tricks that destroy a blocker and grant abilities
 * to the attackers it was blocking.
 *
 * @property target The blocking creature whose blocked attackers receive the keyword
 * @property keyword The keyword to grant (e.g., "TRAMPLE")
 * @property duration How long the keyword lasts
 */
@SerialName("GrantKeywordToAttackersBlockedBy")
@Serializable
data class GrantKeywordToAttackersBlockedByEffect(
    val target: EffectTarget,
    val keyword: String,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    override val description: String =
        com.wingedsheep.sdk.scripting.util.describeKeywordGrant(
            "Creatures that were blocked by ${target.description}", keyword, plural = true
        ) + " ${duration.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newKeyword = replaceKeywordText(keyword, replacer)
        return if (newKeyword != keyword) copy(keyword = newKeyword) else this
    }
}

@SerialName("RedirectCombatDamageToController")
@Serializable
data class RedirectCombatDamageToControllerEffect(
    val target: EffectTarget = EffectTarget.Self
) : Effect {
    override val description: String =
        "The next time ${target.description} would deal combat damage this turn, it deals that damage to you instead"
}

/**
 * Suspect the target (CR 701.60) — the whole mechanic in one effect: the named "suspected"
 * designation, plus the menace and "this creature can't block" it carries for as long as it stays
 * suspected.
 *
 * **Why one effect and not a composite of three.** All three halves exist *because* the creature is
 * suspected, so anything that can stop a creature from becoming suspected has to stop all three at
 * once — "can't become suspected" ([com.wingedsheep.sdk.core.AbilityFlag.CANT_BECOME_SUSPECTED],
 * Airtight Alibi) and the CR 701.60d "already suspected" no-op alike. Split across three effects
 * there is no single place to ask the question: gating the designation alone would leave a creature
 * that isn't suspected but still has menace and can't block, and gating the riders separately would
 * wrongly suppress menace or can't-block arriving from an unrelated source. The engine's executor
 * applies the three layer modifications under one shared timestamp, so Rule 613 still sees them as
 * a single application and [RemoveSuspectedEffect] can still lift them as one bundle.
 *
 * Duration defaults to Permanent: a suspected creature stays suspected until it changes zones or an
 * effect un-suspects it (CR 701.60a). Suspect is not a copiable value.
 */
@SerialName("Suspect")
@Serializable
data class SuspectEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0),
    val duration: Duration = Duration.Permanent
) : Effect {
    override val description: String = "${target.description} becomes suspected"
}

/**
 * "It's no longer suspected" (CR 701.60c) — the inverse of the whole suspect bundle.
 *
 * Undoes a [SuspectEffect] *application* in full: the named designation, the menace grant and the
 * "can't block" restriction all go away together, because all three exist only for as long as the
 * creature is suspected. Menace or can't-block from any *other* source is untouched —
 * un-suspecting is not "lose menace".
 *
 * A no-op on a creature that isn't suspected. Suspect is not a copiable value and has no duration,
 * so this is the only way the designation ever comes off a permanent that stays on the battlefield.
 *
 * Used by MKM's Absolving Lammasu ("all suspected creatures are no longer suspected"), and by the
 * "you may have it become no longer suspected" riders (Airtight Alibi, Deadly Complication).
 */
@SerialName("RemoveSuspected")
@Serializable
data class RemoveSuspectedEffect(
    val target: EffectTarget = EffectTarget.ContextTarget(0)
) : Effect {
    override val description: String = "${target.description} is no longer suspected"
}

/**
 * Establish a blocking relationship during resolution, without declaring blockers.
 *
 * [entering] is the "put onto the battlefield blocking" form (CR 509.4): pair it with the effect that
 * just created [blocker] ("create a token that's blocking that creature" — Brimaz, King of Oreskos).
 * Such a creature is blocking but never "blocked", so its own blocks / blocks-a-creature triggers
 * don't fire (CR 509.3a-b) and it is not recorded as having blocked; the attacker's becomes-blocked
 * triggers still do (CR 509.3c-d).
 */
@SerialName("BecomeBlocking")
@Serializable
data class BecomeBlockingEffect(
    val blocker: EffectTarget,
    val attacker: EffectTarget,
    val entering: Boolean = false,
) : Effect {
    override val description: String =
        if (entering) "${blocker.description} enters blocking ${attacker.description}"
        else "${blocker.description} blocks ${attacker.description}"
}

/** CR 509.1h: the attacker becomes blocked without any creature blocking it. */
@Serializable
@SerialName("BecomeBlocked")
data class BecomeBlockedEffect(val attacker: EffectTarget) : Effect {
    override val description: String = "${attacker.description} becomes blocked"
}

/** Restrict blockers to a remembered collection of objects or a current characteristic filter. */
@Serializable
@SerialName("GrantCantBeBlockedExceptByCollection")
data class GrantCantBeBlockedExceptByCollectionEffect(
    val target: EffectTarget,
    val collection: String,
    val alternativeFilter: GameObjectFilter,
    val duration: Duration
) : Effect {
    override val description: String = "Can't be blocked except by the chosen creatures or ${alternativeFilter.description}"

    override fun applyTextReplacement(replacer: TextReplacer): Effect {
        val newAlternativeFilter = alternativeFilter.applyTextReplacement(replacer)
        return if (newAlternativeFilter === alternativeFilter) this else copy(alternativeFilter = newAlternativeFilter)
    }
}

/** What does the targeting that [ProhibitTargetingEffect] rules out. */
@Serializable
enum class TargetingKind(val description: String) {
    SPELLS("spells"),
    ACTIVATED_ABILITIES("activated abilities")
}

/**
 * Players and permanents can't be the targets of the named [kinds] for [duration] (Peace Talks).
 * A rule about the game rather than a grant: it covers permanents that enter later, and unlike
 * [GrantShroudEffect] it leaves triggered abilities free to target.
 *
 * @property duration [Duration.EndOfTurn] or [Duration.EndOfNextTurn].
 */
@Serializable
@SerialName("ProhibitTargeting")
data class ProhibitTargetingEffect(
    val kinds: Set<TargetingKind>,
    val duration: Duration = Duration.EndOfTurn
) : Effect {
    init {
        require(kinds.isNotEmpty()) { "ProhibitTargeting needs at least one kind" }
        require(duration == Duration.EndOfTurn || duration == Duration.EndOfNextTurn) {
            "ProhibitTargeting supports EndOfTurn and EndOfNextTurn, not $duration"
        }
    }
    override val description: String =
        "Players and permanents can't be the targets of ${kinds.joinToString(" or ") { it.description }} ${duration.asWindow()}"
}

/** "can't attack *this turn*" — a duration as a prohibition phrases it. */
private fun Duration.asWindow(): String = when (this) {
    Duration.EndOfTurn -> "this turn"
    Duration.EndOfNextTurn -> "this turn and next turn"
    else -> description
}

/** The effect controller reselects what [target] is attacking. Attack declarations stay unchanged. */
@Serializable
@SerialName("ReselectAttackDefender")
data class ReselectAttackDefenderEffect(
    val target: EffectTarget,
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val assignment: AttackAssignment = AttackAssignment.RESELECT,
    /** A previously chosen player. Omit to choose a new defender during resolution. */
    @OptIn(kotlinx.serialization.ExperimentalSerializationApi::class)
    @kotlinx.serialization.EncodeDefault(kotlinx.serialization.EncodeDefault.Mode.NEVER)
    val defender: EffectTarget? = null,
) : Effect {
    override val description: String = if (defender != null) {
        "${target.description} is now attacking ${defender.description}"
    } else when (assignment) {
        AttackAssignment.RESELECT -> "reselect which player or permanent ${target.description} is attacking"
        AttackAssignment.RESELECT_PLAYER -> "reselect which player ${target.description} is attacking"
        AttackAssignment.JOIN_AGAINST_DEFENDING_PLAYER -> "${target.description} is attacking the defending player"
        AttackAssignment.JOIN_ATTACK -> "choose a player or planeswalker its controller is attacking. ${target.description} is attacking it"
    }
}

/** Move an existing attacker or add a creature to an attack already in progress. */
@Serializable
enum class AttackAssignment { RESELECT, JOIN_ATTACK, RESELECT_PLAYER, JOIN_AGAINST_DEFENDING_PLAYER }
