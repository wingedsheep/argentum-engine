package com.wingedsheep.sdk.core

import com.wingedsheep.sdk.serialization.ManaCostStringSerializer
import kotlinx.serialization.Serializable

@Serializable(with = ManaCostStringSerializer::class)
data class ManaCost(val symbols: List<ManaSymbol>) {

    val cmc: Int
        get() = symbols.sumOf { it.cmc }

    val colors: Set<Color>
        get() = symbols.flatMapTo(mutableSetOf()) { it.colors }

    /**
     * The number of mana symbols in this cost that are any of [colors] — the count behind
     * devotion (CR 700.5, summed over a player's permanents) and behind "a spell with one or more
     * blue mana symbols in its mana cost" (Namor the Sub-Mariner, read from one object's cost).
     *
     * Which symbols are which colors is [ManaSymbol.colors]: hybrid and Phyrexian pips count for
     * their color(s) (CR 107.4e/f), generic/colorless/`{X}` count for none. A symbol that is more
     * than one of the requested colors — `{U/R}` against "blue or red" — is still **one** symbol
     * and is counted once, exactly as CR 700.5 defines devotion to two colors.
     *
     * An empty [colors] counts nothing. Callers that read an object's *printed* cost are
     * responsible for the zone-level rules around it (a face-down object has no mana cost,
     * CR 708.2).
     */
    fun coloredSymbolCount(colors: Set<Color>): Int {
        if (colors.isEmpty()) return 0
        return symbols.count { symbol -> symbol.colors.any { it in colors } }
    }

    val colorCount: Map<Color, Int>
        get() = symbols
            .filterIsInstance<ManaSymbol.Colored>()
            .groupingBy { it.color }
            .eachCount()

    val genericAmount: Int
        get() = symbols
            .filterIsInstance<ManaSymbol.Generic>()
            .sumOf { it.amount }

    val colorlessAmount: Int
        get() = symbols.count { it is ManaSymbol.Colorless }

    val hasX: Boolean
        get() = symbols.any { it is ManaSymbol.X }

    /** True when at least one symbol of this cost is of [kind] — `{X}`, `{P}` (see [ManaSymbolKind]). */
    fun has(kind: ManaSymbolKind): Boolean = symbols.any { kind.matches(it) }

    val xCount: Int
        get() = symbols.count { it is ManaSymbol.X }

    /**
     * True when the same symbol appears more than once — `{1}{G}{G}`, `{X}{X}{R}`, `{R/G}{R/G}`.
     * Symbols compare exactly: `{R}{R/G}` has no repeat, and `{4}` is one symbol.
     */
    val hasRepeatedSymbol: Boolean
        get() = symbols.size != symbols.toSet().size

    /** How many `{S}` pips this cost holds — each payable only with mana from a snow source (CR 107.4h). */
    val snowCount: Int
        get() = symbols.count { it is ManaSymbol.Snow }

    /**
     * The pips payable with 2 life instead of mana (CR 107.4f) — Phyrexian `{B/P}` and hybrid
     * Phyrexian `{R/G/P}` — in cost order.
     */
    val phyrexianSymbols: List<ManaSymbol>
        get() = symbols.filter { it.phyrexianLifeColor != null }

    /**
     * Remove the Phyrexian pips the payer chose to satisfy with 2 life instead of mana.
     * [colors] is a multiset keyed by each pip's [ManaSymbol.phyrexianLifeColor]: `{B/P}{B/P}` paid
     * entirely with life is `[BLACK, BLACK]`, and `{R/G/P}` is named `RED`.
     *
     * When a color names both a `{R/P}` and a `{R/G/P}`, the single-colored pip goes first: the two
     * cost the same life, and the hybrid one left behind is the easier to pay with mana.
     * Returns `null` when the choice names more pips of a color than this cost contains.
     */
    fun withPhyrexianPaidByLife(colors: List<Color>): ManaCost? {
        if (colors.isEmpty()) return this
        val remainingChoices = colors.groupingBy { it }.eachCount().toMutableMap()
        val removed = BooleanArray(symbols.size)
        for (pass in listOf<(ManaSymbol) -> Boolean>({ it is ManaSymbol.Phyrexian }, { it is ManaSymbol.HybridPhyrexian })) {
            symbols.forEachIndexed { index, symbol ->
                val key = symbol.phyrexianLifeColor
                if (key != null && pass(symbol) && (remainingChoices[key] ?: 0) > 0) {
                    remainingChoices[key] = remainingChoices.getValue(key) - 1
                    removed[index] = true
                }
            }
        }
        if (remainingChoices.values.any { it != 0 }) return null
        return ManaCost(symbols.filterIndexed { index, _ -> !removed[index] })
    }

    fun isEmpty(): Boolean = symbols.isEmpty()

    /**
     * Substitute an announced value of X into this cost (CR 107.3a), turning each `{X}` symbol into
     * that much generic mana: `{X}{G}{G}` with X=2 becomes `{2}{G}{G}`, and `{X}{X}{R}` with X=3
     * becomes `{6}{R}`. A cost with no `{X}` is returned unchanged.
     *
     * The point is to hand downstream payment code a cost with no X left in it, so the ordinary
     * pool/solver path pays it without a separate X-spending pass.
     */
    fun withXAs(x: Int): ManaCost {
        if (!hasX) return this
        // X can be client-supplied: saturate, or an absurd X would wrap negative and make the cost cheap.
        val xGeneric = (x.coerceAtLeast(0).toLong() * xCount).coerceAtMost(Int.MAX_VALUE / 2L).toInt()
        val withoutX = symbols.filterNot { it is ManaSymbol.X }
        val newGenericAmount = genericAmount + xGeneric
        val nonGeneric = withoutX.filterNot { it is ManaSymbol.Generic }
        return if (newGenericAmount > 0) {
            ManaCost(listOf(ManaSymbol.Generic(newGenericAmount)) + nonGeneric)
        } else {
            ManaCost(nonGeneric)
        }
    }

    /**
     * Reduce the generic mana portion of this cost by [amount].
     * Colored/hybrid/phyrexian symbols are unaffected.
     */
    fun reduceGeneric(amount: Int): ManaCost {
        if (amount <= 0) return this
        val coloredSymbols = symbols.filter { it !is ManaSymbol.Generic }
        val newGenericAmount = (genericAmount - amount).coerceAtLeast(0)
        return if (newGenericAmount > 0) {
            ManaCost(listOf(ManaSymbol.Generic(newGenericAmount)) + coloredSymbols)
        } else {
            ManaCost(coloredSymbols)
        }
    }

    /**
     * Increase the generic mana portion of this cost by [amount] (CR 601.2f / 602.2b — cost
     * increases are applied to the mana part of the cost). Colored/hybrid/Phyrexian symbols are
     * untouched, and a cost with no mana at all (`{T}:` abilities) gains the generic outright:
     * `{}` → `{2}`, `{1}{U}` → `{3}{U}`.
     */
    fun increaseGeneric(amount: Int): ManaCost {
        if (amount <= 0) return this
        val nonGeneric = symbols.filter { it !is ManaSymbol.Generic }
        return ManaCost(listOf(ManaSymbol.Generic(genericAmount + amount)) + nonGeneric)
    }

    /**
     * Reduce the generic portion by [amount], but never below a *total* of [minTotalMana] mana
     * (generic + every other mana symbol). Colored/hybrid/phyrexian/colorless symbols are never
     * removed; only generic mana is reduced, and only down to the point where the whole cost still
     * has at least [minTotalMana] mana symbols' worth.
     *
     * Power Artifact's "this effect can't reduce the mana in that cost to less than one mana"
     * (`minTotalMana = 1`): `{2}` → `{1}`, `{1}` → `{1}` (unchanged), `{3}{U}` → `{1}{U}`,
     * `{2}{U}` → `{U}` (already one mana), `{U}` → `{U}`. With `minTotalMana = 0` this is exactly
     * [reduceGeneric].
     */
    fun reduceGenericWithManaFloor(amount: Int, minTotalMana: Int): ManaCost {
        if (amount <= 0) return this
        if (minTotalMana <= 0) return reduceGeneric(amount)
        val nonGeneric = symbols.filter { it !is ManaSymbol.Generic }
        // Mana value contributed by the kept (non-generic) symbols — colored/hybrid/etc. each ≥ 1.
        val nonGenericMana = nonGeneric.sumOf { it.cmc }
        // Generic may drop to whatever keeps total mana >= minTotalMana, but not below 0.
        val genericFloor = (minTotalMana - nonGenericMana).coerceAtLeast(0)
        val newGenericAmount = (genericAmount - amount).coerceAtLeast(genericFloor)
        return if (newGenericAmount > 0) {
            ManaCost(listOf(ManaSymbol.Generic(newGenericAmount)) + nonGeneric)
        } else {
            ManaCost(nonGeneric)
        }
    }

    /**
     * Reduce this cost by every mana symbol in [reduction], following the general cost-reduction
     * rules of CR 118.7. This is the operation behind power-up (CR 702.193b) and offering
     * (CR 702.48c), both of which reduce a cost by another object's whole printed mana cost:
     * "Generic mana in the permanent's mana cost reduces generic mana in the cost to activate its
     * power-up ability. Colored and colorless mana in the permanent's mana cost reduces mana of the
     * same type, and any excess reduces that much generic mana."
     *
     * Unlike [reduceGeneric], which is the CR 118.7a generic-only reduction every other reduction
     * in the engine uses, this one is *pip-wise*: `{5}{W}{W}` − `{3}{W}{W}` = `{2}`, and
     * `{C}{W}{U}{B}{R}{G}` − `{R}{W}{B}` = `{C}{U}{G}` (Thanos).
     *
     * Matching runs in three tiers, so a reduction pip is always spent the most valuable way the
     * rules allow. Where CR 118.7e leaves the payer a free choice, the choice taken is the one that
     * reduces this cost the most — a rational payer's choice, and the only one that makes the
     * result independent of the order the pips happen to be printed in:
     *  1. **Exact symbol match** — `{R}` cancels `{R}`, `{C}` cancels `{C}`, `{R/G}` cancels
     *     `{R/G}` (Abomination: `{5}{R/G}{R/G}` − `{3}{R/G}` = `{2}{R/G}`).
     *  2. **Relaxed match** — a hybrid reduction pip pays one of its colored halves (CR 118.7e: the
     *     payer chooses a half as the reduction is applied) and a Phyrexian pip pays its color
     *     (CR 118.7f); conversely a colored pip may pay a Phyrexian pip of that color, which is a
     *     requirement for that same color. These pips remove one mana either way, so paying a cost
     *     pip always beats spilling — it clears a *color* requirement for the same one mana. Which
     *     pip each pays is a maximum bipartite matching rather than first-fit, since first-fit can
     *     let one pip take the only cost pip another could have paid: `{W}{U}` − `{W/U}{W/B}`
     *     cancels both only under the assignment `{W/U}`→`{U}`, `{W/B}`→`{W}`.
     *  3. **Spill to generic** — anything still unmatched reduces generic mana instead
     *     (CR 118.7b/c/d), one per pip, floored at zero. A monocolored hybrid ("twobrid") is the one
     *     pip whose two halves are worth different amounts, so it is decided last and by size: its
     *     generic half removes up to that half's number, its colored half removes exactly one, and
     *     it takes whichever is bigger (`{3}{W}` − `{2/W}` = `{1}{W}`, not `{3}`). Ties go to the
     *     colored half, which removes the same mana *and* a color requirement.
     *
     * `{X}` is inert on both sides: an `{X}` in [reduction] is a permanent's printed `{X}`, whose
     * value on the battlefield is 0 (CR 202.3b), and an `{X}` in this cost survives untouched so a
     * variable power-up still asks for X (Stature: `{X}{U}{U}` − `{U}` = `{X}{U}`).
     */
    fun subtract(reduction: ManaCost): ManaCost {
        if (reduction.isEmpty() || isEmpty()) return this
        // Non-generic symbols in printed order; `{X}` rides along and is never matched, so it
        // survives into the result exactly as [reduceGeneric] leaves it.
        val remaining = symbols.filterNot { it is ManaSymbol.Generic }.toMutableList()
        // CR 118.7a: generic in the reduction only ever reduces generic in the cost.
        var genericReduction = reduction.genericAmount

        // Tier 1 — exact matches, so an identical pip is never wasted paying something else.
        val unmatched = mutableListOf<ManaSymbol>()
        for (symbol in reduction.symbols) {
            if (symbol is ManaSymbol.Generic || symbol is ManaSymbol.X) continue
            // CR 118.7g: a reduction by {S} reduces generic, never a {S} pip in the cost.
            if (symbol is ManaSymbol.Snow) { genericReduction += 1; continue }
            val index = remaining.indexOfFirst { it == symbol }
            if (index >= 0) remaining.removeAt(index) else unmatched.add(symbol)
        }

        // Tier 2 — single-mana relaxed pips, assigned all at once so no pip strands another.
        val singlePips = unmatched.filterNot { it is ManaSymbol.MonocolorHybrid }
        val matchedIndices = maximumRelaxedMatching(singlePips, remaining)
        genericReduction += singlePips.size - matchedIndices.size
        for (index in matchedIndices.sortedDescending()) remaining.removeAt(index)

        // Tier 3 — monocolored hybrids, the one pip shape whose two halves differ in size. Compare
        // against the generic actually left to remove: spilling {2/W} into a cost with one generic
        // mana removes one, not two, and then the colored half is worth just as much.
        for (symbol in unmatched.filterIsInstance<ManaSymbol.MonocolorHybrid>()) {
            val costIndex = remaining.indexOfFirst { paysFor(symbol, it) }
            val spillGain = minOf(symbol.generic, (genericAmount - genericReduction).coerceAtLeast(0))
            if (costIndex >= 0 && spillGain <= 1) remaining.removeAt(costIndex)
            else genericReduction += symbol.generic
        }

        val newGeneric = (genericAmount - genericReduction).coerceAtLeast(0)
        val genericList = if (newGeneric > 0) listOf(ManaSymbol.Generic(newGeneric)) else emptyList()
        return ManaCost(genericList + remaining)
    }

    /**
     * The largest set of [costPips] indices that [reductionPips] can pay under [paysFor], one pip
     * each — a maximum bipartite matching by augmenting paths (Kuhn's algorithm). Both sides are a
     * handful of symbols, so the cubic worst case is irrelevant; what matters is that it is exact,
     * because a greedy first-fit answer would depend on printed order (see [subtract] tier 2).
     */
    private fun maximumRelaxedMatching(
        reductionPips: List<ManaSymbol>,
        costPips: List<ManaSymbol>
    ): List<Int> {
        val payerOfCostPip = IntArray(costPips.size) { -1 }

        fun assign(payer: Int, tried: BooleanArray): Boolean {
            for (costIndex in costPips.indices) {
                if (tried[costIndex] || !paysFor(reductionPips[payer], costPips[costIndex])) continue
                tried[costIndex] = true
                // Free, or its current payer can be re-seated somewhere else.
                if (payerOfCostPip[costIndex] == -1 || assign(payerOfCostPip[costIndex], tried)) {
                    payerOfCostPip[costIndex] = payer
                    return true
                }
            }
            return false
        }

        for (payer in reductionPips.indices) assign(payer, BooleanArray(costPips.size))
        return payerOfCostPip.indices.filter { payerOfCostPip[it] != -1 }
    }

    /**
     * Whether a [reductionSymbol] that found no identical pip may still pay [costSymbol] — the
     * relaxed tier of [subtract]. A hybrid pays either colored half (CR 118.7e) and a Phyrexian
     * pays its color (CR 118.7f); a colored pip pays a Phyrexian pip of the same color, since that
     * pip is a requirement for that color. Colorless and generic never relax — they spill to
     * generic instead (CR 118.7a/d), as does a snow `{S}` (CR 118.7g).
     */
    private fun paysFor(reductionSymbol: ManaSymbol, costSymbol: ManaSymbol): Boolean =
        when (reductionSymbol) {
            is ManaSymbol.HybridPair -> costSymbol is ManaSymbol.Colored &&
                (costSymbol.color == reductionSymbol.color1 || costSymbol.color == reductionSymbol.color2)
            is ManaSymbol.Phyrexian -> costSymbol is ManaSymbol.Colored && costSymbol.color == reductionSymbol.color
            is ManaSymbol.MonocolorHybrid -> costSymbol is ManaSymbol.Colored && costSymbol.color == reductionSymbol.color
            is ManaSymbol.Colored -> costSymbol is ManaSymbol.Phyrexian && costSymbol.color == reductionSymbol.color
            else -> false
        }

    /**
     * Reduce this cost by the maximum convoke contribution from the given creatures.
     * Each creature pays for one colored symbol matching its color, or one generic mana.
     */
    fun reduceByConvoke(creatureColors: List<Set<Color>>): ManaCost {
        if (creatureColors.isEmpty()) return this
        val assigned = matchConvokePips(creatureColors)
        val unpaid = symbols.filterIndexed { index, _ -> index !in assigned }
        return ManaCost(unpaid).reduceGeneric(assigned.count { it == -1 })
    }

    /**
     * Match the colored part of an announced convoke payment. Each tap has one declared
     * color and cannot spill over to generic mana, even when its color fits no symbol.
     */
    fun reduceByConvokeColors(colors: List<Color>): ManaCost {
        if (colors.isEmpty()) return this
        val assigned = matchConvokePips(colors.map { setOf(it) })
        return ManaCost(symbols.filterIndexed { index, _ -> index !in assigned })
    }

    /** A maximum convoke payment by creature index. A null color pays for one generic mana. */
    fun convokePlan(creatureColors: List<Set<Color>>): Map<Int, Color?> = buildMap {
        var generic = genericAmount
        matchConvokePips(creatureColors).forEachIndexed { index, pip ->
            if (pip >= 0) {
                put(index, symbols[pip].colors.first { it in creatureColors[index] })
            } else if (generic > 0) {
                put(index, null)
                generic--
            }
        }
    }

    /**
     * Match the colored pips first, then the hybrid and Phyrexian ones (CR 107.4e, 107.4f). Reassign a multicolored creature when a later
     * pip has fewer options (e.g. a green-black creature and a green one can cover {G}{B}).
     */
    private fun matchConvokePips(creatureColors: List<Set<Color>>): IntArray {
        val assigned = IntArray(creatureColors.size) { -1 }
        fun match(pip: Int, seen: BooleanArray): Boolean {
            val colors = symbols[pip].colors
            for (index in creatureColors.indices) {
                if (seen[index] || colors.none { it in creatureColors[index] }) continue
                seen[index] = true
                if (assigned[index] == -1 || match(assigned[index], seen)) {
                    assigned[index] = pip
                    return true
                }
            }
            return false
        }
        // With only some pips paid by convoke, keep the more flexible pips for mana or life.
        symbols.forEachIndexed { index, symbol ->
            if (symbol is ManaSymbol.Colored) match(index, BooleanArray(creatureColors.size))
        }
        symbols.forEachIndexed { index, symbol ->
            if (symbol !is ManaSymbol.Colored && symbol.colors.isNotEmpty()) {
                match(index, BooleanArray(creatureColors.size))
            }
        }
        return assigned
    }

    /**
     * This cost as it must be paid when only mana of [colors] may be spent on it — "spend only mana
     * of the chosen color to activate this ability"
     * ([com.wingedsheep.sdk.scripting.ActivatedAbility.payOnlyWithManaOf]). Each generic mana becomes
     * one pip of the color (`{3}` → `{U}{U}{U}`), or, for two colors, a hybrid pip either pays
     * (CR 107.4e). A colored or Phyrexian pip of an allowed color stays; a hybrid pip narrows to its
     * allowed half (`{U/R}` with only blue allowed → `{U}`).
     *
     * Returns null when no mana of [colors] can pay the cost, or when the restriction can't be
     * written in symbols: a pip of another color, `{C}`, `{S}`, `{X}`, a twobrid pip, any mana at all
     * when [colors] is empty (a color never chosen), or generic mana when [colors] holds more than two
     * colors. Callers treat null as unpayable, so the restriction fails closed rather than letting
     * other mana through. A cost with no symbols is returned unchanged.
     */
    fun payableOnlyWith(colors: Set<Color>): ManaCost? {
        if (symbols.isEmpty()) return this
        val genericPip: ManaSymbol? = when (colors.size) {
            1 -> ManaSymbol.Colored(colors.single())
            2 -> colors.sortedBy { it.ordinal }.let { (a, b) -> ManaSymbol.Hybrid(a, b) }
            else -> null
        }
        val result = mutableListOf<ManaSymbol>()
        for (symbol in symbols) {
            when (symbol) {
                is ManaSymbol.Generic -> if (symbol.amount > 0) {
                    val pip = genericPip ?: return null
                    repeat(symbol.amount) { result += pip }
                }
                is ManaSymbol.Colored -> if (symbol.color in colors) result += symbol else return null
                is ManaSymbol.Phyrexian -> if (symbol.color in colors) result += symbol else return null
                is ManaSymbol.HybridPair -> {
                    val allowed = listOf(symbol.color1, symbol.color2).filter { it in colors }
                    result += when {
                        allowed.size == 2 -> symbol
                        allowed.size == 1 && symbol is ManaSymbol.Hybrid -> ManaSymbol.Colored(allowed.single())
                        allowed.size == 1 && symbol is ManaSymbol.HybridPhyrexian -> ManaSymbol.Phyrexian(allowed.single())
                        else -> return null
                    }
                }
                ManaSymbol.Colorless, ManaSymbol.Snow, ManaSymbol.X, is ManaSymbol.MonocolorHybrid -> return null
            }
        }
        return ManaCost(result)
    }

    /**
     * Return a relaxed cost where every colored requirement of a color other than [substitute] may
     * *also* be paid with [substitute] — the narrower "you may spend [color] mana as though it were
     * mana of any color" relaxation (CR 609.4b), as opposed to [relaxColors]'s "mana of any type
     * can be spent".
     *
     * Modelled by rewriting each `{C}`-style colored pip into a hybrid of its own color and
     * [substitute]: `{G}` becomes `{G/U}` for Quicksilver Elemental's blue substitution, which is
     * exactly "pay this with green or with blue" and needs no new payment path — the solver and
     * affordability checks already understand hybrids (CR 118.7e).
     *
     * Deliberately narrower than [relaxColors] in three places, because the printed wording is:
     * generic and `{C}` requirements are untouched (they are not *colored*), and hybrid/Phyrexian
     * pips are left alone — each already offers a choice, and no printed card turns on widening one.
     */
    fun relaxColorsTo(substitute: Color): ManaCost {
        if (symbols.none { it is ManaSymbol.Colored && it.color != substitute }) return this
        return ManaCost(
            symbols.map { symbol ->
                if (symbol is ManaSymbol.Colored && symbol.color != substitute)
                    ManaSymbol.Hybrid(symbol.color, substitute)
                else symbol
            }
        )
    }

    /**
     * Return this cost with every [color] mana symbol also payable with 2 life — "For each {B} in a
     * cost, you may pay 2 life rather than pay that mana" (K'rrik, Son of Yawgmoth).
     *
     * Modelled by rewriting each substitutable symbol into the Phyrexian symbol that already means
     * "this mana or 2 life" (CR 107.4f), so no new payment path is needed:
     *  - `{B}` becomes `{B/P}`;
     *  - a two-color hybrid with a [color] half, `{B/R}` or `{R/B}`, becomes the hybrid Phyrexian
     *    `{B/R/P}` — [color] first, because a hybrid Phyrexian's life choice is keyed by its first
     *    color ([ManaSymbol.phyrexianLifeColor]) — since K'rrik's ruling lets you choose to pay it
     *    as `{B}` and then pay life for that.
     *
     * Generic, `{C}`, `{X}` and existing Phyrexian symbols are untouched, as is the monocolored
     * hybrid `{2/B}`: no symbol can say "two generic, one [color], or 2 life", so that choice stays
     * mana-only. Mana value is unaffected either way — a Phyrexian symbol is still 1.
     */
    fun withLifePayable(color: Color): ManaCost {
        fun substitute(symbol: ManaSymbol): ManaSymbol = when {
            symbol is ManaSymbol.Colored && symbol.color == color -> ManaSymbol.Phyrexian(color)
            symbol is ManaSymbol.Hybrid && symbol.color1 == color -> ManaSymbol.HybridPhyrexian(color, symbol.color2)
            symbol is ManaSymbol.Hybrid && symbol.color2 == color -> ManaSymbol.HybridPhyrexian(color, symbol.color1)
            else -> symbol
        }
        if (symbols.none { substitute(it) != it }) return this
        return ManaCost(symbols.map(::substitute))
    }

    /**
     * Return a relaxed cost where every colored, hybrid, phyrexian, and colorless requirement
     * is converted into generic mana — suitable for "mana of any type can be spent" effects
     * (e.g. Taster of Wares, Cruelclaw's Heist).
     *
     * Generic, X, and existing generic-equivalent symbols are preserved; only color/type
     * requirements are dropped.
     */
    fun relaxColors(): ManaCost = relaxRequirements(keepColorless = false)

    /**
     * Return a relaxed cost for "you may spend mana as though it were mana of any color" (CR
     * 609.4b — Stolen Strategy, Curse of Hospitality): every colored, hybrid, Phyrexian and
     * monocolored-hybrid requirement becomes generic, so any mana — colorless included — pays it.
     * Narrower than [relaxColors]: colorless is a *type*, not a color, so a `{C}` pip still
     * demands colorless mana.
     */
    fun relaxColoredRequirements(): ManaCost = relaxRequirements(keepColorless = true)

    private fun relaxRequirements(keepColorless: Boolean): ManaCost {
        fun relaxes(symbol: ManaSymbol): Boolean = when (symbol) {
            // Each of these is a single-mana requirement once colors are relaxed: a
            // monocolored hybrid's colored side ({B} in {2/B}) is 1 mana of any type.
            is ManaSymbol.Colored, is ManaSymbol.Hybrid, is ManaSymbol.Phyrexian,
            is ManaSymbol.HybridPhyrexian, is ManaSymbol.MonocolorHybrid -> true
            is ManaSymbol.Colorless -> !keepColorless
            // {S} still demands snow mana — "any type" relaxes the type, not the source.
            is ManaSymbol.Generic, is ManaSymbol.X, ManaSymbol.Snow -> false
        }
        if (symbols.none(::relaxes)) return this
        val addedGeneric = symbols.count(::relaxes)
        val keptSymbols = symbols.filterNot(::relaxes)
        val existingGeneric = keptSymbols.filterIsInstance<ManaSymbol.Generic>().sumOf { it.amount }
        val nonGenericKept = keptSymbols.filterNot { it is ManaSymbol.Generic }
        val totalGeneric = existingGeneric + addedGeneric
        val genericList = if (totalGeneric > 0) listOf(ManaSymbol.Generic(totalGeneric)) else emptyList()
        return ManaCost(genericList + nonGenericKept)
    }

    operator fun plus(other: ManaCost): ManaCost {
        val mergedGeneric = this.genericAmount + other.genericAmount
        val nonGeneric = this.symbols.filterNot { it is ManaSymbol.Generic } +
            other.symbols.filterNot { it is ManaSymbol.Generic }
        val genericSymbol = if (mergedGeneric > 0) listOf(ManaSymbol.generic(mergedGeneric)) else emptyList()
        return ManaCost(genericSymbol + nonGeneric)
    }

    /**
     * Repeat this cost [n] times — `{1}{R} * 3` = `{3}{R}{R}{R}`. Used to test whether an
     * activated ability with a fixed mana cost can be paid N times in a row (color-aware),
     * rather than naively dividing total mana by CMC.
     */
    operator fun times(n: Int): ManaCost {
        require(n >= 0) { "Cannot multiply a mana cost by a negative number: $n" }
        if (n == 0) return ZERO
        return (1 until n).fold(this) { acc, _ -> acc + this }
    }

    /** The rendered cost, kept because every view and mana-ability offer prints the same few costs again. */
    private var text: String? = null

    override fun toString(): String = text ?: symbols.joinToString("").also { text = it }

    companion object {
        val ZERO = ManaCost(emptyList())

        fun parse(costString: String): ManaCost {
            if (costString.isBlank()) return ZERO

            val symbols = mutableListOf<ManaSymbol>()
            val regex = Regex("""\{([^}]+)}""")

            regex.findAll(costString).forEach { match ->
                val content = match.groupValues[1]
                val symbol = when {
                    content == "W" -> ManaSymbol.W
                    content == "U" -> ManaSymbol.U
                    content == "B" -> ManaSymbol.B
                    content == "R" -> ManaSymbol.R
                    content == "G" -> ManaSymbol.G
                    content == "C" -> ManaSymbol.C
                    content == "X" -> ManaSymbol.X
                    content == "S" -> ManaSymbol.S
                    content.toIntOrNull() != null -> ManaSymbol.generic(content.toInt())
                    content.length == 3 && content.startsWith("C/") -> {
                        val color = requireNotNull(Color.fromSymbol(content.last())) { "Unknown hybrid mana symbol: {$content}" }
                        ManaSymbol.MonocolorHybrid(1, color, colorlessAlternative = true)
                    }
                    // Monocolored hybrid ("twobrid") mana: {2/B}, {2/G}, etc. — pay generic OR
                    // one mana of the color. Must precede the two-color hybrid branch below, which
                    // would otherwise try to read a color from the leading digit and fail.
                    content.contains("/") && content.substringBefore("/").toIntOrNull() != null -> {
                        val generic = content.substringBefore("/").toInt()
                        val color = content.substringAfter("/").firstOrNull()?.let { Color.fromSymbol(it) }
                        if (color != null) {
                            ManaSymbol.MonocolorHybrid(generic, color)
                        } else {
                            throw IllegalArgumentException("Unknown monocolored hybrid mana symbol: {$content}")
                        }
                    }
                    // Hybrid Phyrexian mana: {R/G/P}, {W/U/P}, etc. (CR 107.4f)
                    content.count { it == '/' } == 2 && content.endsWith("/P") -> {
                        val parts = content.split("/")
                        val color1 = parts[0].singleOrNull()?.let { Color.fromSymbol(it) }
                        val color2 = parts[1].singleOrNull()?.let { Color.fromSymbol(it) }
                        if (color1 != null && color2 != null) {
                            ManaSymbol.HybridPhyrexian(color1, color2)
                        } else {
                            throw IllegalArgumentException("Unknown hybrid Phyrexian mana symbol: {$content}")
                        }
                    }
                    // Hybrid mana: {W/U}, {G/U}, etc.
                    content.contains("/") && !content.contains("P") -> {
                        val parts = content.split("/")
                        if (parts.size == 2) {
                            val color1 = Color.fromSymbol(parts[0][0])
                            val color2 = Color.fromSymbol(parts[1][0])
                            if (color1 != null && color2 != null) {
                                ManaSymbol.Hybrid(color1, color2)
                            } else {
                                throw IllegalArgumentException("Unknown hybrid mana symbol: {$content}")
                            }
                        } else {
                            throw IllegalArgumentException("Unknown mana symbol: {$content}")
                        }
                    }
                    // Phyrexian mana: {W/P}, {G/P}, etc.
                    content.contains("/P") -> {
                        val colorPart = content.substringBefore("/P")
                        val color = Color.fromSymbol(colorPart[0])
                        if (color != null) {
                            ManaSymbol.Phyrexian(color)
                        } else {
                            throw IllegalArgumentException("Unknown Phyrexian mana symbol: {$content}")
                        }
                    }
                    else -> throw IllegalArgumentException("Unknown mana symbol: {$content}")
                }
                symbols.add(symbol)
            }

            return ManaCost(symbols)
        }

        fun of(vararg symbols: ManaSymbol): ManaCost = ManaCost(symbols.toList())
    }
}
