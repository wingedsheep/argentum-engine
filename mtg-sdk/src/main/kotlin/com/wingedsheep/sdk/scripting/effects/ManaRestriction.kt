package com.wingedsheep.sdk.scripting.effects

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.scripting.text.TextReplaceable
import com.wingedsheep.sdk.scripting.text.TextReplacer
import com.wingedsheep.sdk.scripting.text.applyTextReplacement
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Represents a spending restriction on mana produced by an ability.
 * When mana has a restriction, it can only be spent to cast spells that satisfy the restriction.
 * Restricted mana is spent preferentially when the spell is eligible.
 */
@Serializable
sealed interface ManaRestriction : TextReplaceable<ManaRestriction> {
    val description: String

    /**
     * No restriction — this mana satisfies any spend context. Used as a marker for
     * unrestricted mana that still carries [ManaSpellRider]s (e.g., Path of Ancestry,
     * whose mana is spendable anywhere but triggers a side-effect when consumed on a
     * matching spell). Plain unrestricted mana with no riders goes into the colored
     * counters on [com.wingedsheep.engine.mechanics.mana.ManaPool] directly — only
     * use this when a rider is attached.
     */
    @SerialName("AnySpend")
    @Serializable
    data object AnySpend : ManaRestriction {
        override val description: String = ""
    }

    /**
     * "Spend this mana only to cast instant or sorcery spells."
     */
    @SerialName("InstantOrSorceryOnly")
    @Serializable
    data object InstantOrSorceryOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast instant or sorcery spells"
    }

    /**
     * "Spend this mana only to cast kicked spells."
     */
    @SerialName("KickedSpellsOnly")
    @Serializable
    data object KickedSpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast kicked spells"
    }

    /**
     * "Spend this mana only to cast spells with mana value [minManaValue] or greater
     * [or spells with {X} in their mana costs]."
     *
     * Parameterized over the threshold and the two optional clauses printed alongside it, because
     * the mana-value gate shows up at several thresholds and with different qualifiers:
     *  - `SpellsWithManaValueAtLeast(4)` — Ashling, Rimebound
     *  - `SpellsWithManaValueAtLeast(4, orXInCost = true, creatureOnly = true)` — Helga, Skittish Seer
     *  - `SpellsWithManaValueAtLeast(5, orXInCost = true)` — Troyan, Gutsy Explorer
     *
     * [orXInCost] adds the "or spells with {X} in their mana costs" clause — a spell with {X} in its
     * cost qualifies regardless of its mana value, and the mana may pay any part of the cost, not
     * just the {X} part. [creatureOnly] narrows both clauses to creature spells. Ability activations
     * never satisfy this restriction.
     */
    @SerialName("SpellsWithManaValueAtLeast")
    @Serializable
    data class SpellsWithManaValueAtLeast(
        val minManaValue: Int,
        val orXInCost: Boolean = false,
        val creatureOnly: Boolean = false,
    ) : ManaRestriction {
        override val description: String = buildString {
            val noun = if (creatureOnly) "creature spells" else "spells"
            append("Spend this mana only to cast $noun with mana value $minManaValue or greater")
            if (orXInCost) append(" or $noun with {X} in their mana costs")
        }
    }

    /** A commander's designation follows the card across zones. Neither [LegendarySpellsOnly]
     * nor [SpecificCard] identifies a player's commanders independently of the zone of casting. */
    @SerialName("CommanderSpellsOnly")
    @Serializable
    data object CommanderSpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast your commander"
    }

    /**
     * [CreatureSpellsOnly] checks type, while [SpellsWithKeywordOnly] asks about one keyword.
     * Neither captures absence of *all* abilities. Combine with a type test using [AllOf].
     */
    @SerialName("SpellsWithoutAbilitiesOnly")
    @Serializable
    data object SpellsWithoutAbilitiesOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast spells with no abilities"
    }

    /**
     * "Spend this mana only to cast noncreature spells."
     */
    @SerialName("NoncreatureSpellsOnly")
    @Serializable
    data object NoncreatureSpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast noncreature spells"
    }

    /**
     * "Spend this mana only to cast creature spells."
     */
    @SerialName("CreatureSpellsOnly")
    @Serializable
    data object CreatureSpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast creature spells"
    }

    /**
     * "Spend this mana only to cast colorless spells [or activate abilities of colorless sources]."
     * The colorless counterpart of [CardTypeSpellsOrAbilitiesOnly], with the same three axes:
     *   - [allowSpells] — a spell cast whose colors are empty (CR 105.2c): a devoid spell, an
     *     artifact with no colored symbols, and a face-down spell (CR 708.2) all qualify;
     *   - [allowAbilities] — an activated ability whose source is colorless, read off the source's
     *     projected colors at payment time (so a permanent made colorless by Mycosynth Lattice counts);
     *   - [permanentSourcesOnly] — narrows the abilities half to sources on the battlefield
     *     ("an ability of a colorless permanent", Cultivator Drone; Eldrazi Temple too, per its
     *     2016-04-08 ruling), where the default also admits a colorless card's ability from another zone.
     *
     * `ColorlessSpellsOrAbilitiesOnly()` is the plain "cast colorless spells" (Sage of the
     * Unknowable composes it with [AbilityActivationOnly] for "or to activate an ability"). It is
     * not [CardTypeSpellsOrAbilitiesOnly] because colorless is a color fact, not a card type, and
     * not [AbilityActivationOnly], which admits every source.
     */
    @SerialName("ColorlessSpellsOrAbilitiesOnly")
    @Serializable
    data class ColorlessSpellsOrAbilitiesOnly(
        val allowSpells: Boolean = true,
        val allowAbilities: Boolean = false,
        val permanentSourcesOnly: Boolean = false,
    ) : ManaRestriction {
        init {
            require(allowSpells || allowAbilities) {
                "ColorlessSpellsOrAbilitiesOnly must allow at least one of spells or abilities"
            }
        }

        override val description: String = buildString {
            append("Spend this mana only to ")
            val clauses = buildList {
                if (allowSpells) add("cast colorless spells")
                if (allowAbilities) add(if (permanentSourcesOnly) "activate abilities of colorless permanents" else "activate abilities of colorless sources")
            }
            append(clauses.joinToString(" or "))
        }
    }

    /**
     * "Spend this mana only to cast a spell that's one or more colors" — the complement of
     * [ColorlessSpellsOrAbilitiesOnly]: a spell with at least one color (CR 105.2), read off the spell being
     * cast, so a hybrid or devoid spell is judged by its actual colors. [withoutXInCost] adds the
     * "without {X} in its mana cost" clause Titans' Nest prints. Ability activations never
     * satisfy it, and a context that doesn't set `colorCount` refuses it.
     */
    @SerialName("ColoredSpellsOnly")
    @Serializable
    data class ColoredSpellsOnly(val withoutXInCost: Boolean = false) : ManaRestriction {
        override val description: String =
            "Spend this mana only to cast a spell that's one or more colors" +
                if (withoutXInCost) " without {X} in its mana cost" else ""
    }

    /**
     * "Spend this mana only on costs that contain [symbol]" — {X} (Rosheen, Roaring Prophet) or
     * {C} (Cultivator Drone's "pay a cost that contains {C}"). Satisfied by any cost being paid
     * whose mana symbols include [symbol]: a spell's mana cost, an activated ability's mana cost,
     * and a cost an effect asks for as it resolves ("you may pay {1}{C}" — Bearer of Silence's
     * ruling). The mana may pay any part of that cost, not just the [symbol] itself. Read off
     * `SpellPaymentContext.costSymbols`, which the engine fills from the spell's printed mana cost
     * (or a cleave cost), the ability's mana cost, or the resolving effect's cost; an
     * alternative or additional cost the spell is cast with is not read, and special actions
     * never qualify. Only the mana symbol counts: a loyalty "−X" or "remove X counters" cost has
     * no {X} in it.
     *
     * The symbol is a parameter rather than one object per symbol, so a future "costs that contain
     * {S}" reads the same way. Not [SpellsWithManaValueAtLeast]'s `orXInCost`, which is spell-only.
     */
    @SerialName("CostsContainingSymbolOnly")
    @Serializable
    data class CostsContainingSymbolOnly(val symbol: com.wingedsheep.sdk.core.ManaSymbol) : ManaRestriction {
        override val description: String = "Spend this mana only to pay costs that contain $symbol"
    }

    /**
     * "Spend this mana only to cast spells with exactly [count] colors." Matches a spell whose
     * colors (CR 105.2) number exactly [count], read off the spell being cast — a hybrid pip
     * counts both its colors. Meeting of the Five (`count = 3`). A colorless spell has zero
     * colors, but "spend this mana only to cast colorless spells" is [ColorlessSpellsOrAbilitiesOnly].
     *
     * [includingColor] adds the axis "… and one of them is that color": `SpellsWithExactColorCount(1,
     * Color.RED)` is "monocolored red spells" (a spell that is red and nothing else), and a
     * multicolored spell that merely includes red does not satisfy it. `null` (the default) is the
     * unconstrained shape Meeting of the Five prints. A color that isn't known when the card is
     * written — Throne of Eldraine's "monocolored spells of the chosen color" — is
     * [SpellsOfChosenColor], which the engine binds to this form as the mana is made.
     */
    @SerialName("SpellsWithExactColorCount")
    @Serializable
    data class SpellsWithExactColorCount(
        val count: Int,
        val includingColor: com.wingedsheep.sdk.core.Color? = null,
    ) : ManaRestriction {
        init {
            require(count in 1..5) { "a spell has 1 to 5 colors; use ColorlessSpellsOrAbilitiesOnly for none" }
        }
        override val description: String = run {
            val colors = if (count == 1) "color" else "colors"
            val number = listOf("one", "two", "three", "four", "five")[count - 1]
            if (includingColor == null) {
                "Spend this mana only to cast spells with exactly $number $colors"
            } else if (count == 1) {
                "Spend this mana only to cast monocolored ${includingColor.displayName.lowercase()} spells"
            } else {
                "Spend this mana only to cast ${includingColor.displayName.lowercase()} spells with exactly $number $colors"
            }
        }

        override fun applyTextReplacement(replacer: TextReplacer): ManaRestriction {
            val newIncludingColor = includingColor?.let(replacer::replaceColor)
            return if (newIncludingColor != includingColor) copy(includingColor = newIncludingColor) else this
        }
    }

    /**
     * "Spend this mana only to cast spells of the chosen color with exactly [exactColorCount]
     * colors" — Throne of Eldraine's "Spend this mana only to cast monocolored spells of that
     * color" is `SpellsOfChosenColor(1)`. The *unbound* form of [SpellsWithExactColorCount]'s
     * `includingColor` axis, for a card that chose a color as it entered (CR 614.12 "as enters"
     * choice): the engine binds it the moment the mana is made, replacing it — also inside an
     * [AnyOf] / [AllOf] — with `SpellsWithExactColorCount(exactColorCount, <the producing source's
     * chosen color>)`, so the pool only ever holds the self-contained bound form. Left unbound (the
     * source never chose a color) it is satisfied by nothing.
     *
     * Closest types: [SpellsWithExactColorCount] (a color fixed when the card is written, so it
     * can't name a choice made later) and [OfChosenType] (the same "bind to the source's choice"
     * shape, but over creature types, not colors). A separate type rather than a sentinel color on
     * [SpellsWithExactColorCount] for the reason [OfChosenType] gives: a sentinel would let a
     * printed color and "the chosen one" collide.
     */
    @SerialName("SpellsOfChosenColor")
    @Serializable
    data class SpellsOfChosenColor(val exactColorCount: Int) : ManaRestriction {
        init {
            require(exactColorCount in 1..5) { "a spell has 1 to 5 colors" }
        }
        override val description: String =
            if (exactColorCount == 1) "Spend this mana only to cast monocolored spells of the chosen color"
            else "Spend this mana only to cast spells of the chosen color with exactly " +
                "${listOf("one", "two", "three", "four", "five")[exactColorCount - 1]} colors"
    }

    /**
     * "Spend this mana only to cast legendary spells." Matches spells with the Legendary supertype
     * (Great Hall of the Citadel, Delighted Halfling). [creatureOnly] narrows it to legendary
     * *creature* spells (The Ringhart Crest's "or a legendary creature spell"), the same axis
     * [SpellsWithManaValueAtLeast] and [SubtypeSpellsOrAbilitiesOnly] carry.
     */
    @SerialName("LegendarySpellsOnly")
    @Serializable
    data class LegendarySpellsOnly(
        val creatureOnly: Boolean = false,
    ) : ManaRestriction {
        override val description: String =
            "Spend this mana only to cast legendary ${if (creatureOnly) "creature spells" else "spells"}"
    }

    /**
     * "Spend this mana only to cast a spell of the specified subtype
     * (or, when [creatureOnly] is false, also to activate an ability of a source of that subtype)."
     *
     * The [subtype] is baked at the moment the mana is added to the pool
     * (e.g., read from the source's CastChoicesComponent), so the
     * restriction becomes self-contained and serializable.
     *
     * When [creatureOnly] is true, only creature spells of that subtype satisfy the
     * restriction — abilities of objects of the subtype don't (Cavern of Souls shape).
     * When false, the restriction also allows activated abilities of sources of the
     * subtype (Unclaimed Territory shape).
     *
     * Any rider side-effect of spending this mana (e.g. "the spell can't be countered")
     * is carried on the [com.wingedsheep.sdk.scripting.effects.ManaSpellRider] set
     * attached to the produced mana entry, not on this type.
     */
    @SerialName("SubtypeSpellsOrAbilitiesOnly")
    @Serializable
    data class SubtypeSpellsOrAbilitiesOnly(
        val subtype: String,
        val creatureOnly: Boolean = false
    ) : ManaRestriction {
        override val description: String = if (creatureOnly) {
            "Spend this mana only to cast a creature spell of the chosen type"
        } else {
            "Spend this mana only to cast a spell of the chosen type or activate an ability of a source of the chosen type"
        }

        override fun applyTextReplacement(replacer: TextReplacer): ManaRestriction {
            val newSubtype = replacer.replaceCreatureType(subtype)
            return if (newSubtype != subtype) copy(subtype = newSubtype) else this
        }
    }

    /**
     * "Spend this mana only to cast a [creature] spell of the chosen type" — the *unbound* form of
     * [SubtypeSpellsOrAbilitiesOnly], for a card that chose a creature type as it entered (CR 614.12
     * "as enters" choice) and makes mana restricted to it: Cavern of Souls, Secluded Courtyard, The
     * Ringhart Crest. The engine binds it the moment the mana is made, replacing it — also inside an
     * [AnyOf] / [AllOf] — with `SubtypeSpellsOrAbilitiesOnly(<the producing source's chosen type>,
     * creatureOnly)`, so the pool only ever holds the self-contained bound form. Left unbound (the
     * source never chose a type) it is satisfied by nothing.
     *
     * A separate type rather than a placeholder subtype string on [SubtypeSpellsOrAbilitiesOnly]:
     * a sentinel value would let a printed subtype and "the chosen one" collide, and
     * [SubtypeSpellsOnly] (a fixed set of subtypes) has the same problem.
     */
    @SerialName("OfChosenType")
    @Serializable
    data class OfChosenType(
        val creatureOnly: Boolean = false,
    ) : ManaRestriction {
        override val description: String = if (creatureOnly) {
            "Spend this mana only to cast a creature spell of the chosen type"
        } else {
            "Spend this mana only to cast a spell of the chosen type or activate an ability of a source of the chosen type"
        }
    }

    /** The recorded exile visit, so moving out of exile and back does not refresh eligibility. */
    @SerialName("SpecificCard")
    @Serializable
    data class SpecificCard(val cardId: com.wingedsheep.sdk.model.EntityId?, val generation: Long?) : ManaRestriction {
        override val description: String = "Spend this mana only to cast the linked exiled card"
    }

    @SerialName("CastFromExileOnly")
    @Serializable
    data object CastFromExileOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast spells from exile"
    }

    /**
     * "Spend this mana only to cast spells from your graveyard." Satisfied by casting a spell
     * from the caster's **own** graveyard — by flashback, disturb, harmonize, escape, or a
     * graveyard-cast permission alike. A card cast out of an opponent's graveyard doesn't
     * qualify ("your graveyard"), and ability activations never do. Rootcoil Creeper.
     *
     * [anyGraveyard] widens the origin to **a** graveyard — any player's, so a spell cast out of an
     * opponent's graveyard (Dire Fleet Daredevil's permission) qualifies too. Altar of the Lost's
     * "spend this mana only to cast spells with flashback from a graveyard" is
     * `AllOf(SpellsWithKeywordOnly(Keyword.FLASHBACK), CastFromGraveyardOnly(anyGraveyard = true))`.
     */
    @SerialName("CastFromGraveyardOnly")
    @Serializable
    data class CastFromGraveyardOnly(
        val anyGraveyard: Boolean = false,
    ) : ManaRestriction {
        override val description: String =
            if (anyGraveyard) "Spend this mana only to cast spells from a graveyard"
            else "Spend this mana only to cast spells from your graveyard"
    }

    /**
     * "Spend this mana only to pay a disturb cost." Satisfied only by casting a spell for its
     * disturb alternative cost (CR 702.146a — cast transformed from the graveyard). A plain cast
     * of the same card from hand, a flashback cast, and ability activations don't qualify.
     * Compose with [AnyOf] — Unblinking Observer is `AnyOf(DisturbCostOnly, InstantOrSorceryOnly)`.
     */
    @SerialName("DisturbCostOnly")
    @Serializable
    data object DisturbCostOnly : ManaRestriction {
        override val description: String = "Spend this mana only to pay a disturb cost"
    }

    /**
     * "Spend this mana only to turn permanents face up."
     *
     * Satisfied by the turn-face-up special action (CR 116.2b), not by spell casts or ability
     * activations. [procedures] narrows it to the turn-up procedures being paid for — the
     * mechanic whose rule the chosen procedure follows ([FaceDownMode.MORPH], CR 702.37e;
     * [FaceDownMode.DISGUISE], 702.168d; [FaceDownMode.MANIFEST], 701.40b; [FaceDownMode.CLOAK],
     * 701.58b). `null` admits every turn-up (Overgrown Zealot, Creeping Peeper).
     *
     * The procedure, not how the permanent went face down, is what a narrowed clause names: a
     * manifested card that prints morph may be turned up for its morph cost (CR 701.40c), and that
     * is "paying a morph cost". Qarsi Deceiver's "pay a mana cost to turn a manifested creature
     * face up, or pay a morph cost" is `procedures = setOf(MANIFEST, MORPH)` — "a mana cost" is the
     * card's mana cost (701.40b), so a manifested disguise card turned up for its disguise cost
     * doesn't qualify. Megamorph is morph.
     */
    @SerialName("TurnPermanentsFaceUpOnly")
    @Serializable
    data class TurnPermanentsFaceUpOnly(
        val procedures: Set<FaceDownMode>? = null,
    ) : ManaRestriction {
        override val description: String = when (procedures) {
            null -> "Spend this mana only to turn permanents face up"
            else -> "Spend this mana only to turn permanents face up by " +
                procedures.joinToString(" or ") { it.name.lowercase() }
        }
    }

    /**
     * "Spend this mana only to cast face-down spells."
     *
     * Satisfied by casting a card face down for its morph (CR 702.37a) or disguise (CR 702.168a)
     * cost — a spell with no name and no characteristics but "2/2 creature" (CR 708.2). Used
     * inside [AnyOf] by Tin Street Gossip.
     *
     * Deliberately *not* satisfied by effects that merely put cards onto the battlefield face
     * down: per the printed ruling on Tin Street Gossip, this mana can't pay for a spell that
     * instructs you to cloak or manifest, because nothing there is cast face down.
     */
    @SerialName("FaceDownSpellsOnly")
    @Serializable
    data object FaceDownSpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast face-down spells"
    }

    /**
     * "Spend this mana only to unlock a door."
     *
     * Satisfied by the unlock-a-door special action (CR 709.5e), not by spell casts or ability
     * activations. Used inside [AnyOf] by Creeping Peeper.
     */
    @SerialName("UnlockDoorOnly")
    @Serializable
    data object UnlockDoorOnly : ManaRestriction {
        override val description: String = "Spend this mana only to unlock a door"
    }

    /**
     * "Spend this mana only to foretell a card from your hand."
     *
     * Satisfied by the foretell special action's fixed {2} payment (CR 702.143a), not by casting
     * the foretold card later for its foretell cost — that is a spell cast, which
     * [SpellsWithKeywordOnly] (`Keyword.FORETELL`) covers. Karfell Harbinger:
     * `AnyOf(ForetellOnly, InstantOrSorceryOnly)`; Niko Defies Destiny:
     * `AnyOf(ForetellOnly, SpellsWithKeywordOnly(Keyword.FORETELL))`.
     */
    @SerialName("ForetellOnly")
    @Serializable
    data object ForetellOnly : ManaRestriction {
        override val description: String = "Spend this mana only to foretell a card from your hand"
    }

    /**
     * "Spend this mana only to cast spells that have [keyword]" — a spell whose card has the
     * keyword in its definition (printed, or derived from a parameterized keyword ability such as
     * foretell or flashback). A keyword granted to the spell by another effect isn't read yet, except flashback: a flashback cast always counts as a spell with flashback, granted (Snapcaster Mage) or printed. Niko Defies Destiny's "cast spells that have foretell" is
     * `SpellsWithKeywordOnly(Keyword.FORETELL)`. Rejects ability activations and non-cast spends.
     */
    @SerialName("SpellsWithKeywordOnly")
    @Serializable
    data class SpellsWithKeywordOnly(
        val keyword: com.wingedsheep.sdk.core.Keyword
    ) : ManaRestriction {
        override val description: String =
            "Spend this mana only to cast spells that have ${keyword.displayName.lowercase()}"
    }

    /**
     * "Spend this mana only to [A], [B], or [C]." Disjunction of restrictions — the mana is
     * spendable in any context that satisfies *any* of the [restrictions]. Used by Creeping
     * Peeper ("cast an enchantment spell, unlock a door, or turn a permanent face up"). Composing
     * atomic restrictions this way keeps each spend-context check in one place and lets new
     * multi-option mana reuse the existing atoms.
     */
    @SerialName("AnyOf")
    @Serializable
    data class AnyOf(
        val restrictions: List<ManaRestriction>
    ) : ManaRestriction {
        init {
            require(restrictions.isNotEmpty()) { "AnyOf must have at least one restriction" }
        }

        override val description: String = "Spend this mana only to " +
            restrictions.joinToString(", or ") {
                it.description.removePrefix("Spend this mana only to ")
            }

        override fun applyTextReplacement(replacer: TextReplacer): ManaRestriction {
            val newRestrictions = restrictions.applyTextReplacement(replacer)
            return if (newRestrictions !== restrictions) copy(restrictions = newRestrictions) else this
        }
    }

    /**
     * Conjunction of restrictions — the mana is spendable only in a context that satisfies
     * *every* one of [restrictions]. The twin of [AnyOf]; the engine builds it when a second
     * restriction lands on mana that already carries one (Piracy's "spend this mana only to cast
     * spells" on an opponent's land whose own mana ability is already restricted), so neither
     * restriction is lost.
     */
    @SerialName("AllOf")
    @Serializable
    data class AllOf(
        val restrictions: List<ManaRestriction>
    ) : ManaRestriction {
        init {
            require(restrictions.isNotEmpty()) { "AllOf must have at least one restriction" }
        }

        override val description: String = restrictions.joinToString(". ") { it.description }

        override fun applyTextReplacement(replacer: TextReplacer): ManaRestriction {
            val newRestrictions = restrictions.applyTextReplacement(replacer)
            return if (newRestrictions !== restrictions) copy(restrictions = newRestrictions) else this
        }
    }

    @SerialName("SpellsNotOwnedByCaster")
    @Serializable
    data object SpellsNotOwnedByCaster : ManaRestriction {
        override val description: String = "Spend this mana only to cast spells you don't own"
    }

    /**
     * "Spend this mana only to cast spells." Any spell qualifies; ability activations and special
     * actions (turning a permanent face up, unlocking a door) don't. Piracy.
     */
    @SerialName("SpellsOnly")
    @Serializable
    data object SpellsOnly : ManaRestriction {
        override val description: String = "Spend this mana only to cast spells"
    }

    /**
     * "Spend this mana only to pay cumulative upkeep costs" (Adarkar Unicorn). [AbilityActivationOnly] applies during activation, [CostsContainingSymbolOnly] inspects
     * symbols. Neither identifies the resolution-time cost of a cumulative upkeep trigger.
     */
    @SerialName("CumulativeUpkeepOnly")
    @Serializable
    data object CumulativeUpkeepOnly : ManaRestriction {
        override val description: String = "Spend this mana only to pay cumulative upkeep costs"
    }

    /**
     * "Spend this mana only to activate an ability." Any activated ability of any source
     * qualifies — unlike [CardTypeSpellsOrAbilitiesOnly], which ties abilities to a card type.
     * Compose with [AnyOf] for "... or to activate an ability" clauses (Purple Dragon Punks:
     * "Spend this mana only to cast an artifact spell or to activate an ability").
     */
    @SerialName("AbilityActivationOnly")
    @Serializable
    data object AbilityActivationOnly : ManaRestriction {
        override val description: String = "Spend this mana only to activate an ability"
    }

    /**
     * "Spend this mana only to activate equip abilities." Satisfied only by paying the cost of an
     * **equip** ability (CR 702.6a — "[Cost]: Attach this permanent to target creature you control.
     * Activate only as a sorcery"), including the "Equip [quality]" (CR 702.6c) and
     * "Equip planeswalker" (CR 702.6e) variants and non-mana equip costs such as
     * "Equip—Sacrifice a creature": everything the engine flags `ActivatedAbility.isEquipAbility`.
     *
     * A strict narrowing of [AbilityActivationOnly], and deliberately *not* expressible as
     * `SubtypeSpellsOrAbilitiesOnly("Equipment")`: that one admits **every** activated ability of
     * an Equipment source, so it would also pay Iron Man Armor's `{2}: … becomes a creature` or
     * Batterskull's `{3}: Return this Equipment to its owner's hand`. It is likewise not
     * `AbilityActivationOnly` narrowed by a card type — the equip ability of an Equipment and its
     * other abilities share a card type, so the type test can't separate them.
     *
     * Kept as its own atom rather than a `equipOnly` flag on [AbilityActivationOnly] for the same
     * reason [TurnPermanentsFaceUpOnly], [UnlockDoorOnly] and [FaceDownSpellsOnly] are separate
     * atoms: each names one spend context, `AnyOf` composes them, and [AbilityActivationOnly] is a
     * shipped `data object` whose `@SerialName` is already on the wire — turning it into a
     * parameterized `data class` would change its serial shape. Ronin, Shadow Stalker's
     * "cast Equipment spells or activate equip abilities" is
     * `AnyOf(SubtypeSpellsOnly(setOf("Equipment")), EquipAbilityActivationOnly)`, and Freya
     * Crescent's identically-meant "cast an Equipment spell or activate an equip ability" is the
     * same expression — it predates this atom and was converged onto it off
     * [SubtypeSpellsOrAbilitiesOnly], which had been paying for Iron Man Armor's animate ability.
     */
    @SerialName("EquipAbilityActivationOnly")
    @Serializable
    data object EquipAbilityActivationOnly : ManaRestriction {
        override val description: String = "Spend this mana only to activate equip abilities"
    }

    /** The power-up (CR 702.193) sibling of [EquipAbilityActivationOnly]. */
    @SerialName("PowerUpOnly")
    @Serializable
    data object PowerUpOnly : ManaRestriction {
        override val description = "Spend this mana only to activate power-up abilities"
    }

    /**
     * "Spend this mana only to … gain a Class level." Satisfied only by paying the cost of a
     * Class's level-up ability (CR 716.2c: "to gain a Class level" means to activate an ability
     * indicated by a class level bar; CR 716.2a — "[Cost]: Level N" is an activated ability, "Activate
     * only if this Class is level N-1 and only as a sorcery"): the ability the engine builds with
     * a `LevelUpClassEffect`.
     *
     * The level-up sibling of [EquipAbilityActivationOnly], and kept as its own atom for the same
     * reason: neither [AbilityActivationOnly] nor `CardTypeSpellsOrAbilitiesOnly(ENCHANTMENT)` /
     * `SubtypeSpellsOrAbilitiesOnly("Class")` can separate a Class's level-up from the other
     * activated abilities its levels grant (Druid Class's, Rogue Class's), which share its source.
     * Sorcerer Class's "Spend this mana only to cast an instant or sorcery spell or to gain a
     * Class level" is `AnyOf(InstantOrSorceryOnly, ClassLevelUpOnly)`.
     */
    @SerialName("ClassLevelUpOnly")
    @Serializable
    data object ClassLevelUpOnly : ManaRestriction {
        override val description: String = "Spend this mana only to gain a Class level"
    }

    /**
     * "This mana can't be spent to cast a non-[cardTypes] spell" (Hydraulic Helper:
     * "{T}: Add {U}. This mana can't be spent to cast a nonartifact spell").
     *
     * The only **negative** restriction in this family, and the distinction is load-bearing.
     * Every other variant is a whitelist — "spend this mana *only* to …" — which blocks any spend
     * that isn't the named one. This clause blocks exactly one thing, casting a spell that lacks
     * one of [cardTypes], and leaves every other spend legal: activating an ability, paying a ward
     * cost, an "unless that player pays {2}" tax, a cost demanded while something resolves,
     * turning a permanent face up. Modelling it as `AnyOf(CardTypeSpellsOrAbilitiesOnly(…),
     * AbilityActivationOnly)` covers only the first of those and silently rejects the rest.
     *
     * With no [cardTypes] nothing is excepted: "This mana can't be spent to cast spells" (Thran
     * Turbine). Write that as [CannotCastSpells], so an accidentally empty set stands out.
     */
    @SerialName("CannotCastSpellsOtherThan")
    @Serializable
    data class CannotCastSpellsOtherThan(
        val cardTypes: Set<com.wingedsheep.sdk.core.CardType>
    ) : ManaRestriction {
        override val description: String = if (cardTypes.isEmpty())
            "This mana can't be spent to cast spells"
        else
            "This mana can't be spent to cast a non${
                cardTypes.joinToString("/") { it.displayName.lowercase() }
            } spell"
    }

    companion object {
        /** "This mana can't be spent to cast spells" (Thran Turbine). Every other spend stays legal. */
        val CannotCastSpells: ManaRestriction = CannotCastSpellsOtherThan(emptySet())
    }

    /**
     * "This mana can't be spent to cast spells from your hand" (Heartwood Crafter).
     *
     * The negative twin of [CastFromNonHandOnly], and like [CannotCastSpellsOtherThan] it blocks
     * exactly one thing — casting a spell from the caster's hand — and leaves every other spend
     * legal: casting from exile, the graveyard, the top of the library or the command zone (a
     * prepare-spell copy included), activating an ability, paying a ward cost or an "unless that
     * player pays" tax, turning a permanent face up. [CastFromNonHandOnly] is a whitelist of spell
     * casts and so rejects ability activations; this one must not.
     */
    @SerialName("CannotCastSpellsFromHand")
    @Serializable
    data object CannotCastSpellsFromHand : ManaRestriction {
        override val description: String = "This mana can't be spent to cast spells from your hand"
    }

    /**
     * "This mana can't be spent to pay generic mana costs" (Jegantha, the Wellspring). Unlike every
     * other restriction this one is about *which symbol* the mana pays, not which payment: it is
     * spendable on any spell, ability or special action, but only on a colored, colorless ({C}) or
     * snow ({S}) symbol — never on generic mana ({1}, {X}, or the generic half of a monocolored
     * hybrid {2/W}; CR 107.4b, 107.4e). Compose with [AllOf] to add a payment restriction.
     */
    @SerialName("CannotPayGenericCosts")
    @Serializable
    data object CannotPayGenericCosts : ManaRestriction {
        override val description: String = "This mana can't be spent to pay generic mana costs"
    }

    /**
     * "Spend this mana only to cast a spell from anywhere other than your hand."
     *
     * Used by Mm'menon, the Right Hand's granted artifact ability. Generalizes
     * [CastFromExileOnly] by accepting any non-hand origin (exile, graveyard, top of
     * library, command zone, …), not exile alone — mirroring the printed text. Rejects
     * ability activations (the oracle says "cast a spell," not "activate an ability").
     */
    @SerialName("CastFromNonHandOnly")
    @Serializable
    data object CastFromNonHandOnly : ManaRestriction {
        override val description: String =
            "Spend this mana only to cast a spell from anywhere other than your hand"
    }

    /**
     * "Spend this mana only to cast a spell that has any of the given subtypes."
     *
     * Generalizes [SubtypeSpellsOrAbilitiesOnly] to a *set* of subtypes joined by OR, for
     * cards whose mana is usable on more than one named subtype — e.g. Maelstrom of the
     * Spirit Dragon ("a Dragon spell or an Omen spell"). The [subtypes] are baked into the
     * restriction at the moment the mana is produced, so the restriction stays
     * self-contained and serializable. Unlike [SubtypeSpellsOrAbilitiesOnly] this matches
     * spells only (not activated abilities of sources of the subtype) — every printed
     * multi-subtype variant so far is spell-only.
     */
    @SerialName("SubtypeSpellsOnly")
    @Serializable
    data class SubtypeSpellsOnly(
        val subtypes: Set<String>
    ) : ManaRestriction {
        override val description: String = buildString {
            append("Spend this mana only to cast ")
            // "an Equipment spell" / "an Omen spell" — the article follows the subtype, and this
            // string is player-visible (the client groups restricted-mana orbs by it).
            append(
                subtypes.joinToString(" or ") { subtype ->
                    val article = if (subtype.firstOrNull()?.lowercaseChar() in setOf('a', 'e', 'i', 'o', 'u')) "an" else "a"
                    "$article $subtype spell"
                }
            )
        }

        override fun applyTextReplacement(replacer: TextReplacer): ManaRestriction {
            val newSubtypes = subtypes.mapTo(linkedSetOf(), replacer::replaceCreatureType)
            return if (newSubtypes != subtypes) copy(subtypes = newSubtypes) else this
        }
    }

    /**
     * "Spend this mana only to cast [cardType] spells [or activate abilities of [cardType] sources]."
     *
     * Parameterized over card type so the same restriction shape covers Steelswarm Operator
     * (artifact), hypothetical land/creature/planeswalker variants, and future printings. The
     * two booleans cover the three printed shapes:
     *   - `allowSpells=true,  allowAbilities=false` — Steelswarm Operator's first ability
     *   - `allowSpells=false, allowAbilities=true`  — Steelswarm Operator's second ability
     *   - `allowSpells=true,  allowAbilities=true`  — hypothetical "spells or abilities" mana
     *
     * [negated] flips the type test: "cast non[cardType] spells [or activate abilities of
     * non[cardType] sources]" — e.g. The Emperor of Palamecia's "Spend this mana only to cast
     * a noncreature spell" is `CardTypeSpellsOrAbilitiesOnly(CardType.CREATURE, negated = true)`.
     * Only the type membership is negated; the allowSpells/allowAbilities gating is unchanged.
     *
     * Per the printed ruling, "[cardType] source" includes any object with that card type in
     * any zone (battlefield, hand, graveyard, etc.) — the engine evaluates source type from
     * the activating source's [com.wingedsheep.sdk.core.TypeLine] (plus projected types for
     * battlefield permanents) at payment time.
     *
     * [permanentSourcesOnly] narrows the abilities half to sources on the battlefield — "spend this
     * mana only to activate an ability of a creature", where Tazri, Stalwart Survivor's ruling
     * (2023-05-12) excludes creature *cards* in other zones (cycling from hand, unearth from a
     * graveyard).
     */
    @SerialName("CardTypeSpellsOrAbilitiesOnly")
    @Serializable
    data class CardTypeSpellsOrAbilitiesOnly(
        val cardType: CardType,
        val allowSpells: Boolean = true,
        val allowAbilities: Boolean = false,
        val negated: Boolean = false,
        val permanentSourcesOnly: Boolean = false,
    ) : ManaRestriction {
        init {
            require(allowSpells || allowAbilities) {
                "CardTypeSpellsOrAbilitiesOnly must allow at least one of spells or abilities"
            }
        }

        override val description: String = buildString {
            append("Spend this mana only to ")
            val typeName = (if (negated) "non" else "") + cardType.displayName.lowercase()
            val clauses = buildList {
                if (allowSpells) add("cast $typeName spells")
                if (allowAbilities) add(if (permanentSourcesOnly) "activate abilities of ${typeName}s" else "activate abilities of $typeName sources")
            }
            append(clauses.joinToString(" or "))
        }
    }
}

