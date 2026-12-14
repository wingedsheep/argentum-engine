package com.wingedsheep.ai.draftsim

import com.wingedsheep.ai.engine.ActivationMana
import com.wingedsheep.ai.engine.deck.ManaFixing
import com.wingedsheep.ai.llm.CardSummary
import com.wingedsheep.ai.engine.castingManaValue
import com.wingedsheep.sdk.model.CardDefinition

/**
 * Adapter the Draftsim scorer reads cards through. The bundle's spec defines its own "Card" type;
 * per the porting contract we do **not** introduce it — instead this interface exposes exactly the
 * fields the scorer needs (`SPEC_scoring.md` §1) off whatever card class a caller already holds.
 *
 * Two adapters ship:
 *  - [CardDefinition] (deckbuild path) — has colors / color identity / cmc / rarity natively.
 *  - [CardSummary] (draft path) — carries only the printed fields; [colors] / [colorIdentity] are
 *    left empty so the scorer's `colors()` helper derives them from [manaCost], exactly as the
 *    bundle does when `card.colors` is absent.
 */
interface ScorerCard {
    /** Printed name; matched against ratings/removal/archetypes via [DraftsimData.nameKey]. */
    val name: String

    /** Brace cost string, e.g. `"{1}{U}{B}"`; may be `"a // b"` for split/DFC; `""` if none. */
    val manaCost: String

    /** Lowercased-tested type line (substring checks for "land"/"creature"/…). */
    val typeLine: String

    /** Mana value. */
    val cmc: Double

    /** `"mythic"|"rare"|"uncommon"|"common"`, or null when unknown. */
    val rarity: String?

    /** Declared colors (WUBRG letters). Empty ⇒ scorer parses [manaCost]. */
    val colors: List<String>

    /** Declared color identity (WUBRG letters); fallback color source for lands/fixing. */
    val colorIdentity: List<String>

    /**
     * The mana parts of the card's activated abilities, as brace cost strings (`"{3}{W}{U}{B}{R}{G}"`).
     * The deck builder holds a card to the colours these need too ([DraftsimMana.activationPayable]).
     * Empty when the adapter doesn't know them (the draft path's [CardSummary]).
     */
    val activationCosts: List<String> get() = emptyList()

    /**
     * The colours (WUBRG letters) this card can turn toward a coloured cost beyond the basics — a
     * dual land's two, Evolving Wilds' or a Treasure maker's five ([ManaFixing.colors]). The
     * fallback for sets whose archetype table carries no curated `fixing` list. Empty when the
     * adapter doesn't know ([CardSummary]).
     */
    val fixing: List<String> get() = emptyList()

    /** A land that fixes by fetching a basic ([ManaFixing.fetchesBasic]): it finds only the basics the deck runs. */
    val fetchesBasic: Boolean get() = false

    /**
     * The card makes colorless mana a `{C}` pip can take ([ManaFixing.makesColorless]): Wastes, a
     * colorless utility land, a mana rock. The draft path reads it off the Oracle text.
     */
    val makesColorless: Boolean get() = false

    /** The card scales with how many colours its deck plays — Vivid, domain, converge ([ManaFixing.rewardsColors]). */
    val rewardsColors: Boolean get() = false
}

/** Adapt a resolved [CardDefinition] (deckbuild path — full metadata available). */
fun CardDefinition.toScorerCard(): ScorerCard = CardDefinitionScorerCard(this)

/** Adapt a [CardSummary] (draft path — colors derived from the cost string by the scorer). */
fun CardSummary.toScorerCard(): ScorerCard = CardSummaryScorerCard(this)

private class CardDefinitionScorerCard(private val def: CardDefinition) : ScorerCard {
    override val name: String = def.name
    override val manaCost: String = def.printedManaCost
    override val typeLine: String = def.typeLine.toString()
    override val cmc: Double = def.castingManaValue.toDouble()
    // The Draftsim ladder only recognizes mythic/rare/uncommon/common; any other enum name (special,
    // bonus, …) lowercases to a key the ladder lacks and falls to the common floor. Acceptable —
    // those rarities don't appear in normal limited packs — but rate via the name table, not this.
    override val rarity: String = def.metadata.rarity.name.lowercase()
    override val colors: List<String> = def.colors.map { it.symbol.toString() }
    override val colorIdentity: List<String> = def.colorIdentity.map { it.symbol.toString() }
    override val activationCosts: List<String> = ActivationMana.costs(def).map { it.toString() }
    override val fixing: List<String> by lazy { ManaFixing.colors(def).map { it.symbol.toString() } }
    override val rewardsColors: Boolean by lazy { ManaFixing.rewardsColors(def) }
    override val fetchesBasic: Boolean by lazy { ManaFixing.fetchesBasic(def) }
    override val makesColorless: Boolean by lazy { ManaFixing.makesColorless(def) }
}

private class CardSummaryScorerCard(private val summary: CardSummary) : ScorerCard {
    override val name: String = summary.name
    override val manaCost: String = summary.manaCost ?: ""
    override val typeLine: String = summary.typeLine ?: ""
    override val cmc: Double = DraftsimMana.castingCmc(summary.manaCost ?: "")
    override val rarity: String? = summary.rarity?.lowercase()
    override val colors: List<String> = emptyList()
    override val colorIdentity: List<String> = emptyList()
    override val makesColorless: Boolean = summary.oracleText?.contains(COLORLESS_MANA_ABILITY) == true
}

/** "{T}: Add {C}." and its kin ("Add {C}{C}") — the summary's only trace of a colorless mana ability. */
private val COLORLESS_MANA_ABILITY = Regex("""\bAdd \{C}""")
