package com.wingedsheep.sdk.scripting.values

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.replaceColorWords
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * A numeric property that can be read from an entity.
 *
 * Richer than [CardNumericProperty] — handles parameterized properties (counter type)
 * and entity-specific properties (blocker count, attachment count) that only make sense
 * when reading from a specific entity rather than aggregating over a group.
 */
@Serializable
sealed interface EntityNumericProperty : TextReplaceable<EntityNumericProperty> {
    val description: String

    /** Actual damage dealt by this object this turn, after prevention and replacement effects.
     * For battlefield permanents and resolving spells; includes damage to any recipient.
     * Zone changes reset the history. Damage from a departed source does not mark its new object.
     */
    @SerialName("DamageDealtThisTurn")
    @Serializable
    data object DamageDealtThisTurn : EntityNumericProperty {
        override val description: String = "damage dealt this turn"
    }

    /** Actual damage dealt to this permanent this turn, even after the marks are removed
     * (regeneration), after prevention and replacement effects. A zone change resets it.
     */
    @SerialName("DamageReceivedThisTurn")
    @Serializable
    data object DamageReceivedThisTurn : EntityNumericProperty {
        override val description: String = "the damage already dealt to it this turn"
    }

    /**
     * How many times this object's counted abilities have resolved this turn — "where X is the
     * number of times this ability has resolved this turn" (Bronze Cudgels), and, compared with
     * `EQ`, "if this is the second time this ability has resolved this turn" (Harvestrite Host).
     * The ability counts itself by running `IncrementAbilityResolutionCountEffect` as it resolves,
     * so a read after that step includes the current resolution. Turn-scoped, kept per permanent
     * object: a zone change starts a new object at zero.
     */
    @SerialName("AbilityResolutionsThisTurn")
    @Serializable
    data object AbilityResolutionsThisTurn : EntityNumericProperty {
        override val description: String = "the number of times this ability has resolved this turn"
    }

    /**
     * How many times this creature has been declared as an attacker this turn (CR 508.1) — "gets
     * +1/+0 for each time it has attacked this turn" (Moraug, Fury of Akoum). Each combat phase it
     * is declared in counts once, so a creature that attacks in the natural combat and in an added
     * one has attacked twice; being removed from combat afterwards doesn't undo it, and a creature
     * put onto the battlefield attacking was never declared and doesn't count. Turn-scoped and kept
     * per permanent object: a zone change starts a new object at zero (CR 400.7). The count-valued
     * sibling of the `StatePredicate.AttackedThisTurn` filter; the attack is stamped as it is
     * declared, before any trigger or the damage step of that combat, so a layer-7 static fed this
     * amount already counts the combat in progress.
     */
    @SerialName("TimesAttackedThisTurn")
    @Serializable
    data object TimesAttackedThisTurn : EntityNumericProperty {
        override val description: String = "the number of times it has attacked this turn"
    }

    @SerialName("RegenerationsThisTurn")
    @Serializable
    data object RegenerationsThisTurn : EntityNumericProperty {
        override val description: String = "the number of times it regenerated this turn"
    }

    /**
     * How many times this permanent has mutated — the number of mutating creature spells that have
     * merged with it (CR 702.140c), whether each went over or under. "Where X is the number of times
     * this creature has mutated" (Porcuparrot, Huntmaster Liger, the Ikoria mutate payoffs). Read
     * inside a "whenever this creature mutates" trigger it already counts the merge that triggered
     * it. A permanent that never mutated is 0, and a mutated permanent that changes zones is a new
     * object that hasn't mutated (CR 400.7). The count-valued sibling of `Triggers.self.mutates()`.
     */
    @SerialName("TimesMutated")
    @Serializable
    data object TimesMutated : EntityNumericProperty {
        override val description: String = "the number of times it has mutated"
    }

    /**
     * Paid enlist instances for this rules object during the current combat. Unlike
     * [DamageDealtThisTurn], this is combat-scoped and records optional attack costs rather than
     * damage; [PermanentsSacrificedToCast] records spell costs, not a permanent's attack costs.
     * Survives removal from combat and departure for captured references; a new object starts at zero.
     */
    @SerialName("EnlistmentsThisCombat")
    @Serializable
    data object EnlistmentsThisCombat : EntityNumericProperty {
        override val description: String = "the number of creatures it enlisted this combat"
    }

    @SerialName("Power")
    @Serializable
    data object Power : EntityNumericProperty {
        override val description: String = "power"
    }

    @SerialName("Toughness")
    @Serializable
    data object Toughness : EntityNumericProperty {
        override val description: String = "toughness"
    }

    /**
     * The entity's **base** power — its power after copy effects, characteristic-defining abilities
     * and effects that set power (layers 1–7b), before counters, Auras, Equipment, anthems and any
     * other modification. Off the battlefield it is the printed (or CDA-evaluated) power, except
     * that a departed object read through a last-known reference (the triggering entity of a dies
     * trigger, a sacrificed cost) reads its base power as it last existed on the battlefield.
     *
     * This is the *same* notion of "base power" that [com.wingedsheep.sdk.scripting.predicates
     * .CardPredicate.PowerGreaterThanBase] tests against, so pairing the two stays consistent:
     * `Subtract(EntityProperty(e, Power), EntityProperty(e, BasePower))` yields exactly the
     * "difference" (current power − base power) that filter's qualifying creatures have — the
     * per-creature +1/+1 counter amount for Sovereign Okinec Ahau.
     */
    @SerialName("BasePower")
    @Serializable
    data object BasePower : EntityNumericProperty {
        override val description: String = "base power"
    }

    /**
     * The entity's **base** toughness — the toughness sibling of [BasePower], read the same way.
     */
    @SerialName("BaseToughness")
    @Serializable
    data object BaseToughness : EntityNumericProperty {
        override val description: String = "base toughness"
    }

    @SerialName("ManaValue")
    @Serializable
    data object ManaValue : EntityNumericProperty {
        override val description: String = "mana value"
    }

    /**
     * Total mana actually paid from the pool to cast a spell on the stack.
     * Sums every `manaSpent{Color}` bucket on the spell's `SpellOnStackComponent`.
     *
     * Differs from [ManaValue]: ManaValue is the printed cost (unaffected by cost
     * reductions or increases per CR 202.3; for {X} spells, 202.3e fixes the X
     * portion to the chosen value once the spell is on the stack). ManaSpent
     * reflects what was actually paid — so cost-reduced spells (affinity, convoke,
     * etc.) show less than their mana value here. Returns 0 if the entity is not
     * a spell on the stack.
     */
    @SerialName("ManaSpent")
    @Serializable
    data object ManaSpent : EntityNumericProperty {
        override val description: String = "the amount of mana spent to cast it"
    }

    /**
     * The number of permanents sacrificed to pay the costs of casting a spell on the stack — the
     * snapshots recorded on its `SpellOnStackComponent` as the cost was paid. The sibling of
     * [ManaSpent]: a cast record read off a specific spell, so a "when you cast this spell"
     * trigger can read it off `EffectTarget.TriggeringEntity` (Plumb the Forbidden's "copy this
     * spell for each creature sacrificed this way"). Returns 0 if the entity is not a spell on
     * the stack. A copy inherits the original's snapshots (CR 707.10), so it reads the same count.
     */
    @SerialName("PermanentsSacrificedToCast")
    @Serializable
    data object PermanentsSacrificedToCast : EntityNumericProperty {
        override val description: String = "the number of permanents sacrificed to cast it"
    }

    /**
     * The number the entity's controller chose as it entered the battlefield — Nameless Race's
     * "the life paid as it entered", read back by its characteristic-defining power and toughness.
     * Zero for a permanent that recorded no such choice.
     */
    @SerialName("ValueChosenAsEntered")
    @Serializable
    data object ValueChosenAsEntered : EntityNumericProperty {
        override val description: String = "the amount chosen as it entered"
    }

    /**
     * How many permanents the entity devoured as it entered (CR 702.82b) — Marrow Chomper's "you
     * gain 2 life for each creature it devoured". Zero for a permanent that devoured nothing or has
     * no devour. Belongs to that one object (a permanent that leaves and returns devours afresh),
     * and survives its leaving as last-known information for a trigger that outlives it.
     *
     * [filter] narrows the count to the devoured permanents that matched it as they last existed
     * on the battlefield — Voracious Dragon's "twice the number of Goblins it devoured" is
     * `DevouredCount(GameObjectFilter.Any.withSubtype("Goblin"))`. `null` counts every one.
     */
    @SerialName("DevouredCount")
    @Serializable
    data class DevouredCount(
        val filter: com.wingedsheep.sdk.scripting.GameObjectFilter? = null,
    ) : EntityNumericProperty {
        override val description: String
            get() = "the number of ${filter?.description?.let { "${it}s" } ?: "creatures"} it devoured"

        override fun applyTextReplacement(replacer: TextReplacer): EntityNumericProperty {
            val newFilter = filter?.applyTextReplacement(replacer)
            return if (newFilter !== filter) copy(filter = newFilter) else this
        }
    }

    /** How many different kinds of counter are on the entity ("each kind of counter on it", Blitzball Stadium). */
    @SerialName("CounterKindCount")
    @Serializable
    data object CounterKindCount : EntityNumericProperty {
        override val description: String = "the number of kinds of counter"
    }

    /** The number of [counterType] counters on the entity — of every kind when `null`. */
    @SerialName("CounterCount")
    @Serializable
    data class CounterCount(val counterType: CounterType?) : EntityNumericProperty {
        override val description: String =
            counterType?.let { "the number of ${it.printed} counters" } ?: "the number of counters"
    }

    /**
     * The number of permanents attached to this entity, optionally narrowed to a single
     * [AttachmentKind]. [AttachmentKind.ANY] (the default) counts every attachment — Auras,
     * Equipment, and Fortifications alike — matching the historical behaviour;
     * [AttachmentKind.EQUIPMENT] / [AttachmentKind.AURA] count only that kind (Shagrat, Loot
     * Bearer: "X is the number of Equipment attached to Shagrat"); [AttachmentKind.CURSE] counts
     * the Curses, the Auras that enchant players (Curse of Surveillance: "the number of
     * Curses attached to that player" — read off `EffectTarget.EnchantedPermanent`, the player the
     * source Curse is attached to, since players carry attachments too).
     *
     * [controller] narrows the count to attachments controlled by the named player(s) — "for each
     * Aura **you controlled** that was attached to it" (Hateful Eidolon). [Player.Any] (the
     * default) counts every attachment regardless of controller. On a permanent that has left the
     * battlefield the count is read from last-known information (CR 608.2h): the attachments and
     * their controllers as the permanent last existed there, since the unattached-Aura state-based
     * action has usually swept them off before the trigger reads it.
     */
    @SerialName("AttachmentCount")
    @Serializable
    data class AttachmentCount(
        val kind: AttachmentKind = AttachmentKind.ANY,
        val controller: Player = Player.Any,
    ) : EntityNumericProperty {
        override val description: String = when (kind) {
            AttachmentKind.ANY -> "the number of Auras and Equipment"
            AttachmentKind.EQUIPMENT -> "the number of Equipment"
            AttachmentKind.AURA -> "the number of Auras"
            AttachmentKind.CURSE -> "the number of Curses"
        } + (if (controller == Player.Any) "" else " ${controller.description} control") + " attached"
    }

    @SerialName("BlockerCount")
    @Serializable
    data object BlockerCount : EntityNumericProperty {
        override val description: String = "the number of creatures blocking"
    }

    /**
     * The number of distinct subtypes this entity has, read from projected state when
     * available (so layer-4 type-changing effects, including Changeling, are honored).
     *
     * Note: this counts every subtype string on the entity, not only creature types.
     * For creature cards without type-changing effects to non-creature subtypes (the
     * common case) this matches CR 205.3m's "creature types"; cards that gain artifact
     * or vehicle subtypes will be over-counted.
     */
    @SerialName("SubtypeCount")
    @Serializable
    data object SubtypeCount : EntityNumericProperty {
        override val description: String = "the number of its subtypes"
    }

    /** Count matching name stickers, or occurrences of a letter on them. A space
     * or a hyphen is never a letter, including in a multiword sticker. */
    @SerialName("NameStickers")
    @Serializable
    data class NameStickers(
        val minLetters: Int = 0,
        val maxLetters: Int? = null,
        val initial: String? = null,
        val countLetter: String? = null,
    ) : EntityNumericProperty {
        override val description: String = when {
            countLetter != null -> "the number of $countLetter's in its name stickers"
            initial != null -> "the number of its name stickers beginning with $initial"
            maxLetters != null -> "the number of its name stickers with $maxLetters or fewer letters"
            minLetters > 0 -> "the number of its name stickers with $minLetters or more letters"
            else -> "the number of its name stickers"
        }
    }

    /**
     * The generic mana in its mana cost (CR 107.4b): 3 for `{3}{G}`, plus the chosen X of a spell on
     * the stack. A sum rather than a count of symbols, and 0 for a face-down object, which has no cost.
     */
    @SerialName("GenericManaAmount")
    @Serializable
    data object GenericManaAmount : EntityNumericProperty {
        override val description: String = "the amount of generic mana in its mana cost"
    }

    /** All of the object's supertypes, card types, and subtypes, counted once apiece. */
    @SerialName("TypeLineCount")
    @Serializable
    data object TypeLineCount : EntityNumericProperty {
        override val description: String = "the number of its supertypes, card types, and subtypes"
    }

    /** Count a permanent's accumulated notes independently of its own subtype line. */
    @SerialName("NotedCreatureTypeCount")
    @Serializable
    data object NotedCreatureTypeCount : EntityNumericProperty {
        override val description: String = "the number of creature types noted for it"
    }

    /**
     * The number of distinct colors this entity has, read from projected state when
     * available (so layer-5 color-changing effects are honored). A colorless entity
     * counts 0; a monocolored entity 1; a five-color entity 5 (CR 105.2 — there are
     * five colors).
     *
     * Powers "for each color of [entity]" amounts — e.g. Dragonfire Blade's equip cost
     * reduction reads `EntityProperty(EffectTarget.ContextTarget(0), ColorCount)`.
     */
    @SerialName("ColorCount")
    @Serializable
    data object ColorCount : EntityNumericProperty {
        override val description: String = "the number of its colors"
    }

    /**
     * The number of mana symbols of [colors] in **this one entity's** printed mana cost —
     * `{1}{U}{U}` counts 2 blue, `{U/R}{R}` counts 1 blue. Delegates to
     * [com.wingedsheep.sdk.core.ManaCost.coloredSymbolCount], so hybrid and Phyrexian pips count
     * for their color(s) (CR 107.4e/f) and a pip that is two of the requested colors is counted
     * once. Reads the *printed* cost — a card's mana cost is the mana symbols printed on it
     * (CR 202.1/202.1a), while additional costs, cost increases and cost reductions only produce
     * the spell's *total cost* (CR 601.2f), so none of them change what this counts; `{X}` is a
     * generic symbol (CR 107.4b) and counts nothing whatever value was announced for it. A
     * face-down object has no mana cost and counts 0 (CR 708.2a).
     *
     * The per-object counterpart of [com.wingedsheep.sdk.scripting.values.DynamicAmount.DevotionTo],
     * which counts the same symbols but across every permanent a player controls (CR 700.5). Do not
     * reach for `DevotionTo` when the card says "in its mana cost" — the scopes are different.
     *
     * Namor the Sub-Mariner: "Whenever you cast a noncreature spell with one or more blue mana
     * symbols in its mana cost, create that many 1/1 blue Merfolk creature tokens" is
     * `EntityProperty(EffectTarget.TriggeringEntity, ColoredManaSymbolCount(listOf(Color.BLUE)))`. The
     * matching filter side is
     * [com.wingedsheep.sdk.scripting.predicates.CardPredicate.ColoredManaSymbolsAtLeast].
     */
    @SerialName("ColoredManaSymbolCount")
    @Serializable
    data class ColoredManaSymbolCount(val colors: List<Color>) : EntityNumericProperty {
        override val description: String =
            "the number of ${colors.joinToString(" or ") { it.displayName.lowercase() }} " +
                "mana symbols in its mana cost"

        override fun applyTextReplacement(replacer: TextReplacer): EntityNumericProperty {
            val newColors = colors.replaceColorWords(replacer)
            return if (newColors != colors) copy(colors = newColors) else this
        }
    }

    /**
     * The excess damage (CR 120.4a) currently marked on this entity: `max(0, marked − toughness)`,
     * read from post-damage state. This is the amount-valued twin of the
     * [com.wingedsheep.sdk.scripting.conditions.TargetMarkedDamageExceedsToughness] condition.
     *
     * Read it AFTER a deal-damage step in the same composite/pipeline resolution, so the marked
     * damage in scope is the damage that step just dealt — e.g. Hell to Pay: "deals X damage to
     * target creature. Create a number of tapped Treasure tokens equal to the amount of excess
     * damage dealt to that creature this way." `EntityProperty(EffectTarget.ContextTarget(0),
     * ExcessMarkedDamage)`. CompositeEffect resolves sub-effects sequentially with no interleaved
     * SBA pass, so for the canonical "deal N, then read excess" shape this equals "how much did
     * that deal-damage step push the target past lethal" — there is no other source of marked
     * damage in scope. Returns 0 if the entity is not a creature on the battlefield.
     */
    @SerialName("ExcessMarkedDamage")
    @Serializable
    data object ExcessMarkedDamage : EntityNumericProperty {
        override val description: String = "the excess damage dealt to it this way"
    }

    /**
     * The total N across this entity's instances of a numeric keyword ("bushido N", "toxic N") —
     * Takeno, Samurai General's "for each point of bushido it has". Instances add: a creature with
     * bushido 1 and bushido 2 has three points of bushido.
     *
     * Reads the *printed* N values, gated on the keyword surviving projection: a permanent that has
     * lost all abilities (layer 6) has no bushido and counts 0, and a face-down permanent counts 0.
     * Numeric keywords granted in the projected `<KEYWORD>_<n>` form (granted toxic) add their N
     * too. A keyword granted without an N carries no value — there is no such grant for bushido.
     *
     * Keywords are settled in layer 6, before every P/T layer, so a layer-7 static fed this
     * amount (`EntityProperty(AffectedEntity, KeywordValue(BUSHIDO))`) never depends on itself.
     */
    @SerialName("KeywordValue")
    @Serializable
    data class KeywordValue(val keyword: Keyword) : EntityNumericProperty {
        override val description: String = "points of ${keyword.displayName.lowercase()} it has"
    }
}

/**
 * Which kind of attachment [EntityNumericProperty.AttachmentCount] counts. The set is the
 * small closed family of MTG attachment types; [ANY] preserves the original
 * "all attachments" semantics. [CURSE] narrows [AURA] to the Aura subtype players are enchanted
 * by (CR 303.4 lets an Aura enchant a player; Curses are the Auras that do).
 */
@Serializable
enum class AttachmentKind { ANY, EQUIPMENT, AURA, CURSE }
