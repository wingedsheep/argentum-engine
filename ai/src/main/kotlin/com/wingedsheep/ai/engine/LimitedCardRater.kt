package com.wingedsheep.ai.engine

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.effects.BeholdEffect
import com.wingedsheep.sdk.scripting.effects.IterationSpace
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.ai.draftsim.DraftsimData
import com.wingedsheep.ai.engine.knowledge.ChosenBody
import com.wingedsheep.ai.engine.knowledge.EntryCounters
import com.wingedsheep.ai.engine.knowledge.AmountSign
import com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer
import com.wingedsheep.ai.engine.knowledge.DamageAmplifiers
import com.wingedsheep.ai.engine.knowledge.LifeGainLocks
import com.wingedsheep.ai.engine.knowledge.PreventionLocks
import com.wingedsheep.ai.engine.knowledge.VehicleBody
import com.wingedsheep.ai.engine.knowledge.DamageShields
import com.wingedsheep.ai.engine.knowledge.LossShields
import com.wingedsheep.ai.engine.knowledge.DiscardShields
import com.wingedsheep.ai.engine.knowledge.EffectWalker
import com.wingedsheep.ai.engine.knowledge.IntentTag
import com.wingedsheep.ai.engine.knowledge.TargetPolarityAnalyzer
import com.wingedsheep.ai.engine.knowledge.RemovalBreadth
import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.CanBlockAnyNumber
import com.wingedsheep.sdk.scripting.AttackPermanentCostAction
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantAttackUnlessPermanentCost
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.MustBlock
import com.wingedsheep.sdk.scripting.CascadeMayPutOntoBattlefield
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.EntersAsCopy
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.ReplacementEffect
import com.wingedsheep.sdk.scripting.StaticAbility
import com.wingedsheep.sdk.scripting.effects.*
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetPlayer
import com.wingedsheep.sdk.scripting.targets.TargetRequirement
import com.wingedsheep.sdk.scripting.values.DynamicAmount
import java.util.concurrent.ConcurrentHashMap
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Rates cards for limited (sealed/draft) play on a 0.0–5.0 scale.
 *
 * Three sources, best first: real 17Lands win-rate statistics where we have them, then the
 * vendored Draftsim pick ratings (which cover far more sets), then the structural heuristic below.
 *
 * Scale:
 *   5.0 = Bomb (wins the game by itself)
 *   4.0 = Premium removal or top-tier creature
 *   3.0 = Good playable (solid curve filler, decent effect)
 *   2.0 = Filler (playable but not exciting)
 *   1.0 = Borderline (only if desperate)
 *   0.0 = Unplayable
 */
object LimitedCardRater {

    @Serializable
    private data class CardRating(
        val winRate: Double? = null,
        val gihWinRate: Double? = null,
        val gameCount: Int? = null,
        val gihGameCount: Int? = null,
    )

    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Card name → 17Lands rating data, keyed by set code. Loaded lazily.
     *
     * This object is a process-wide singleton read from every AI instance, so the
     * cache must survive concurrent access — the arena runs games on N threads.
     */
    private val ratingsCache = ConcurrentHashMap<String, Map<String, CardRating>>()

    /**
     * Which sets have a 17Lands file, read from `/ratings/_manifest.json`.
     *
     * Phase 6 replaced a hardcoded `listOf("BLB")` with this. Shipping data for another set is now
     * a JSON file plus a line in the manifest — no Kotlin change — which is the point: the list
     * used to be a literal one contributor at a time would forget to update.
     */
    private val ratedSetCodes: List<String> by lazy {
        val text = LimitedCardRater::class.java.getResourceAsStream("/ratings/_manifest.json")
            ?.bufferedReader()?.use { it.readText() }
            ?: return@lazy emptyList()
        json.decodeFromString<List<String>>(text)
    }

    /** All loaded ratings merged (name → best available rating). */
    private val allRatings: Map<String, CardRating> by lazy {
        val merged = mutableMapOf<String, CardRating>()
        for (code in ratedSetCodes) {
            loadSetRatings(code).forEach { (name, rating) ->
                // Keep the entry with higher game count
                val existing = merged[name]
                if (existing == null || (rating.gameCount ?: 0) > (existing.gameCount ?: 0)) {
                    merged[name] = rating
                }
            }
        }
        merged
    }

    private fun loadSetRatings(setCode: String): Map<String, CardRating> {
        return ratingsCache.computeIfAbsent(setCode) {
            val resource = LimitedCardRater::class.java.getResourceAsStream("/ratings/$setCode.json")
            if (resource != null) {
                json.decodeFromString<Map<String, CardRating>>(resource.bufferedReader().readText())
            } else {
                emptyMap()
            }
        }
    }

    /**
     * The Draftsim-scale pick ratings, already on this rater's 0–5 scale and covering ~83 sets
     * — `DraftsimData`'s tables, merged across every set it ships. Most are vendored from the
     * Draftsim bundle; the sets the bundle never covered are first-party tables written on
     * the same scale (see `DraftsimData`'s class doc).
     *
     * The two rating stores are *not* duplicates, which is why this consolidates by **chaining**
     * rather than by deleting one: the `ratings/` resources are raw 17Lands win-rate data (one
     * set), and the `draftai/ratings/` resources are a curated pick rating (many sets). Preferring
     * the measured win rate and falling back to the curated rating gives the rater real data on far
     * more of the catalog than either store alone, with no new files.
     */
    private val draftsimRatings: Map<String, Double> by lazy {
        DraftsimData.tablesFor(DraftsimData.ratedSetCodes()).ratings
    }

    fun rate(card: CardDefinition): Double = measured(card)?.rating ?: heuristicRate(card)

    /** Where a [rate] came from — the first of the three sources that had an answer. */
    enum class Source {
        /** Basic lands are always 0. */
        BASIC_LAND,
        /** Non-basic lands are flat filler. */
        LAND,
        /** A 17Lands game-in-hand win rate with enough games behind it. */
        WIN_RATE,
        /** A Draftsim-scale pick table, vendored or first-party. */
        TABLE,
        /** The structural effect heuristic. */
        HEURISTIC,
    }

    /** One additive term of the heuristic — what one part of the card adds to its rating. */
    data class Term(val part: String, val value: Double, val detail: String? = null)

    /**
     * [rate], with its working shown, for a developer view. [rating] is exactly [rate]'s answer;
     * [heuristic] is always the heuristic's breakdown, even when a table outranked it, so a view can
     * show where the structural estimate disagrees with the measured one.
     */
    data class Explanation(
        val rating: Double,
        val source: Source,
        /** [Source.TABLE]: the table that rated it — the first rated set, in code order. */
        val tableSet: String? = null,
        /** [Source.WIN_RATE]: the game-in-hand win rate, and the games behind it. */
        val winRate: Double? = null,
        val games: Int? = null,
        val heuristic: List<Term>,
        val heuristicRating: Double,
    )

    fun explain(card: CardDefinition): Explanation {
        val terms = heuristicTerms(card)
        val heuristic = terms.sumOf { it.value }.coerceIn(0.0, 5.0)
        val measured = measured(card)
        if (measured == null) return Explanation(heuristicRate(card), Source.HEURISTIC, heuristic = terms, heuristicRating = heuristic)
        val tableSet = if (measured.source == Source.TABLE) {
            val key = DraftsimData.nameKey(card.name)
            DraftsimData.ratedSetCodes().sorted().firstOrNull { key in DraftsimData.tablesFor(listOf(it)).ratings }
        } else null
        return measured.copy(tableSet = tableSet, heuristic = terms, heuristicRating = heuristic)
    }

    /** The land rule, the win rate or the table — whichever answers first — else null. */
    private fun measured(card: CardDefinition): Explanation? {
        fun of(rating: Double, source: Source, winRate: Double? = null, games: Int? = null) =
            Explanation(rating, source, winRate = winRate, games = games, heuristic = emptyList(), heuristicRating = 0.0)
        // A basic the land station hands out costs no pick. Wastes and basic snow lands are played
        // only as opened or drafted, so they rate like the other lands a pool brings.
        if (card.typeLine.isFreelyAddedBasicLand) return of(0.0, Source.BASIC_LAND)
        if (card.typeLine.isLand) return of(1.5, Source.LAND) // a pool's own lands are decent filler

        // Try 17Lands data first
        val dataRating = allRatings[card.name]
        if (dataRating != null) {
            val winRate = dataRating.gihWinRate ?: dataRating.winRate
            if (winRate != null && (dataRating.gameCount ?: 0) >= 50) {
                return of(winRateToRating(winRate), Source.WIN_RATE, winRate, dataRating.gameCount)
            }
        }

        // Then the curated pick rating, which covers far more sets than the win-rate data.
        draftsimRatings[DraftsimData.nameKey(card.name)]?.let { return of(it.coerceIn(0.0, 5.0), Source.TABLE) }
        return null
    }

    /**
     * Convert a 17Lands win rate (typically 0.40–0.65) to a 0.0–5.0 rating.
     *
     * Mapping:
     *   0.45 (bad) → 1.0
     *   0.50 (average) → 2.5
     *   0.55 (good) → 3.5
     *   0.58 (great) → 4.0
     *   0.62+ (bomb) → 4.5–5.0
     *
     * Uses a piecewise linear mapping calibrated to 17Lands Premier Draft data.
     */
    private fun winRateToRating(winRate: Double): Double {
        return when {
            winRate >= 0.62 -> 5.0
            winRate >= 0.58 -> 4.0 + (winRate - 0.58) / (0.62 - 0.58) * 1.0
            winRate >= 0.55 -> 3.5 + (winRate - 0.55) / (0.58 - 0.55) * 0.5
            winRate >= 0.50 -> 2.5 + (winRate - 0.50) / (0.55 - 0.50) * 1.0
            winRate >= 0.45 -> 1.0 + (winRate - 0.45) / (0.50 - 0.45) * 1.5
            else -> 0.5
        }.coerceIn(0.0, 5.0)
    }

    /** A creature with 0 toughness and no way of its own to survive entering: near-unplayable. */
    private const val DIES_AS_IT_ENTERS_BASE = 0.5

    /** What a creature loses when it is sacrificed at the end of the turn it arrives. */
    private const val FLEETING_BODY_PENALTY = -1.0

    /** What an "or sacrifice it" payment every upkeep costs — as much as one per attack ([CantAttackUnlessPermanentCost]). */
    private const val UPKEEP_RENT_PENALTY = -0.5

    /** Heuristic base rating of a planeswalker, before its loyalty abilities and rarity. */
    private const val PLANESWALKER_BASE = 3.0

    internal fun heuristicRate(card: CardDefinition): Double {
        var rating = baseRating(card)
        rating += keywordBonus(card)
        rating += effectBonus(card)
        rating += staticBonus(card)
        rating += replacementBonus(card)
        rating += manaAbilityBonus(card)
        rating += cyclingBonus(card)
        rating += rarityBonus(card)
        rating += curveBonus(card)
        rating += selfDiscountBonus(card)
        rating += sorceryPumpPenalty(card)
        rating += fleetingBodyPenalty(card)
        rating += upkeepRentPenalty(card)
        return rating.coerceIn(0.0, 5.0)
    }

    /**
     * [heuristicRate] term by term, uncapped: the base, each keyword that moves the number, each
     * effect slot, rarity and curve. Sums to [heuristicRate] before its 0–5 clamp. Not on the hot
     * path — [heuristicRate] stays the one the AI calls.
     */
    private fun heuristicTerms(card: CardDefinition): List<Term> = buildList {
        add(Term("Base", baseRating(card), baseDetail(card)))
        for (keyword in card.keywords.sortedBy { it.name }) {
            val v = KEYWORD_BONUS[keyword] ?: continue
            add(Term(keyword.displayName, v))
        }
        // The same slots [effectBonus] sums ([EffectWalker.slots]).
        fun slot(part: String, slot: EffectWalker.Slot) {
            val value = slotValue(slot, card)
            if (value == 0.0) return
            val breadth = narrowDiscount(slot)
            val detail = listOfNotNull(
                slot.effect.description.takeIf { it.isNotBlank() },
                "activation costs ${slot.activationManaValue} mana, ×${activationDiscount(slot)}".takeIf { activationDiscount(slot) < 1.0 },
                "narrow removal, ×${"%.2f".format(java.util.Locale.ROOT, breadth)}".takeIf { breadth < 1.0 },
            ).joinToString(" — ").takeIf { it.isNotEmpty() }
            add(Term(part, value, detail))
        }
        // Numbered the way the AI-reading audit numbers abilities: activated abilities count the
        // mana ones [EffectWalker.slots] skips.
        val script = card.script
        val slots = EffectWalker.slots(script).iterator()
        script.spellEffect?.let { slot("Spell", slots.next()) }
        script.triggeredAbilities.indices.forEach { i -> slot("Triggered ability ${i + 1}", slots.next()) }
        script.replacementEffects.filterIsInstance<OnEnterRun>().indices.forEach { i -> slot("As it enters ${i + 1}", slots.next()) }
        script.sagaChapters.sortedBy { it.chapter }.forEach { slot("Chapter ${it.chapter}", slots.next()) }
        script.activatedAbilities.forEachIndexed { i, a ->
            if (!a.isManaAbility) slot("Activated ability ${i + 1}", slots.next())
        }
        script.staticAbilities.forEachIndexed { i, static ->
            val v = staticScore(static)
            if (v != 0.0) add(Term("Static ability ${i + 1}", v, static.description.takeIf { it.isNotBlank() }))
        }
        script.replacementEffects.forEachIndexed { i, replacement ->
            val v = replacementScore(replacement)
            if (v != 0.0) add(Term("Replacement effect ${i + 1}", v, replacement.description.takeIf { it.isNotBlank() }))
        }
        manaAbilityBonus(card).takeIf { it != 0.0 }?.let { add(Term("Mana ability", it, "a mana source that isn't a land")) }
        cyclingBonus(card).takeIf { it != 0.0 }?.let { add(Term("Cycling", it, "discards itself for a fresh card or a land when it isn't wanted")) }
        rarityBonus(card).takeIf { it != 0.0 }?.let { add(Term("Rarity", it, card.metadata.rarity.name.lowercase())) }
        curveBonus(card).takeIf { it != 0.0 }?.let { add(Term("Curve", it, "mana value ${card.cmc}")) }
        selfDiscountBonus(card).takeIf { it != 0.0 }?.let {
            add(Term("Self discount", it, "costs less to cast as the board builds, so the printed mana value overstates the body"))
        }
        sorceryPumpPenalty(card).takeIf { it != 0.0 }?.let {
            add(Term("Sorcery pump", it, "temporary single-creature stats without surprise or lasting value, mana value ${card.cmc}"))
        }
        fleetingBodyPenalty(card).takeIf { it != 0.0 }?.let {
            add(Term("Fleeting body", it, "sacrificed at the end step, so it attacks once and never blocks"))
        }
        upkeepRentPenalty(card).takeIf { it != 0.0 }?.let {
            add(Term("Upkeep cost", it, "sacrificed unless its controller pays every upkeep"))
        }
    }

    /**
     * "At the beginning of the end step, sacrifice this creature" (Ball Lightning, Lightning
     * Serpent): the base prices a body that stays, and this one gets a single attack and never
     * blocks. Only the unconditional sacrifice qualifies — "unless it was kicked" (Skizzik) can stay.
     */
    private fun fleetingBodyPenalty(card: CardDefinition): Double {
        if (!card.typeLine.isCreature) return 0.0
        val leaves = card.script.triggeredAbilities.any { trigger ->
            val step = trigger.trigger as? EventPattern.StepEvent
            step?.step == Step.END && trigger.interveningIf == null && Zone.BATTLEFIELD in trigger.activeZones &&
                (trigger.effect == SacrificeSelfEffect ||
                    (trigger.effect as? SacrificeTargetEffect)?.target == EffectTarget.Self)
        }
        return if (leaves) FLEETING_BODY_PENALTY else 0.0
    }

    /**
     * "At the beginning of your upkeep, sacrifice this creature unless you …" (Gurzigost, Anurid
     * Scavenger): a body kept only while the payments last, which the base prices as if it were free.
     * Echo asks once and carries its own condition, so it doesn't qualify.
     */
    private fun upkeepRentPenalty(card: CardDefinition): Double {
        if (!card.typeLine.isCreature || Keyword.ECHO in card.keywords) return 0.0
        val rented = card.script.triggeredAbilities.any { trigger ->
            val step = trigger.trigger as? EventPattern.StepEvent
            step?.step == Step.UPKEEP && step.player == com.wingedsheep.sdk.scripting.references.Player.You && !step.firstUpkeepOfGame &&
                trigger.interveningIf == null && Zone.BATTLEFIELD in trigger.activeZones &&
                CardIntentAnalyzer.sacrificesUnlessPaid(trigger.effect)
        }
        return if (rented) UPKEEP_RENT_PENALTY else 0.0
    }

    /**
     * A single-creature sorcery pump spends a card before the opponent chooses blocks, and its
     * stats disappear after that fight. The generic stats sum otherwise prices a four-mana +5/+5
     * like premium removal. Discount the missing surprise and the mana committed to that one turn.
     * Only the plain pump, optionally forcing one blocker, qualifies: drawing a card, lasting
     * counters, evasion, Lure's team-wide opening and mass pumps retain their own valuations.
     */
    private fun sorceryPumpPenalty(card: CardDefinition): Double {
        if (!card.typeLine.isSorcery) return 0.0
        val effect = card.script.spellEffect ?: return 0.0
        val leaves = EffectWalker.leaves(effect)
        val pump = leaves.filterIsInstance<ModifyStatsEffect>().singleOrNull() ?: return 0.0
        if (pump.duration != Duration.EndOfTurn ||
            AmountSign.of(pump.powerModifier) !in setOf(AmountSign.GAIN, AmountSign.ZERO) ||
            AmountSign.of(pump.toughnessModifier) !in setOf(AmountSign.GAIN, AmountSign.ZERO)
        ) return 0.0
        // A group or source target is not the single targeted creature this discount describes.
        if (pump.target !is com.wingedsheep.sdk.scripting.targets.EffectTarget.BoundVariable &&
            pump.target !is com.wingedsheep.sdk.scripting.targets.EffectTarget.ContextTarget
        ) return 0.0
        if (card.script.targetRequirements.size != 1 || card.script.targetRequirements.single().count != 1) return 0.0
        if (leaves.any { it !== pump &&
                !(it is MustBeBlockedEffect && !it.allCreatures && it.target == pump.target)
            }) return 0.0
        return -(0.4 + 0.35 * card.cmc)
    }

    private fun baseDetail(card: CardDefinition): String = vehicleCrew(card)?.let { crew ->
        val stats = card.creatureStats!!
        "Vehicle, ${stats.basePower!! + stats.baseToughness!!} stats for ${card.cmc.coerceAtLeast(1)} mana, crew $crew"
    } ?: when {
        card.typeLine.isCreature -> {
            val chosen = ChosenBody.of(card)
            val (addedPower, addedToughness) = EntryCounters.statChange(card)
            val p = chosen?.power ?: card.creatureStats?.basePower?.plus(addedPower)
            val t = chosen?.toughness ?: card.creatureStats?.baseToughness?.plus(addedToughness)
            if (p == null || t == null) "creature with variable stats"
            else "creature, ${p + t} stats for ${card.cmc.coerceAtLeast(1)} mana"
        }
        CardType.PLANESWALKER in card.typeLine.cardTypes -> "planeswalker"
        card.typeLine.isInstant -> "instant"
        card.typeLine.isSorcery -> "sorcery"
        card.typeLine.isEnchantment -> "enchantment"
        card.typeLine.isArtifact -> "artifact"
        else -> "other"
    }

    /**
     * Base rating of a body with [power]/[toughness] for [manaValue] mana: total stats per mana.
     */
    private fun statEfficiencyRating(power: Int, toughness: Int, manaValue: Int): Double {
        val cmc = manaValue.coerceAtLeast(1)

        // Stat efficiency: total stats vs CMC
        val statTotal = power + toughness
        val efficiency = statTotal.toDouble() / cmc

        // Base: 2.0 for average, scale with efficiency
        // A 2/2 for 2 (efficiency=2.0) is average
        // A 3/3 for 3 (efficiency=2.0) is average
        // A 4/4 for 3 (efficiency=2.67) is good
        // A 2/1 for 1 (efficiency=3.0) is aggressive
        return when {
            efficiency >= 3.0 -> 3.0
            efficiency >= 2.5 -> 2.7
            efficiency >= 2.0 -> 2.3
            efficiency >= 1.5 -> 2.0
            else -> 1.5
        }
    }

    /** The Crew N of a Vehicle with a printed body, or null for anything else. */
    private fun vehicleCrew(card: CardDefinition): Int? {
        if (card.typeLine.isCreature) return null
        val stats = card.creatureStats ?: return null
        if (stats.basePower == null || stats.baseToughness == null) return null
        return VehicleBody.printedCrew(card)
    }

    /**
     * Base rating from creature efficiency or spell type.
     */
    private fun baseRating(card: CardDefinition): Double {
        vehicleCrew(card)?.let { crew ->
            // A Vehicle's body, rated as the creature it becomes, less what tapping the crew costs
            // ([VehicleBody.DRAFT_CREW_PENALTY] a point) — never below a blank artifact's base.
            val stats = card.creatureStats!!
            return (statEfficiencyRating(stats.basePower!!, stats.baseToughness!!, card.cmc) -
                VehicleBody.DRAFT_CREW_PENALTY * crew).coerceAtLeast(1.5)
        }
        if (card.typeLine.isCreature) {
            // "It becomes your choice of 5/1 or 1/5": the body is the option, not the printed star/star.
            ChosenBody.of(card)?.let { return statEfficiencyRating(it.power, it.toughness, card.cmc) }
            val stats = card.creatureStats ?: return 1.5
            val power = stats.basePower ?: return 2.0 // dynamic stats are usually good
            val toughness = stats.baseToughness ?: return 2.0
            // A printed 0 toughness with nothing of its own to raise it (Force of Savagery's 8/0) dies
            // as it enters: its power is only there for a deck that already has an anthem out. One
            // that enters with counters or raises itself (a Hydra, a Clockwork creature) does survive.
            if (toughness <= 0 && card.script.replacementEffects.isEmpty() && card.script.staticAbilities.isEmpty()) {
                return DIES_AS_IT_ENTERS_BASE
            }
            // "Enters with four +1/+1 counters" (Phantom Wurm's 2/0) is a 6/4 body.
            val (addedPower, addedToughness) = EntryCounters.statChange(card)
            return statEfficiencyRating(power + addedPower, toughness + addedToughness, card.cmc)
        }

        // A planeswalker is a repeatable engine that has to be attacked to be answered — in limited
        // nearly every one is a first-pick. Its loyalty abilities still add their own effect value
        // on top (as activated abilities), but most of what a walker does — a fresh token, a card,
        // a counter every turn while soaking damage — is the recurrence, which no single effect
        // leaf captures. Without this floor the generic "other permanent" 1.5 put a five-mana
        // rare walker below a vanilla 3/9.
        if (CardType.PLANESWALKER in card.typeLine.cardTypes) return PLANESWALKER_BASE

        // Non-creature spells
        return when {
            card.typeLine.isInstant -> 2.2   // instants are flexible
            card.typeLine.isSorcery -> 2.0
            card.typeLine.isEnchantment -> 1.8
            card.typeLine.isArtifact -> 1.5
            else -> 1.5
        }
    }

    /**
     * Bonus for combat-relevant keywords.
     */
    private fun keywordBonus(card: CardDefinition): Double =
        card.keywords.sumOf { KEYWORD_BONUS[it] ?: 0.0 }

    /** What each combat-relevant keyword adds to a limited rating; one table, read by both paths. */
    private val KEYWORD_BONUS: Map<Keyword, Double> = mapOf(
        // Evasion (most valuable in limited)
        Keyword.FLYING to 0.8,
        Keyword.MENACE to 0.4,
        Keyword.INTIMIDATE to 0.4,
        Keyword.FEAR to 0.3,
        Keyword.SHADOW to 0.5,
        Keyword.SKULK to 0.3,
        Keyword.TRAMPLE to 0.3,
        // Combat keywords
        Keyword.FIRST_STRIKE to 0.4,
        Keyword.DOUBLE_STRIKE to 0.8,
        Keyword.DEATHTOUCH to 0.5,
        Keyword.LIFELINK to 0.4,
        Keyword.VIGILANCE to 0.2,
        Keyword.AFFLICT to 0.3,
        // +1/+1 to a lone attacker every turn, from any permanent type (Cathedral of War).
        Keyword.EXALTED to 0.3,
        // +N/+N in every fight it is in.
        Keyword.BUSHIDO to 0.3,
        // A card off the top of the opponent's library per hit; processors' fuel.
        Keyword.INGEST to 0.1,
        // Shared payment can bring a spell online early, but another player must agree.
        Keyword.ASSIST to 0.1,
        // Speed
        Keyword.HASTE to 0.3,
        Keyword.FLASH to 0.3,
        // Defense
        Keyword.INDESTRUCTIBLE to 0.6,
        // Every hit on it, combat or burn, is smaller by N.
        Keyword.ABSORB to 0.3,
        Keyword.HEXPROOF to 0.4,
        Keyword.REACH to 0.2,
        // Negative
        Keyword.DEFENDER to -0.5,
        // Landwalk (situational but free wins)
        Keyword.SWAMPWALK to 0.2,
        Keyword.FORESTWALK to 0.2,
        Keyword.ISLANDWALK to 0.2,
        Keyword.MOUNTAINWALK to 0.2,
        Keyword.PLAINSWALK to 0.2,
    )

    /**
     * Bonus for spell/ability effects. Walks the effect tree to detect
     * removal, card draw, tokens, and other high-value effects.
     *
     * The traversal — which script slots count, how much each is discounted, how gates and
     * composites fold — lives in [EffectWalker], shared with
     * [com.wingedsheep.ai.engine.knowledge.CardIntentAnalyzer]. Only the leaf scoring below is
     * this rater's own — plus opening a pipeline's "if those cards include" leaf onto both branches,
     * which [EffectWalker.leaves] keeps whole.
     */
    private fun effectBonus(card: CardDefinition): Double =
        EffectWalker.slots(card.script).sumOf { slotValue(it, card) }

    /**
     * One slot's effect value — its leaves folded, plus what its pipelines add up to — discounted
     * for where it lives and, when it is removal that can aim
     * at only a sliver of what an opponent plays — for how narrow it is ([narrowDiscount]).
     */
    internal fun slotValue(slot: EffectWalker.Slot, card: CardDefinition): Double {
        // The hit on our own creature limits which cards it can safely exile. It earns no removal bonus.
        val value = if (CardIntentAnalyzer.exiledCardHitsSource(slot.effect, slot.targets)) {
            TAG_VALUE.getValue(IntentTag.GRAVEYARD_HATE)
        } else {
            EffectWalker.fold(slot.effect, LimitedScoreFold(slot.targets, card)) +
                pipelineScore(slot.effect, slot.targets, slot.turnAhead, card)
        }
        return value * slot.origin.discount * narrowDiscount(slot) * activationDiscount(slot)
    }

    // Four-mana activations are already slow; above that, retain only the share likely to be used.
    private fun activationDiscount(slot: EffectWalker.Slot): Double =
        if (slot.origin == EffectWalker.Origin.ACTIVATED) 4.0 / slot.activationManaValue.coerceAtLeast(4) else 1.0

    /**
     * 1.0 for removal that can aim at most of the table ([RemovalBreadth] of [FULL_BREADTH] or more)
     * and for every non-removal slot; down to [NARROWEST_SHARE] for removal that can aim at nothing
     * an opponent is likely to have — a spot spell or a sweeper ("destroy all white creatures").
     * Execute ("destroy target white creature") reaches three of the
     * eighteen probe creatures, so its slot — the removal and the card it draws — keeps under half
     * its value: in a deck that doesn't know its opponent, the card is usually a cantrip.
     */
    private fun narrowDiscount(slot: EffectWalker.Slot): Double = breadthDiscount(slot) * entryWindowDiscount(slot)

    /**
     * [RECENT_ENTRY_SHARE] for removal that can only aim at a creature that entered since its
     * caster's last turn ended (Premature Burial): it answers what the opponent just played, never
     * the threat already on the board. [RemovalBreadth] reads printed cards, so it can't see this
     * game-state window; 1.0 for everything else.
     */
    private fun entryWindowDiscount(slot: EffectWalker.Slot): Double =
        if (RemovalBreadth.isRemoval(slot) && slot.targets.any(::aimsAtRecentEntries)) RECENT_ENTRY_SHARE else 1.0

    /** Whether [requirement] can only aim at an object that entered since its caster's last turn ended. */
    private fun aimsAtRecentEntries(requirement: TargetRequirement): Boolean =
        (requirement as? com.wingedsheep.sdk.scripting.targets.TargetObject)?.filter?.baseFilter?.statePredicates
            ?.any { it == com.wingedsheep.sdk.scripting.predicates.StatePredicate.EnteredSinceYourLastTurnEnded } == true

    /** The share of its value removal keeps when it can only reach creatures that just entered. */
    private const val RECENT_ENTRY_SHARE = 0.7

    private fun breadthDiscount(slot: EffectWalker.Slot): Double {
        // A slot aiming only off the table (null) isn't removal to discount: the heuristic prices
        // its graveyard or hand effect as whatever it is.
        val breadth = RemovalBreadth.forLimitedSlot(slot) ?: return 1.0
        if (breadth >= FULL_BREADTH) return 1.0
        if (!RemovalBreadth.isRemoval(slot)) return 1.0
        return NARROWEST_SHARE + (1 - NARROWEST_SHARE) * breadth / FULL_BREADTH
    }

    /** Removal breadth from which a slot is rated in full: Doom Blade (15/18), Smother (12/18). */
    private const val FULL_BREADTH = 0.6

    /** The share of its value a removal slot that can aim at nothing keeps. */
    private const val NARROWEST_SHARE = 0.2

    /** A counterspell that can only aim at the spell cast Nth this turn (Second Guess). */
    private const val NTH_SPELL_COUNTER = 0.3

    /** Whether [requirement] can only aim at a spell in one position of the turn's cast order. */
    private fun aimsAtOneCastPosition(requirement: TargetRequirement): Boolean =
        (requirement as? com.wingedsheep.sdk.scripting.targets.TargetObject)?.filter?.baseFilter?.statePredicates
            ?.any { it is com.wingedsheep.sdk.scripting.predicates.StatePredicate.WasCast && it.nthSpellThisTurn != null } == true

    /** What one effect is worth to a limited rating — the leaf scores folded over its tree. */
    internal fun effectValue(effect: Effect): Double = EffectWalker.fold(effect, LimitedScoreFold())

    /** What a keyword adds to a limited rating, or 0 for one the table doesn't price. */
    internal fun keywordValue(keyword: Keyword): Double = KEYWORD_BONUS[keyword] ?: 0.0

    /**
     * What the card's static abilities are worth — an Aura's or Equipment's bonus, an anthem, a
     * keyword it grants, a Pacifism lock. [EffectWalker.slots] leaves statics out, so before this a
     * card whose whole text is a static scored its base alone.
     */
    private fun staticBonus(card: CardDefinition): Double = card.script.staticAbilities.sumOf { staticScore(it) }

    /**
     * One static ability, priced by [CardIntentAnalyzer]'s reading of it. A stat bonus is priced by
     * its size: on the creature it is attached to like a pump, battlefield-wide like an anthem.
     */
    private fun staticScore(static: StaticAbility): Double {
        if (static is ConditionalStaticAbility) return staticScore(static.ability) * 0.6
        // A keyword the creature grants itself is a keyword on its body, priced like a printed one.
        if (static is GrantKeyword && static.filter.scope == Scope.Self) {
            val keyword = CardIntentAnalyzer.grantedKeyword(static.keyword)
            keyword?.let { KEYWORD_BONUS[it] }?.let { return it }
        }
        when (static) {
            is CanBlockAdditionalForCreatureGroup ->
                // A dynamic count (one per Equipment attached) is valued as a single expected block.
                return 0.2 * (if (static.dynamicCount != null) 1 else static.count).coerceIn(0, 3)
            // "Can block any number of creatures" (Palace Guard): priced as the capped extra block.
            is CanBlockAnyNumber -> if (static.filter.scope == Scope.Self) return 0.2 * com.wingedsheep.ai.engine.evaluation.BoardPresence.ANY_NUMBER_EXTRA_BLOCKS
            // "Can block Dragons as though it had reach" (Dragon Hunter), "… creatures with shadow as
            // though they didn't have shadow" (Aetherflame Wall, Aether Web): one evasion class it can
            // now wall — narrower than a whole extra block, so half of one.
            is com.wingedsheep.sdk.scripting.CanBlockAsThough -> return 0.1
            is CantBlock -> if (static.filter.scope == Scope.Self) return -0.3
            // Conditional forms (Giant Turtle) land near "can't attack alone" after the 0.6 above.
            is CantAttack -> if (static.filter.scope == Scope.Self) return -0.5
            is CantAttackUnlessCoAttacker -> if (static.filter.scope == Scope.Self) return -0.3
            // "Can't attack unless you sacrifice two Islands" (Leviathan) costs a permanent per
            // attack; "unless you return an enchantment you control" (Floodtide Serpent) only the
            // tempo of recasting it — and attacks not at all without one.
            is CantAttackUnlessPermanentCost -> return when (static.action) {
                AttackPermanentCostAction.SACRIFICE -> -0.5
                AttackPermanentCostAction.RETURN_TO_HAND -> -0.3
            }
            // Tapping another body ties up a potential attacker or blocker on each declaration.
            is com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay -> if (static.tapUndeclared != null) {
                return (if (static.appliesToAttacking) -0.3 else 0.0) + (if (static.appliesToBlocking) -0.2 else 0.0)
            }
            is CantBlockUnlessCoBlocker -> if (static.filter.scope == Scope.Self) return -0.2
            // "Attacks each combat if able" sends it into bad attacks; "blocks each combat if able"
            // into bad blocks, a milder cost since a block is usually wanted anyway.
            is MustAttack -> if (static.filter.scope == Scope.Self) return -0.2
            is MustBlock -> if (static.filter.scope == Scope.Self) return -0.1
            // "You can't win the game and your opponents can't lose the game" (Abyssal Persecutor):
            // the game can't close until its controller removes it themselves — a real price on a
            // bomb body, about "can't block" per half.
            is com.wingedsheep.sdk.scripting.GrantCantLoseGame ->
                if (static.affected != com.wingedsheep.sdk.scripting.references.Player.You) return -0.3
            is com.wingedsheep.sdk.scripting.GrantCantWinGame ->
                if (static.affected == com.wingedsheep.sdk.scripting.references.Player.You) return -0.3
            // "Creature spells you cast cost {1} more" (Geist-Fueled Scarecrow): every matching
            // spell costs one more mana, often a turn late — the price of its body, a little under "can't block".
            is ModifySpellCost -> if (CardIntentAnalyzer.ownSpellsOnly(static.target) &&
                CardIntentAnalyzer.taxes(static.modification)
            ) return -0.2
            // "You can't cast creature spells" (Steel Golem): some of our own spells can't be cast at
            // all while it is out — a steeper price than a tax. One that only applies some of the
            // time (Fires of Invention's "only during your turn") costs about what a tax does.
            is com.wingedsheep.sdk.scripting.PlayersCantCastSpells ->
                if (static.affected == com.wingedsheep.sdk.scripting.references.Player.You) {
                    return if (static.condition == null) -0.5 else -0.2
                }
            // "As you cascade, you may put a land card from among the exiled cards onto the battlefield
            // tapped" (Averna, the Chaos Bloom): a land per cascade, so it pays off only in a deck that
            // cascades — half a ramp term, like a conditional static.
            is CascadeMayPutOntoBattlefield -> return tagValue(CardIntentAnalyzer.staticTags(static)) * 0.5
            // "You may pay {0} rather than pay the echo cost for permanents you control"
            // (Thick-Skinned Goblin): a free upkeep for each echo permanent the deck plays — a payoff
            // only in a deck with that keyword, priced like a narrow conditional static.
            is com.wingedsheep.sdk.scripting.FreeKeywordCosts -> return FREE_KEYWORD_COSTS_VALUE
            else -> Unit
        }
        if (static is ModifyStats) {
            val total = static.powerBonus + static.toughnessBonus
            if (total > 0) {
                return if (static.filter.scope == Scope.Battlefield) {
                    (total * ANTHEM_PER_STAT).coerceAtMost(ANTHEM_CAP)
                } else {
                    total * PUMP_PER_STAT
                }
            }
        }
        return tagValue(CardIntentAnalyzer.staticTags(static))
    }

    /**
     * Printed replacement payoffs: entering as a copy of the best creature, and multiplying
     * damage from our sources. Neither payoff is reflected in the printed body.
     */
    private fun replacementBonus(card: CardDefinition): Double =
        card.script.replacementEffects.sumOf { replacementScore(it) }

    private fun replacementScore(replacement: ReplacementEffect): Double = when {
        replacement is EntersAsCopy && replacement.copyOf == null &&
            replacement.copyFilter.cardPredicates.any { it == CardPredicate.IsCreature } ->
            // A gate (raid) means it often enters as its printed self: half the value.
            ENTRY_COPY_VALUE * (if (replacement.condition != null) 0.5 else 1.0)
        // A second life for its controller (Exquisite Archangel): about a removal spell's worth
        // of game the opponent has to win twice.
        LossShields.reads(replacement) -> LOSS_SHIELD_VALUE
        // Future creatures only, so discount the immediate benefit of a team-wide anthem.
        CardIntentAnalyzer.growsAllEntrants(replacement) -> TAG_VALUE.getValue(IntentTag.ANTHEM) * 0.5
        // A creature's "prevent all damage that would be dealt to this creature" (Gloom Surgeon), or
        // the same at a counter each time (Phantom Wurm).
        DamageShields.selfShieldValue(replacement) > 0.0 -> DamageShields.selfShieldValue(replacement)
        // "If an effect causes you to discard a card, you may put it on top of your library
        // instead" (Library of Leng, Nephalia Academy): undoes discard spells, which are rare.
        DiscardShields.reads(replacement) -> TAG_VALUE.getValue(IntentTag.DISCARD_SHIELD)
        // "Your opponents can't gain life" (Archfiend of Despair), "if an opponent would gain
        // life, that player loses that much life instead" (Tainted Remedy): a lifegain hoser.
        LifeGainLocks.reads(replacement) -> TAG_VALUE.getValue(IntentTag.LIFEGAIN_LOCK)
        // "Damage can't be prevented" (Leyline of Punishment): blanks the opponent's fogs and shields.
        PreventionLocks.reads(replacement) -> TAG_VALUE.getValue(IntentTag.PREVENTION_LOCK)
        // Tribute's counters (CR 702.104a): +1/+1 counters an *opponent* may put on it as it enters,
        // instead of letting its "if tribute wasn't paid" trigger through. The trigger is priced
        // in its own slot; the counters are the other half of the bargain, and since the opponent
        // picks whichever hurts them less, a share of a counter each, capped at one self-counter leaf.
        replacement is EntersWithCounters && replacement.placedBy == Player.AnOpponent &&
            replacement.counterType == CounterType.PLUS_ONE_PLUS_ONE ->
            (TRIBUTE_COUNTER_VALUE * replacement.count).coerceAtMost(SELF_COUNTER_VALUE)
        else -> DamageAmplifiers.pickValue(replacement)
    }

    /** A self-cast discount ("costs {X} less, where X is your devotion") — about two mana off the printed body. */
    private const val SELF_DISCOUNT_SCORE = 0.8

    /** One +1/+1 counter an opponent may hand over as Tribute — see [replacementScore]. */
    private const val TRIBUTE_COUNTER_VALUE = 0.1

    /** What a +1/+1 counter put on the card itself is worth as an effect leaf. */
    private const val SELF_COUNTER_VALUE = 0.4

    /** "If you would lose the game, instead …" — the opponent has to win the game twice. */
    private const val LOSS_SHIELD_VALUE = 0.8

    /** A copy of the best creature in play, chosen as it enters — about a solid playable's worth. */
    private const val ENTRY_COPY_VALUE = 1.4

    /**
     * A non-land card with a mana ability is a mana source — [EffectWalker.slots] skips mana
     * abilities, as cost rather than payoff, so a mana rock or a dork read as [IntentTag.RAMP]
     * and was rated as its body alone.
     */
    private fun manaAbilityBonus(card: CardDefinition): Double =
        if (!card.typeLine.isLand && card.script.activatedAbilities.any { it.isManaAbility }) TAG_VALUE.getValue(IntentTag.RAMP)
        else 0.0

    /**
     * Cycling and its typed variants (basic landcycling, Forestcycling …) live in
     * [CardDefinition.keywordAbilities], which neither [keywordBonus] nor the effect slots see: a
     * seven-mana fatty with basic landcycling was rated as the body alone. The option to trade a
     * dead draw for a card — or the land it is short of — is worth a small, flat bonus.
     */
    private fun cyclingBonus(card: CardDefinition): Double =
        if (card.hasCycling) CYCLING_BONUS else 0.0

    private const val CYCLING_BONUS = 0.3
    private const val FREE_KEYWORD_COSTS_VALUE = 0.2

    /**
     * What a reading is worth when no leaf below prices the effect by its own fields: the highest
     * value among [tags]. This is what keeps the rating following the intent readers — teach
     * [CardIntentAnalyzer] a new effect and it is priced here with no second edit.
     */
    private fun tagValue(tags: Set<IntentTag>): Double = tags.maxOfOrNull { TAG_VALUE[it] ?: 0.0 } ?: 0.0

    /**
     * "Exile up to one target instant or sorcery card from your graveyard. You may cast that card
     * until the end of your next turn" (Scholar of Combustion, Practiced Scrollsmith): the chosen
     * graveyard card exiled and granted a cast is the return to hand it stands for — recursion, as
     * [CardIntentAnalyzer] reads it. A token copy of the exiled card (Hour of Eternity) is priced at
     * its own token leaf instead, so only a cast or play grant counts here.
     */
    private fun recastsChosenGraveyardTargets(root: Effect, targets: List<TargetRequirement>): Boolean =
        CardIntentAnalyzer.exilesChosenGraveyardTargetsToUse(root, targets) &&
            EffectWalker.leaves(root).any {
                it is GrantMayPlayFromExileEffect || it is GrantFreeCastTargetFromExileEffect ||
                    it is GrantPlayWithoutPayingCostEffect
            }

    /**
     * What the gather → move pipelines in a slot are worth. [EffectWalker] stops at pipeline stages,
     * and a gather or a move is worth nothing alone, so "destroy all creatures" and "look at the top
     * three, put one into your hand" scored zero. [CardIntentAnalyzer.pipelineTags] reads what the
     * stages add up to; this prices that reading like the leaf it stands for — a wrath or a picked
     * destroy like a destroy, a dig like one card drawn, a wish like a tutor — and graveyard targets the pipeline brings
     * onto our battlefield, however it splits them first (Boneyard Parley's piles), or exiles to
     * cast again ([recastsChosenGraveyardTargets]), like the recursion they are.
     */
    private fun pipelineScore(root: Effect, targets: List<TargetRequirement>, turnAhead: Boolean = false, card: CardDefinition? = null): Double {
        if (CardIntentAnalyzer.givesOthersFreeEntry(root)) return -TAG_VALUE.getValue(IntentTag.FREE_SPELL)
        val reanimation = if (CardIntentAnalyzer.reanimatesChosenGraveyardTargets(root, targets) ||
            recastsChosenGraveyardTargets(root, targets)
        ) {
            TAG_VALUE.getValue(IntentTag.RECURSION)
        } else 0.0
        // An exile into a pile the card may cast from (Maralen, Rona) is the dig it splits into two abilities.
        val pileCast = card?.let { CardIntentAnalyzer.pileCastTags(listOf(it.script) + it.cardFaces.map { face -> face.script }) }.orEmpty()
        val tags = CardIntentAnalyzer.pipelineTags(root, turnAhead, pileCast = pileCast)
        // Chosen permanents returned to hand together (Turbulent Dreams, Churning Eddy): the
        // single-target bounce, once — a save when only our own can be chosen (Paradoxical Outcome).
        val bounce = if (EffectWalker.leaves(root).any {
                it is MoveCollectionEffect && CardIntentAnalyzer.bouncesChosenTargets(it, root, targets)
            }
        ) {
            if (TargetPolarityAnalyzer.permanentSlots(targets).all { TargetPolarityAnalyzer.returnsToOurHand(targets[it]) }) OWN_BOUNCE_SCORE
            else BOUNCE_SCORE
        } else 0.0
        val flashbackTutor = targets.any { it is TargetPlayer } &&
            TargetPolarityAnalyzer.flashbackTutorSlot(EffectWalker.leaves(root), targets) != null
        if (tags.isEmpty() && !flashbackTutor) return reanimation + bounce
        var score = reanimation + bounce
        if (IntentTag.REMOVAL in tags) score += DESTROY_SCORE
        if (IntentTag.DRAW in tags) score += DRAW_PER_CARD
        // Cards off the top to play this turn only (Act on Impulse): a card drawn, less the ones
        // the turn's mana can't reach before cleanup.
        else if (IntentTag.IMPULSE in tags) score += TAG_VALUE.getValue(IntentTag.IMPULSE)
        // A spell cast for free off the pile this turn only (Maralen): no card banked, the cast itself.
        else if (IntentTag.FREE_SPELL in tags) score += TAG_VALUE.getValue(IntentTag.FREE_SPELL)
        if (IntentTag.GRAVEYARD_HATE in tags) score += TAG_VALUE.getValue(IntentTag.GRAVEYARD_HATE)
        // A gather from our own graveyard moved back to hand or play with no target to name it
        // ("return a card at random from your graveyard to your hand", Fossil Find): the regrowth
        // reading prices like the targeted return it stands for — once, if not already priced above.
        // Only that reading: graveyard refills, linked-exile releases and every-graveyard returns
        // also tag RECURSION but are priced (or not) by their own terms.
        val banksForCasting = IntentTag.IMPULSE in pileCast && IntentTag.RECURSION in tags
        if (reanimation == 0.0 && (banksForCasting || CardIntentAnalyzer.regrowsOwnGraveyard(root))) {
            score += TAG_VALUE.getValue(IntentTag.RECURSION)
        }
        // Cards taken out of another player's hand by a gather → move pipeline (Null Summoner's
        // "choose a nonland card from it; exile that card", Cranial Extraction's named search):
        // no single leaf says discard, so the pipeline reading prices it.
        if (IntentTag.DISCARD in tags) score += TAG_VALUE.getValue(IntentTag.DISCARD)
        // A wish (Burning Wish): the sideboard gather and the move to hand read as nothing alone.
        // A targeted flashback tutor also needs the whole pipeline to tell whose spells it finds.
        if (IntentTag.TUTOR in tags || flashbackTutor) score += TAG_VALUE.getValue(IntentTag.TUTOR)
        // "Reveals cards until they reveal a land card, then puts them into their graveyard"
        // (Mirko Vosk, Tunnel Vision): a mill of unknown depth no single leaf says. A library
        // exile toward an empty library (Supreme Inquisitor) tags MILL too, but isn't priced here.
        if (IntentTag.MILL in tags && revealsUntilMatch(root)) score += REVEAL_UNTIL_MILL_SCORE
        return score
    }

    /** Whether [body] walks a library until a match ("reveal cards until ..."), the gather a reveal-until mill reads from. */
    private fun revealsUntilMatch(body: Effect): Boolean =
        EffectWalker.payoffLeaves(body).any { it is com.wingedsheep.sdk.scripting.effects.GatherUntilMatchEffect }

    /** How a limited rating folds an effect tree. See [EffectWalker.Fold]. */
    private class LimitedScoreFold(
        private val targets: List<TargetRequirement> = emptyList(),
        private val source: CardDefinition? = null,
        /** The players a loop around this body visits: its `you` is each of them in turn, not us. */
        private val visiting: Player? = null,
    ) : EffectWalker.Fold<Double> {
        /**
         * Life taken from the body's `you`: a price when that is us ("it deals 7 damage to you", Liege of
         * the Pit; "you lose 1 life", Herald of Torment's upkeep), a clock when a loop visits only our
         * opponents ("7 damage to each opponent", Stormbreath Dragon), and even when it visits everyone
         * (Earthquake).
         */
        private fun lifeTakenFromYou(): Double = when {
            visiting == null || visiting == Player.You -> -LIFE_LOSS_SCORE
            CardIntentAnalyzer.runsForYou(visiting) -> 0.0
            else -> LIFE_LOSS_SCORE
        }

        override fun blink(exile: MoveToZoneEffect, returns: MoveToZoneEffect): Double = 0.3

        /**
         * A pipeline's "if those cards include …" branch scores as a conditional over both sides —
         * the same reading [EffectWalker.payoffLeaves] gives the intent and polarity readers.
         */
        override fun leaf(effect: Effect): Double =
            if (effect is ConditionalOnCollectionEffect) {
                conditional(
                    EffectWalker.fold(effect.ifNotEmpty, this),
                    effect.ifEmpty?.let { EffectWalker.fold(it, this) },
                )
            } else if (effect is BeholdEffect) {
                // "Behold a Dragon. If you do, …" (Sarkhan, Dragon Ascendant): the payoff waits on a
                // card to show, so it scores as the conditional it is.
                conditional(
                    effect.ifBeheld?.let { EffectWalker.fold(it, this) } ?: 0.0,
                    effect.otherwise?.let { EffectWalker.fold(it, this) },
                )
            } else if (effect is DealDamageEffect && TargetPolarityAnalyzer.targetsOwnSide(effect.target, targets)) {
                // A toughness cost is not removal. Keep a modest penalty: survivors can pay it,
                // but it makes the cantrip less broadly usable than a free draw.
                -0.2
            } else if ((effect is DealDamageEffect && CardIntentAnalyzer.hurtsItsController(effect.target)) ||
                (effect is LoseLifeEffect && CardIntentAnalyzer.hurtsItsController(effect.target))
            ) {
                lifeTakenFromYou()
            } else if (effect is DealDamageEffect && CardIntentAnalyzer.damagesAPlayer(effect.target, targets)) {
                // "Deals 4 damage to target opponent" (Risk Factor), "3 damage to each opponent":
                // life off a player, a clock like "target player loses 4 life", not an answer to a
                // creature — the same line the intent reader draws.
                LIFE_LOSS_SCORE
            } else if (effect is GatedEffect && CardIntentAnalyzer.taxesAttacksOnUs(effect)) {
                // "They may pay {X}. If they don't, they can't attack you this combat" (Champions of Minas
                // Tirith): paying is no clean escape, because the next attack costs them again. Worth the
                // shield, discounted like a conditional because any one attack can be bought.
                conditional(EffectWalker.fold(effect.otherwise!!, this), null)
            } else if (effect is GatedEffect && effect.decisionMaker != null && effect.otherwise != null) {
                // A punisher — another player picks the branch (Risk Factor's four damage or three
                // cards, Combustible Gearhulk's cards or a milled-damage hit): they take the one
                // worse for us, so the card is worth its weaker branch. A tax ("unless that player
                // pays {1}") has an empty branch and is worth nothing here, as before. Every decided
                // gate with an `otherwise` among the cards is another player's (punisherBranchLeaves).
                minOf(EffectWalker.fold(effect.then, this), EffectWalker.fold(effect.otherwise!!, this))
                    .coerceAtLeast(0.0)
            } else if (effect is GatedEffect && effect.decisionMaker == null &&
                effect.gate is Gate.DoAction
            ) {
                // "[action]. If you do, [then]" (Effects.IfYouDo) — Harvester Troll's sacrificed
                // land: the payoff is the `then` (and an `otherwise`), the action usually the price — the reading [EffectWalker.payoffLeaves] gives the intent
                // reader. Whether the action happens isn't certain, so both branches are discounted
                // like a conditional. Unread, every such ability scored nothing.
                conditional(
                    EffectWalker.fold(effect.then, this),
                    effect.otherwise?.let { EffectWalker.fold(it, this) },
                )
            } else if (effect is GatedEffect && effect.decisionMaker == null &&
                (effect.gate is Gate.MayPay || effect.gate is Gate.MayPayX)
            ) {
                // "You may pay {1}. If you do, [then]" (Circle of Affliction, Oros): the payoff is the
                // `then`, discounted like a conditional because it costs something every time. An
                // `otherwise` is an upkeep-style penalty for not paying and is left out, as before.
                conditional(EffectWalker.fold(effect.then, this), null)
            } else {
                scoreEffect(effect, targets, source, visiting)
            }


        /** Composite — sum children, capped so a long pipeline can't run away with the rating. */
        override fun composite(parts: List<Double>): Double = parts.sum().coerceAtMost(COMPOSITE_CAP)

        /** Conditional — discount both branches; neither is guaranteed. */
        override fun conditional(thenValue: Double, elseValue: Double?): Double =
            (thenValue + (elseValue ?: 0.0)) * 0.6

        /** Optional "may" — discount the payoff. */
        override fun may(thenValue: Double): Double = thenValue * 0.8
    }

    /**
     * Score one leaf effect for limited value.
     */
    private fun scoreEffect(
        effect: Effect,
        targets: List<TargetRequirement>,
        source: CardDefinition?,
        /** See [LimitedScoreFold]: whose `you` a choice or nested loop inside [effect] still runs for. */
        visiting: Player?,
    ): Double {
        // Inside a loop over our opponents each of them picks their own branch, the one worst for us.
        val opponentsChoose = visiting != null && !CardIntentAnalyzer.runsForYou(visiting)
        return when (effect) {
            // Mill spends no opposing board material. Give its library pressure a small term;
            // full library-depletion valuation belongs to the board evaluator.
            is GatherCardsEffect -> {
                val top = effect.source as? CardSource.TopOfLibrary
                if (top?.isMill == true) {
                    val amount = (top.count as? DynamicAmount.Fixed)?.amount ?: 4
                    (amount.coerceAtLeast(0) * 0.05).coerceAtMost(0.4)
                } else tagValue(CardIntentAnalyzer.leafTags(effect))
            }
            // Removal — the most valuable effect type in limited
            is MoveToZoneEffect -> when (CardIntentAnalyzer.graveyardMoveOf(effect, targets)) {
                // A card out of a graveyard is no permanent off the board: hate, or our own fuel.
                CardIntentAnalyzer.GraveyardMove.HATE -> TAG_VALUE.getValue(IntentTag.GRAVEYARD_HATE)
                CardIntentAnalyzer.GraveyardMove.OWN_EXILE -> 0.0
                null -> when {
                // "When this creature dies, … Exile this card" (Cyclopean Giant), "exile Norin. Return it
                // … at the beginning of the next end step": our own card, never an answer to theirs.
                effect.destination == Zone.EXILE && effect.target == EffectTarget.Self -> 0.0
                // "Exile target creature you control" into a linked pile: a stash, worth a blink.
                CardIntentAnalyzer.isOwnStash(effect, targets) -> 0.3
                // "Return target permanent you control to its owner's hand": a save, not a bounce of theirs.
                CardIntentAnalyzer.bouncesOurOwnPermanent(effect, targets) -> OWN_BOUNCE_SCORE
                effect.byDestruction -> DESTROY_SCORE     // destroy
                effect.destination == Zone.EXILE -> 1.6    // exile (better than destroy)
                effect.destination == Zone.HAND -> BOUNCE_SCORE
                effect.destination == Zone.LIBRARY -> 1.0  // tuck
                else -> 0.3
                }
            }
            is MoveUntilSourceLeavesEffect -> when {
                // A card out of a hand is no permanent off the board; [pipelineScore] prices the disruption.
                source != null && EffectWalker.slots(source.script)
                    .any { effect in CardIntentAnalyzer.handHostages(it.effect) } -> 0.0
                effect.destination == Zone.EXILE -> 1.4
                effect.destination == Zone.HAND -> 0.8
                effect.destination == Zone.LIBRARY -> 1.0
                else -> 0.3
            }
            is ExileUntilLeavesEffect -> 1.4               // O-Ring removal
            // Detain's second half — "its activated abilities can't be activated" granted to the
            // permanent its can't-attack half already benches. The tapper's worth is priced once,
            // on the can't-attack leaf; the lock is a rider on it, not a second tapper.
            is GrantStaticAbilityEffect ->
                if (effect.ability.let { it is com.wingedsheep.sdk.scripting.PreventActivatedAbilities &&
                        com.wingedsheep.sdk.scripting.predicates.StatePredicate.IsSource in it.filter.statePredicates }
                ) 0.1 else tagValue(CardIntentAnalyzer.leafTags(effect))
            is ForceSacrificeEffect -> EDICT_SCORE
            is PutOnLibraryPositionOfChoiceEffect -> 1.0    // tuck

            // "Destroy that creature at end of combat" (Gorgon Recluse, Thicket Basilisk): the creature it
            // fought, answered. Discounted like a conditional: the opponent chooses whether to meet it.
            // With a watched target, "that creature" is the one the ability chose — often our own, whose
            // loss is the price (Stone Giant) — so it earns nothing here.
            is CreateDelayedTriggerEffect ->
                if (effect.watchedTarget == null && EffectWalker.firedLeaves(effect).any {
                        it is MoveToZoneEffect && it.byDestruction && it.target == EffectTarget.TriggeringEntity
                    }
                ) DESTROY_SCORE * 0.6 else tagValue(CardIntentAnalyzer.leafTags(effect))

            // "Exchange life totals with target opponent" (Magus of the Mirror): from behind, a clock
            // and a stabilizer in one swing — far more than the few points of life its tag stands for.
            is ExchangeLifeTotalsEffect -> LIFE_EXCHANGE_SCORE

            // Damage — removal or reach
            is DealDamageEffect ->
                damageScore((effect.amount as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount ?: 3)
            is DividedDamageEffect -> 1.3
            // Grim Contest: removal reach set by our creature's toughness, priced like a chosen-fighter fight.
            is com.wingedsheep.sdk.scripting.effects.MutualDamageEffect -> 1.0
            is FightEffect -> {
                // A self-fight can only kill within this creature's damage reach. A spell that
                // chooses both fighters, or a variable-power source, keeps the generic estimate.
                val selfFights = effect.target1 == EffectTarget.Self || effect.target2 == EffectTarget.Self
                val power = source?.creatureStats?.basePower
                // Extra effects or static/replacement abilities can change the fighter before
                // damage (entry counters, a pump, a transform). Keep the existing estimate unless
                // this is the simple body-plus-fight shape whose printed reach we can price.
                val simpleFighter = source != null && source.script.staticAbilities.isEmpty() &&
                    source.script.replacementEffects.isEmpty() &&
                    EffectWalker.slots(source.script).all { slot ->
                        EffectWalker.leaves(slot.effect).all { it is FightEffect }
                    }
                when {
                    !selfFights || power == null || !simpleFighter -> 1.0
                    power <= 0 -> 0.0
                    Keyword.DEATHTOUCH in source?.keywords.orEmpty() -> 1.0
                    else -> damageScore(power).coerceAtMost(1.0)
                }
            }

            // Card advantage
            is DrawCardsEffect -> {
                val count = (effect.count as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount ?: 1
                // "Each player … draws seven cards" (Wheel of Fate): the opponents refill as much as we do.
                val everyone = visiting?.takeIf { it != Player.You } ?: (effect.target as? EffectTarget.PlayerRef)?.player
                val shared = everyone != null && CardIntentAnalyzer.reachesEveryPlayer(everyone)
                count * DRAW_PER_CARD * (if (shared) SHARED_DRAW_SHARE else 1.0)
            }
            is DrawUpToEffect -> effect.maxCards * 0.4

            // Tokens — board presence
            is CreateTokenEffect -> {
                val count = (effect.count as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount ?: 1
                // An "X/X" token's printed 0/0 is a placeholder: price its dynamic P/T like any
                // other unknown "+X" (Hydra Broodmaster's X/X Hydras, Kin-Tree Invocation's wall).
                val power = effect.dynamicPower?.let(::dynamicStat) ?: effect.power
                val toughness = effect.dynamicToughness?.let(::dynamicStat) ?: effect.toughness
                val statValue = (power + toughness) / 3.0
                count * statValue * 0.5
            }

            // A wrath spelled "for each creature: …" — [EffectWalker] stops at a ForEach, so price
            // the analyzer's sweeper reading of it like the pipeline spelling (see [pipelineScore]).
            is ForEachEffect ->
                if (IntentTag.SWEEPER in CardIntentAnalyzer.leafTags(effect)) DESTROY_SCORE
                // "Each opponent reveals cards until they reveal X land cards, then puts them into
                // their graveyard" (Mind Grind): the body's `you` is the opponent milled, which only
                // the iteration's reading sees — price it like the single-player pipeline.
                else if (IntentTag.MILL in CardIntentAnalyzer.leafTags(effect) && revealsUntilMatch(effect.body)) REVEAL_UNTIL_MILL_SCORE
                // "Each opponent may search their library for a basic land" (Old-Growth Dryads):
                // the body's gain is the opponent's, so it is the card's price, not a payoff.
                else if (CardIntentAnalyzer.giftsOnlyToOpponents(effect)) -EffectWalker.fold(effect.body, LimitedScoreFold(source = source))
                // "Each of your teammates creates …" (Imperial Mask): a limited deck is drafted for
                // games where there are no teammates, so the loop runs for nobody.
                else if ((effect.space as? IterationSpace.Players)?.players == Player.EachTeammate) 0.0
                // Iteration can rebind context targets; do not mistake an outer own-side
                // slot for the object visited by the loop.
                else EffectWalker.fold(
                    effect.body, LimitedScoreFold(source = source, visiting = (effect.space as? IterationSpace.Players)?.players ?: visiting),
                )

            // "Choose one —" is worth its best mode(s), plus a little for the choice. A count that
            // moves with the cast ("choose two; entwine to choose all", teamwork, "if you control a
            // commander, choose both") prices the modes every cast gets: the static [chooseCount]
            // there is only the ceiling, reached by paying more or meeting a condition.
            is ModalEffect -> {
                val modes = effect.modes.map { EffectWalker.fold(it.effect, LimitedScoreFold(it.targetRequirements, source, visiting)) }
                    .let { if (opponentsChoose) it.sorted() else it.sortedDescending() }
                val priced = (if (effect.dynamicChooseCount != null) effect.minChooseCount else effect.chooseCount).coerceAtLeast(1)
                val chosen = modes.take(priced).sum()
                val flexibility = if (modes.size > priced && !opponentsChoose) MODAL_FLEXIBILITY else 0.0
                (chosen + flexibility).coerceAtMost(COMPOSITE_CAP)
            }

            // "Choose up to five {P} worth of modes": worth the distinct modes its budget buys,
            // best first, plus the choice. Repeats are left out — a second copy of a mode is
            // rarely worth the first (a second "draw for each creature that died" draws again,
            // a second sacrifice round needs creatures to eat).
            is BudgetModalEffect -> {
                var remaining = effect.budget
                var chosen = 0.0
                effect.modes.map { it.cost to EffectWalker.fold(it.effect, LimitedScoreFold(targets, source, visiting)) }
                    .sortedByDescending { it.second }
                    .forEach { (cost, value) ->
                        if (cost <= remaining && value > 0.0) { chosen += value; remaining -= cost.coerceAtLeast(0) }
                    }
                (chosen + MODAL_FLEXIBILITY).coerceAtMost(COMPOSITE_CAP)
            }

            // "Add {R} or {G}", "sacrifice an artifact or discard a card; if you do, draw two": a
            // choice the controller makes on resolution is worth its best branch, as a one-mode
            // modal is. A branch an opponent picks (a punisher) is theirs to minimise, so no
            // branch is what the card is worth.
            is ChooseActionEffect ->
                if (!EffectWalker.choosesOwnBranch(effect)) 0.0
                // A pipeline inside a branch is already priced by the slot's pipelineScore, which
                // reads through the choice (payoffLeaves).
                else effect.choices.map { EffectWalker.fold(it.effect, LimitedScoreFold(targets, source, visiting)) }
                    .let { if (opponentsChoose) it.minOrNull() else it.maxOrNull() }
                    ?.coerceAtMost(COMPOSITE_CAP) ?: 0.0

            // Card selection — scry and surveil see cards but draw none
            is ScryEffect -> (effect.count * SELECTION_PER_CARD).coerceAtMost(SELECTION_CAP)
            is SurveilEffect -> (effect.count * SELECTION_PER_CARD).coerceAtMost(SELECTION_CAP)

            // Stat boosts — or, as -N/-N on another creature, removal
            is ModifyStatsEffect -> {
                val p = (effect.powerModifier as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount
                val t = (effect.toughnessModifier as? com.wingedsheep.sdk.scripting.values.DynamicAmount.Fixed)?.amount
                // A shrink the intent reader calls removal kills like damage to toughness: -N/-N is
                // N damage, and a dynamic -X/-X (Death Wind, Defile) the unknown-X damage default.
                // Summing it as stats priced Grasp of Darkness below a vanilla instant.
                val tags = CardIntentAnalyzer.leafTags(effect)
                val sum = (p ?: dynamicStat(effect.powerModifier)) + (t ?: dynamicStat(effect.toughnessModifier))
                if (IntentTag.REMOVAL in tags) damageScore(t?.let { -it } ?: 3)
                // A cut the intent reader aims at an opposing creature (Dovin Baan's +1, Ominous
                // Sphinx's -2/-0) blunts it in the fight: worth what the same pump would be, not less.
                else if (sum < 0 && IntentTag.COMBAT_ENHANCEMENT in tags) -sum * 0.15
                // "+1/-1" and "-1/+1" (Torchling, Morphling) add no stats but move them to where the
                // fight needs them, so a trade is worth the side it raises rather than its zero sum.
                else if (sum == 0 && p != null && t != null) maxOf(p, t) * PUMP_PER_STAT
                else sum * 0.15
            }

            // "Untap this creature" (Torchling, Morphling): it attacks and still blocks, half of
            // what granting a keyword is worth because each use costs mana.
            is TapUntapEffect ->
                if (!effect.tap && effect.target == EffectTarget.Self) SELF_UNTAP_SCORE
                else tagValue(CardIntentAnalyzer.leafTags(effect))

            // Life gain — low value in limited
            // Life handed to the answered creature's controller (Condemn, Swords to Plowshares) is
            // the removal's price, not our life gain — the intent reader draws the same line.
            is GainLifeEffect -> if (CardIntentAnalyzer.compensatesAnotherPlayer(effect)) 0.0 else 0.1
            // A clock on an opponent. Life its own controller pays is priced in [LimitedScoreFold.leaf].
            is LoseLifeEffect -> LIFE_LOSS_SCORE

            // Counter manipulation
            is AddCountersEffect -> 0.4
            // "Put X +1/+1 counters on it" (monstrosity X, Domesticated Hydra): the source growing
            // itself, priced like a fixed counter. Other dynamic counters stay with the intent reader.
            is AddDynamicCountersEffect ->
                if (effect.target == EffectTarget.Self && effect.counterType == com.wingedsheep.sdk.core.CounterType.PLUS_ONE_PLUS_ONE) 0.4
                else tagValue(CardIntentAnalyzer.leafTags(effect))
            is AdaptEffect -> 0.4

            // Keyword grants
            // One that only hurts its own source ("this creature assigns no combat damage this turn",
            // Carrion Wurm) is the card's drawback, not a bonus.
            is GrantKeywordEffect ->
                if (effect.target == EffectTarget.Self &&
                    TargetPolarityAnalyzer.keywordPolarity(effect.keyword) == com.wingedsheep.ai.engine.knowledge.TargetPolarity.HARMFUL
                ) -0.2 else 0.2
            is ReselectAttackDefenderEffect -> 0.2

            // Control effects — premium
            is GainControlEffect -> when {
                effect.duration == Duration.EndOfTurn -> 0.6
                // "Target creature of an opponent's choice" (Evangelize): they give up their worst one,
                // so it answers a board the way an edict does.
                TargetPolarityAnalyzer.slotOf(effect.target, targets)?.let { targets[it].chooser } in
                    setOf(TargetChooser.Opponent, TargetChooser.ControllingOpponent) -> EDICT_SCORE
                else -> 1.5
            }

            // "Until end of turn, creatures target player controls lose all abilities and have base power
            // and toughness 0/2" (Sudden Spoiling, Turn to Frog): a creature shut off for one fight,
            // half of what the same loss for good (a Pacifism) is worth.
            is RemoveAllAbilitiesEffect, is SetBaseStatsEffect -> {
                val expires = when (effect) {
                    is RemoveAllAbilitiesEffect -> effect.duration
                    is SetBaseStatsEffect -> effect.duration
                    else -> null
                } == Duration.EndOfTurn
                val tags = CardIntentAnalyzer.leafTags(effect)
                if (expires && IntentTag.NEUTRALIZE in tags) EXPIRING_NEUTRALIZE_SCORE else tagValue(tags)
            }

            // Counterspells. One that can only aim at the turn's Nth spell (Second Guess: "the
            // second spell cast this turn") answers a sliver of what an opponent casts.
            is CounterEffect -> if (targets.any(::aimsAtOneCastPosition)) NTH_SPELL_COUNTER else 0.8

            // Everything else — a tutor, a tapper, recursion, discard, a new reading: priced by what
            // the intent reader makes of it. Pipeline stages read as nothing alone (see [pipelineScore]).
            else -> tagValue(CardIntentAnalyzer.leafTags(effect))
        }
    }

    /**
     * A dynamic "+X" the sign reader can vouch for — a count, a power, double a power — priced as
     * +[DYNAMIC_STAT_GUESS], the way an unknown-X damage leaf is priced as 3. Anything else adds nothing.
     */
    private fun dynamicStat(amount: DynamicAmount): Int =
        if (AmountSign.of(amount) == AmountSign.GAIN) DYNAMIC_STAT_GUESS else 0

    /** A removal spell dealing [amount] damage, or giving -[amount]/-[amount]. */
    private fun damageScore(amount: Int): Double = when {
        amount >= 5 -> 1.4
        amount >= 3 -> 1.2
        amount >= 2 -> 0.8
        else -> 0.4
    }

    private const val DYNAMIC_STAT_GUESS = 2

    /** They lose a creature, but pick which: the edict, and a steal whose target they choose. */
    private const val EDICT_SCORE = 1.2

    private const val DESTROY_SCORE = 1.5
    private const val BOUNCE_SCORE = 0.8
    /** Our own permanent returned to hand: a save or a re-buy, not an answer. */
    private const val OWN_BOUNCE_SCORE = 0.3
    /** A reveal-until mill: past a fixed mill's 0.4 cap only in depth, which Limited rarely cashes in. */
    private const val REVEAL_UNTIL_MILL_SCORE = 0.4
    private const val LIFE_LOSS_SCORE = 0.2
    private const val LIFE_EXCHANGE_SCORE = 0.8
    private const val COMPOSITE_CAP = 2.5
    private const val MODAL_FLEXIBILITY = 0.2
    private const val PUMP_PER_STAT = 0.15
    private const val SELF_UNTAP_SCORE = 0.1
    private const val EXPIRING_NEUTRALIZE_SCORE = 0.5
    private const val ANTHEM_PER_STAT = 0.4
    private const val ANTHEM_CAP = 1.6

    /**
     * A reading's worth in [tagValue], sized against the leaves above that price the same effect by
     * its fields: removal by a destroy or a 3-damage burn, draw by one card, a pump by a +1/+1.
     */
    private val TAG_VALUE: Map<IntentTag, Double> = mapOf(
        IntentTag.SWEEPER to 1.5,
        IntentTag.EXILE_REMOVAL to 1.4,
        IntentTag.REMOVAL to 1.2,
        IntentTag.NEUTRALIZE to 1.0,
        IntentTag.FIGHT to 1.0,
        IntentTag.COUNTERSPELL to 0.8,
        // Turns their removal back on them or onto a sponge: a narrower counterspell, since it
        // needs a single-target spell and a legal place to send it.
        IntentTag.SPELL_REDIRECT to 0.5,
        // A second helping of a spell already cast: worth as much as the deck's best instant or
        // sorcery, and nothing without one — a little under a redirect.
        IntentTag.SPELL_COPY to 0.4,
        // The title can change hands before our next payoff. A gift to another player
        // earns no bonus here, even if the spell also rewards us for making that gift.
        IntentTag.BECOME_MONARCH to 0.5,
        IntentTag.TAKE_INITIATIVE to 0.6,
        IntentTag.CONJURE to 0.2,
        IntentTag.CHANGE_X to 0.2, // Requires a spell with a variable cost.
        // A graveyard answered before it is used: real against recursion, flashback or delirium,
        // a blank against everything else — a sideboard card's worth in Limited.
        IntentTag.GRAVEYARD_HATE to 0.2,
        IntentTag.ANTHEM to 0.8,
        IntentTag.DRAW to 0.6,
        // Cards to play this turn only: a draw that must be spent before cleanup — a little under one.
        IntentTag.IMPULSE to 0.4,
        IntentTag.TUTOR to 0.6,
        IntentTag.RECURSION to 0.6,
        IntentTag.TAPPER to 0.5,
        IntentTag.TOKEN_MAKER to 0.5,
        IntentTag.DISCARD to 0.4,
        IntentTag.RAMP to 0.4,
        IntentTag.COST_REDUCER to 0.3,
        IntentTag.PUMP to 0.3,
        IntentTag.COMBAT_TRICK to 0.3,
        IntentTag.EVASION_GRANT to 0.3,
        // A first strike, a deathtouch, a forced block: it decides fights the way a pump does but
        // adds nothing to the body — a little under evasion.
        IntentTag.COMBAT_ENHANCEMENT to 0.2,
        // A free equip: worth a little on its own, more beside the Equipment it moves (the synergy
        // ask for Equipment carries that).
        IntentTag.EQUIPMENT_RELOCATION to 0.2,
        // Becoming a copy: worth the best thing on the board it can copy, which only play shows.
        IntentTag.PERMANENT_COPY to 0.2,
        IntentTag.PROTECTION to 0.3,
        IntentTag.SACRIFICE_OUTLET to 0.2,
        // A turn of no spells from the opponent: real tempo, but it answers nothing already on the
        // board — in Limited a little under a tapper.
        IntentTag.CAST_BAN to 0.3,
        // A tax slows every matching spell of theirs a turn without stopping any: real against a
        // removal-heavy hand, idle against creatures — under the ban.
        IntentTag.SPELL_TAX to 0.2,
        // A forced attack into our blockers: a combat trick the opponent walks into, but only as
        // good as the board we already have — priced like the cast ban.
        IntentTag.FORCED_ATTACK to 0.3,
        // A trigger lock shuts off enter triggers on both sides — in Limited, where most decks run
        // a few, it is a sideboard hoser more than a maindeck card.
        IntentTag.TRIGGER_LOCK to 0.1,
        // An activation lock answers only abilities — a named one only the card it names, a
        // symmetric one (Cursed Totem) our own mana creatures too: a hoser, priced like the trigger lock.
        IntentTag.ACTIVATION_LOCK to 0.1,
        // A counter lock blanks poison, -1/-1 and +1/+1 plans on both sides — a sideboard hoser
        // against a counters deck, priced like the trigger lock.
        IntentTag.COUNTER_LOCK to 0.1,
        // A search lock blanks the opponent's tutors and land fetches (or taxes them, under an
        // opt-out) — a sideboard hoser against a ramp deck, priced like the counter lock.
        IntentTag.SEARCH_LOCK to 0.1,
        // Locking out the opponents' life gain blanks a lifegain deck's payoffs and turns a drain
        // race ours — a sideboard hoser in Limited, priced like the counter lock.
        IntentTag.LIFEGAIN_LOCK to 0.1,
        // "Damage can't be prevented" blanks the opponent's fogs, damage shields and protection's
        // damage prevention — a sideboard hoser, priced like the life-gain lock.
        IntentTag.PREVENTION_LOCK to 0.1,
        // A draw cap blanks the opponent's card-draw spells past the first card each turn — a
        // sideboard hoser against a card-draw deck, priced like the life-gain lock.
        IntentTag.DRAW_LOCK to 0.1,
        // A cast cap blanks the opponent's second spell each turn — a hoser against a spells deck,
        // priced like the draw lock.
        IntentTag.CAST_CAP to 0.1,
        IntentTag.UNTAP_LOCK to 0.1,
        IntentTag.TRIBAL_ENABLER to 0.1,
        // Stealing the opponent's tokens for a turn pays off only when they make some — a flash
        // response to a token spell, or a turn they'd have made Treasure or Clues anyway.
        IntentTag.TOKEN_THEFT to 0.2,
        // Stealing the opponent's next creature pays off only in response to one — a flash
        // answer to a creature spell is a two-for-one swing, held up at six mana.
        IntentTag.ENTRY_THEFT to 0.4,
        // Undoing an opponent's discard spell pays only against one — a sideboard-grade rider in
        // Limited, where few decks discard: priced like the trigger lock.
        IntentTag.DISCARD_SHIELD to 0.1,
        // "That player loses the game" only pays when the creature carrying it connects — a
        // bomb's rider rather than a card on its own, so a little over a pump.
        IntentTag.GAME_WIN to 0.4,
        // A whole extra turn — another untap, draw and attack — is a Limited bomb's effect on a
        // sorcery, though usually a pricey or conditional one: a little over a counterspell.
        IntentTag.EXTRA_TURN to 1.0,
        // An extra combat is the attack half of an extra turn — no untap of lands, no draw — and only
        // pays with creatures already on board: half an extra turn.
        IntentTag.EXTRA_COMBAT to 0.5,
        // Playing an opponent's turn for them — wasting their mana, attacking into our blockers,
        // making their worst blocks — on a pricey sorcery or artifact: strong, but it moves no
        // card for good, so a little under an extra turn.
        IntentTag.TURN_CONTROL to 0.8,
        // A spell cast for free is the mana it didn't cost — usually an attack or a cast trigger
        // away and only as good as the spells beside it: priced like ramp.
        IntentTag.FREE_SPELL to 0.4,
        // Peeking at face-down creatures or the top of the library informs a block or a draw but
        // changes no board: a rounding error in a pick.
        IntentTag.HIDDEN_INFO to 0.05,
        // Flash for a spell type, or lands untapped on the opponent's turn: flexibility that wins a
        // combat or two in Limited, but casts nothing on its own — a little under a pump.
        IntentTag.OFF_TURN_PLAY to 0.2,
        // Turning one opponent's land into the wrong basic type strands a colour now and then in a
        // two-colour Limited deck, but costs a card for one land: a little under a pump.
        IntentTag.MANA_DENIAL to 0.2,
        // No maximum hand size: Limited hands rarely pass seven, so it is worth about a discard shield.
        IntentTag.NO_HAND_SIZE_LIMIT to 0.1,
        // Abilities borrowed from graveyards or the library top: often nothing in a Limited deck,
        // now and then a repeatable engine — a little under a pump.
        IntentTag.BORROWED_ABILITIES to 0.2,
        // Recoloring every card and spell: it switches color checks on or off, which in a Limited
        // deck almost never matters on its own — about what information is worth.
        IntentTag.RECOLOR to 0.05,
        // A rule over every player alike (Furnace of Rath, Root Maze, Upwelling) helps whichever side
        // the deck is built to exploit it and costs a card either way: a build-around, priced like a hoser.
        IntentTag.SYMMETRIC_RULE to 0.1,
        // Undoing theft or rotating boards helps only in a favourable position, like a narrow hoser.
        IntentTag.CONTROL_TRANSFER to 0.1,
        IntentTag.CARD_SELECTION to 0.15,
        IntentTag.LIFEGAIN to 0.1,
    )
    private const val DRAW_PER_CARD = 0.6

    /** What a drawn card keeps of its worth when every player draws it too: only the edge of using it better. */
    private const val SHARED_DRAW_SHARE = 0.2

    /** Scry or surveil, per card looked at: a fraction of a draw, capped well below one. */
    private const val SELECTION_PER_CARD = 0.1
    private const val SELECTION_CAP = 0.3

    /**
     * Rarity bonus — rares and mythics tend to be more powerful.
     */
    private fun rarityBonus(card: CardDefinition): Double {
        return when (card.metadata.rarity) {
            Rarity.MYTHIC -> 0.8
            Rarity.RARE -> 0.5
            Rarity.UNCOMMON -> 0.2
            else -> 0.0
        }
    }

    /**
     * "This spell costs {X} less to cast, where X is your devotion to black" (Marshmist Titan): a
     * creature whose own generic cost shrinks by a board count is rated on its printed mana value by
     * the stat-efficiency base, which undersells it in the deck that wants it — credit back about two
     * mana, once per card. Conditional or target-gated discounts (Savage Stomp) aren't this shape.
     */
    private fun selfDiscountBonus(card: CardDefinition): Double {
        if (!card.typeLine.isCreature) return 0.0
        val discounted = card.script.staticAbilities.any { static ->
            static is ModifySpellCost && static.target == SpellCostTarget.SelfCast &&
                (static.modification as? CostModification.ReduceGenericBy)?.source is CostReductionSource.Dynamic
        }
        return if (discounted) SELF_DISCOUNT_SCORE else 0.0
    }

    /**
     * Mana curve bonus — 2-3 drops are the backbone of limited.
     */
    private fun curveBonus(card: CardDefinition): Double {
        if (!card.typeLine.isCreature) return 0.0
        return when (card.cmc) {
            1 -> 0.1    // aggressive but fragile
            2 -> 0.3    // 2-drops are premium
            3 -> 0.2    // solid curve
            4 -> 0.1    // top of curve
            5 -> -0.1   // expensive
            else -> -0.2 // very expensive
        }
    }
}
