/**
 * Parse a mana cost string into individual symbols.
 * e.g., "{4}{U}{B}" -> ["4", "U", "B"]
 */
export function parseManaCost(manaCost: string): string[] {
  const symbols: string[] = []
  const regex = /\{([^}]+)\}/g
  let match
  while ((match = regex.exec(manaCost)) !== null) {
    symbols.push(match[1]!)
  }
  return symbols
}

const COLOR_PIP = new Set(['W', 'U', 'B', 'R', 'G'])

/**
 * Can this printed mana cost be paid using only colored mana of [allowedColors]
 * (single-letter WUBRG)? This drives the "at most" deckbuilder filter, which
 * asks whether a card is castable in a deck limited to a colour set.
 *
 * A hybrid pip like `{R/W}` is payable with EITHER half (CR 107.4e), so a
 * `{R/W}` card is castable in a mono-white *or* mono-red deck and must survive
 * "at most W". Phyrexian (`{W/P}`) and monocolor-hybrid / "twobrid" (`{2/W}`)
 * pips always have a non-colored payment (life / generic), so they never force
 * a colour. Generic / X / colorless / snow symbols never force a colour either.
 */
export function manaCostCastableWith(manaCost: string, allowedColors: ReadonlySet<string>): boolean {
  for (const raw of parseManaCost(manaCost)) {
    const sym = raw.toUpperCase()
    if (sym.includes('/')) {
      const halves = sym.split('/')
      if (halves.includes('P')) continue // Phyrexian — pay 2 life
      if (halves.some((h) => /^\d+$/.test(h))) continue // twobrid — pay generic
      if (halves.some((h) => allowedColors.has(h))) continue // hybrid — either colour
      return false
    }
    if (COLOR_PIP.has(sym) && !allowedColors.has(sym)) return false
  }
  return true
}

/** Every colour letter appearing anywhere in the printed cost (including both halves of a hybrid). */
export function manaCostColors(manaCost: string): Set<string> {
  const colors = new Set<string>()
  for (const raw of parseManaCost(manaCost)) {
    for (const half of raw.toUpperCase().split('/')) {
      if (COLOR_PIP.has(half)) colors.add(half)
    }
  }
  return colors
}

/**
 * "At most" deckbuilder semantics: can this card be *played* in a deck limited
 * to [allowedColors] (single-letter WUBRG)? The card must be castable from its
 * cost (hybrid pips give a choice — see [manaCostCastableWith]), and any colour
 * in its identity that the cost doesn't account for — off-color activation
 * costs, dual-land subtypes — must itself be within the allowed set.
 */
export function playableWithinColors(
  manaCost: string,
  colorIdentity: ReadonlySet<string>,
  allowedColors: ReadonlySet<string>,
): boolean {
  const costColors = manaCostColors(manaCost)
  for (const c of colorIdentity) {
    if (!costColors.has(c) && !allowedColors.has(c)) return false
  }
  return manaCostCastableWith(manaCost, allowedColors)
}

/**
 * Build the remaining mana cost symbols after applying N delve exiles.
 * Reduces the generic portion only.
 */
export function getRemainingCostSymbols(originalSymbols: string[], delveCount: number): string[] {
  const remaining = [...originalSymbols]
  let reductionsLeft = delveCount
  for (let i = 0; i < remaining.length && reductionsLeft > 0; i++) {
    const symbol = remaining[i]!
    if (/^\d+$/.test(symbol)) {
      const genericValue = parseInt(symbol, 10)
      if (genericValue > reductionsLeft) {
        remaining[i] = String(genericValue - reductionsLeft)
        reductionsLeft = 0
      } else {
        reductionsLeft -= genericValue
        remaining.splice(i, 1)
        i--
      }
    }
  }
  return remaining
}

/**
 * Apply a Harmonize creature-tap to a mana cost. The tap reduces the *generic*
 * mana the player must still pay by the chosen creature's power — printed {N}
 * first, then the generic {X} (the {X} is generic per the TDM release notes,
 * mirrored server-side by `CastCostTotaller.paymentXValue`). Colored
 * pips are untouched, and the effect's chosen X (sent as `action.xValue`) is
 * unchanged — only the mana *paid* shrinks.
 *
 * Expands {X} to [xValue] first, then removes [reduction] generic in array order
 * (which, for land pre-selection, has the same total as the printed-first engine
 * rule — lands don't distinguish printed generic from the generic {X}).
 */
export function reduceCostByHarmonizeTap(
  manaCost: string,
  xValue: number,
  reduction: number,
): string[] {
  const expanded = parseManaCost(manaCost).map((s) => (s === 'X' ? String(xValue) : s))
  return getRemainingCostSymbols(expanded, reduction)
}

/**
 * Materialize each {X} as the announced X (CR 601.2f: the total cost includes X as generic mana),
 * so a payment that pays generic — convoke, delve — visibly pays it down. An X of 0 drops the
 * symbol rather than leaving a {0} pip. [xValue] null/undefined means X hasn't been chosen (an ability,
 * or no X at all): the symbols come back unchanged.
 */
export function materializeX(symbols: readonly string[], xValue: number | null | undefined): string[] {
  if (xValue == null) return [...symbols]
  return symbols.flatMap((s) => (s === 'X' ? (xValue > 0 ? [String(xValue)] : []) : [s]))
}

/**
 * [manaCost] with each {X} written as the pips that may pay it, for an X only some colours can pay
 * ("spend only black mana on X"): {X}{1}{B} with X = 2 reads {B}{B}{1}{B}. Two colours make a
 * hybrid pip, which either pays.
 */
export function withRestrictedX(manaCost: string, xValue: number, colors: readonly string[]): string {
  return manaCost.replaceAll('{X}', `{${colors.join('/')}}`.repeat(xValue))
}

/**
 * How much of a colour-restricted X mana still has to pay once [genericPaid] of the cost was paid
 * without mana (convoke, delve, improvise, harmonize). Those pay the printed generic first and what
 * is left over pays X, whatever its colour: nothing was spent, so "spend only" doesn't apply. The
 * server credits them in the same order (`CastCostTotaller.paymentXValue`).
 */
export function restrictedXOwed(manaCost: string, xValue: number, genericPaid: number): number {
  const symbols = parseManaCost(manaCost)
  const xCount = symbols.filter((s) => s === 'X').length
  if (xCount === 0) return 0
  const printedGeneric = symbols.reduce((sum, s) => sum + (/^\d+$/.test(s) ? parseInt(s, 10) : 0), 0)
  const leftover = Math.max(0, genericPaid - printedGeneric)
  return Math.ceil(Math.max(0, xValue * xCount - leftover) / xCount)
}

/**
 * Build the remaining mana cost symbols after applying convoke creatures.
 * Each creature pays for one colored symbol (exact or matching half of a hybrid,
 * per CR 107.4e / 702.51a) or one generic mana.
 *
 * Convoke payment colors arrive as backend `Color` enum names ("WHITE", "BLUE"...)
 * while cost symbols parse as pip letters ("W", "U"...), so both letter and
 * enum-name inputs are accepted and normalised to a pip letter for matching.
 */
const COLOR_NAME_TO_PIP: Record<string, string> = {
  WHITE: 'W', BLUE: 'U', BLACK: 'B', RED: 'R', GREEN: 'G',
}

export function getRemainingCostAfterConvoke(
  originalSymbols: string[],
  convokedCreatures: Record<string, { color: string | null }>
): string[] {
  const remaining = [...originalSymbols]

  for (const { color } of Object.values(convokedCreatures)) {
    if (color) {
      const pip = COLOR_NAME_TO_PIP[color] ?? color
      const exactIdx = remaining.indexOf(pip)
      if (exactIdx >= 0) {
        remaining.splice(exactIdx, 1)
        continue
      }
      const hybridIdx = remaining.findIndex(
        s => s.includes('/') && s.split('/').includes(pip)
      )
      if (hybridIdx >= 0) remaining.splice(hybridIdx, 1)
    } else {
      // Creature pays for generic mana
      const gIdx = remaining.findIndex(s => /^\d+$/.test(s))
      if (gIdx >= 0) {
        const val = parseInt(remaining[gIdx]!, 10)
        if (val > 1) {
          remaining[gIdx] = String(val - 1)
        } else {
          remaining.splice(gIdx, 1)
        }
      }
    }
  }

  return remaining
}

/**
 * A unit of floating mana available for a payment: a pip letter ("W".."G", "C" for colorless).
 * Mirrors the numeric pool fields plus the server's per-action eligible restricted entries.
 */
interface AvailableMana {
  readonly white: number
  readonly blue: number
  readonly black: number
  readonly red: number
  readonly green: number
  readonly colorless: number
}

/** A single unit of restricted mana the server flagged eligible for this payment. */
interface EligibleRestrictedMana {
  /** Pip letter ("W".."G") or null/undefined for colorless. */
  readonly color?: string | null
}

/**
 * Subtract the player's floating mana from [symbols] and return the symbols still owed.
 *
 * Pays exact-color pips first, then hybrid pips (CR 107.4e — a hybrid symbol is a colored symbol
 * of both halves), then generic — the same order the server's `ManaPool.payPartial` uses, so the
 * client's affordability check matches the actual payment.
 *
 * [eligibleRestricted] is the conditional mana ("spend this mana only to …") the *server* has
 * already judged eligible for this specific action (`LegalActionInfo.eligibleRestrictedMana`).
 * It spends exactly like unrestricted mana here; ignoring it greys out casts the server would
 * accept — e.g. convoking a big creature while Ashling, Rimebound's MV4+ mana is floating.
 */
export function applyManaPoolToCost(
  symbols: string[],
  pool: AvailableMana | undefined,
  eligibleRestricted: readonly EligibleRestrictedMana[] | undefined = undefined,
): string[] {
  const remaining = [...symbols]
  const available: Record<string, number> = {
    W: pool?.white ?? 0,
    U: pool?.blue ?? 0,
    B: pool?.black ?? 0,
    R: pool?.red ?? 0,
    G: pool?.green ?? 0,
    C: pool?.colorless ?? 0,
  }
  for (const entry of eligibleRestricted ?? []) {
    const pip = entry.color ?? 'C'
    if (pip in available) available[pip]!++
  }

  const pips = ['W', 'U', 'B', 'R', 'G', 'C']
  for (const pip of pips) {
    while (available[pip]! > 0) {
      const idx = remaining.indexOf(pip)
      if (idx < 0) break
      remaining.splice(idx, 1)
      available[pip]!--
    }
  }

  for (const pip of pips) {
    if (pip === 'C') continue
    while (available[pip]! > 0) {
      const idx = remaining.findIndex((s) => s.includes('/') && s.split('/').includes(pip))
      if (idx < 0) break
      remaining.splice(idx, 1)
      available[pip]!--
    }
  }

  let generic = pips.reduce((sum, pip) => sum + available[pip]!, 0)
  while (generic > 0) {
    const idx = remaining.findIndex((s) => /^\d+$/.test(s))
    if (idx < 0) break
    const value = parseInt(remaining[idx]!, 10)
    if (value > 1) {
      remaining[idx] = String(value - 1)
    } else {
      remaining.splice(idx, 1)
    }
    generic--
  }

  return remaining
}

/**
 * Total mana still needed for [symbols]: generic symbols count as their value, every other
 * symbol as one.
 */
export function totalManaNeeded(symbols: string[]): number {
  let total = 0
  for (const s of symbols) {
    const num = parseInt(s, 10)
    total += isNaN(num) ? 1 : num
  }
  return total
}

/**
 * Whether playing a card for [low], its cheapest current price, is cheaper or dearer than the card
 * says. A split card prints one cost per half ("{1}{R} // {1}{U}") and either may be the one on
 * offer, so a price within the halves' span is neither.
 */
export function priceAgainstPrinted(printed: string, low: string): { isReduced: boolean; isIncreased: boolean } {
  const halves = printed.split('//').map((half) => totalManaNeeded(parseManaCost(half)))
  const price = totalManaNeeded(parseManaCost(low))
  return { isReduced: price < Math.min(...halves), isIncreased: price > Math.max(...halves) }
}

/**
 * The cheapest of several alternative renderings of the same cost — the one whose total mana is
 * lowest — or undefined when there are none.
 *
 * Emerge (CR 702.119a) sends one resulting cost per creature the player could sacrifice, since the
 * sacrifice's mana value comes off the emerge cost. The cast button shows the best case so the
 * number it displays and the fact that it is enabled can't contradict each other.
 */
export function cheapestCost(costs: readonly string[]): string | undefined {
  let cheapest: string | undefined
  let cheapestTotal = Number.POSITIVE_INFINITY
  for (const cost of costs) {
    const total = totalManaNeeded(parseManaCost(cost))
    if (total < cheapestTotal) {
      cheapest = cost
      cheapestTotal = total
    }
  }
  return cheapest
}

/**
 * Minimal description of a mana source needed for preview trimming.
 * Mirrors the server-provided `ManaSourceInfo` shape. Generic over the
 * entityId type so callers using a branded `EntityId` don't lose that type.
 */
export interface TrimmableManaSource<Id> {
  readonly entityId: Id
  readonly producesColors?: readonly string[]
  readonly producesColorless?: boolean
  readonly manaAmount?: number
}

/**
 * Trim the server's auto-tap preview down to the subset needed for the given
 * reduced cost symbols.
 *
 * The engine is authoritative: on submit, `CastPaymentProcessor.explicitPay` /
 * `ActivateAbilityHandler.execute` re-solve against the selected sources and
 * tap only the minimum subset needed after convoke/delve has reduced the cost.
 * This function is purely a UI hint so the highlighted pre-selection reflects
 * what the engine will actually do — it walks the priority-ordered source list
 * the server already picked (basics before duals, etc.) and keeps only the
 * prefix that covers the reduced cost.
 */
export function trimAutoTapPreview<Id>(
  fullPreview: readonly Id[],
  availableSources: readonly TrimmableManaSource<Id>[],
  remainingCostSymbols: string[],
): Id[] {
  const coloredReqs: Record<string, number> = {}
  let genericReq = 0
  for (const s of remainingCostSymbols) {
    if (s === 'X') continue
    const num = parseInt(s, 10)
    if (!isNaN(num)) {
      genericReq += num
    } else {
      coloredReqs[s] = (coloredReqs[s] ?? 0) + 1
    }
  }

  const sourceById = new Map(availableSources.map((s) => [s.entityId, s]))
  const kept: Id[] = []

  const hasUnmetRequirements = () => {
    if (genericReq > 0) return true
    for (const v of Object.values(coloredReqs)) if (v > 0) return true
    return false
  }

  for (const sourceId of fullPreview) {
    if (!hasUnmetRequirements()) break

    const source = sourceById.get(sourceId)
    if (!source) {
      // Preserve unknown sources to avoid accidental drops
      kept.push(sourceId)
      continue
    }

    const amount = source.manaAmount ?? 1
    const colors = source.producesColors ?? []

    // Prefer assigning to a colored requirement this source can pay: an exact pip first, then a
    // hybrid pip one of its colours covers (CR 107.4e).
    let consumedColor = false
    const payable =
      colors.find((color) => (coloredReqs[color] ?? 0) > 0) ??
      colors
        .map((color) => Object.keys(coloredReqs).find((req) => (coloredReqs[req] ?? 0) > 0 && req.split('/').includes(color)))
        .find((req) => req !== undefined)
    if (payable !== undefined) {
      coloredReqs[payable]!--
      consumedColor = true
      // Extra mana beyond the one colored pip can go to generic
      if (amount > 1) {
        genericReq = Math.max(0, genericReq - (amount - 1))
      }
    }

    if (consumedColor) {
      kept.push(sourceId)
      continue
    }

    // Otherwise assign to generic (any source can pay generic)
    if (genericReq > 0) {
      genericReq = Math.max(0, genericReq - amount)
      kept.push(sourceId)
      continue
    }
    // This source would contribute nothing — drop it.
  }

  return kept
}

/**
 * [manaCost] with the Phyrexian pips at [lifePipIndices] (indices into [parseManaCost]) paid with
 * 2 life each (CR 107.4f): those pips drop out, and every other Phyrexian pip is owed as its mana
 * half — `{G/P}` as `{G}`, hybrid `{R/G/P}` as `{R/G}`. What's left is what the lands must pay.
 */
export function manaCostAfterPhyrexianLife(manaCost: string, lifePipIndices: readonly number[]): string {
  return parseManaCost(manaCost)
    .flatMap((symbol, index) => {
      if (!symbol.endsWith('/P')) return [symbol]
      return lifePipIndices.includes(index) ? [] : [symbol.slice(0, -2)]
    })
    .map((symbol) => `{${symbol}}`)
    .join('')
}

/**
 * Which Phyrexian pips the mana picker should start out paying with life: each one no available
 * mana can pay (no source or floating mana of its colour), then as many more as [manaShortfall] —
 * how far the available mana falls short of the whole cost — needs, as long as [life] covers 2 per
 * pip. Everything else starts as mana — the same "life only when mana can't" default the
 * engine's auto-payer uses (`ManaSolver.choosePhyrexianLifePayments`). A UI default only: the
 * player toggles freely and the engine validates the result.
 */
export function defaultPhyrexianLifePips(
  manaCost: string,
  availableColors: ReadonlySet<string>,
  life: number,
  manaShortfall = 0,
): number[] {
  const lifePips: number[] = []
  const payablePips: number[] = []
  const payWithLife = (index: number) => {
    if ((lifePips.length + 1) * 2 <= life) lifePips.push(index)
  }
  parseManaCost(manaCost).forEach((symbol, index) => {
    if (!symbol.endsWith('/P')) return
    const colors = symbol.slice(0, -2).split('/')
    if (colors.some((color) => availableColors.has(color))) payablePips.push(index)
    else payWithLife(index)
  })
  for (const index of payablePips) {
    if (lifePips.length >= manaShortfall) break
    payWithLife(index)
  }
  return lifePips.sort((a, b) => a - b)
}

/**
 * Build an auto-tap pre-selection from scratch when the server didn't provide
 * one. The server computes its preview by solving the **printed** cost; if a
 * spell can only be afforded once an alternative payment (convoke/delve) has
 * trimmed the cost, the server's preview is null and post-convoke pre-selection
 * would be empty. After convoke applies, this picks lands greedily to cover the
 * remaining cost so the player isn't left to hand-pick lands.
 *
 * Uses the same priority-ordered source list the server provided (basics before
 * duals, etc.) and the same colored-first-then-generic logic as
 * [trimAutoTapPreview]. The engine re-solves on submit, so over-selection is
 * safe — the preview is purely a UI hint.
 */
export function computeAutoTapPreview<Id>(
  availableSources: readonly TrimmableManaSource<Id>[],
  remainingCostSymbols: string[],
): Id[] {
  const fullPreview = availableSources.map((s) => s.entityId)
  return trimAutoTapPreview(fullPreview, availableSources, remainingCostSymbols)
}

/**
 * Sum of what the server's mana sources could add, minus any the player is tapping for another
 * payment (a Llanowar Elves convoked for {G} can't also tap for mana). An upper bound: it ignores
 * colour, so it over-counts before it under-counts.
 */
export function totalManaFromSources(
  sources: readonly { entityId?: string; manaAmount?: number }[] | undefined | null,
  excludedIds: ReadonlySet<string> = new Set(),
): number {
  if (!sources) return 0
  let total = 0
  for (const s of sources) {
    if (s.entityId && excludedIds.has(s.entityId)) continue
    total += s.manaAmount ?? 1
  }
  return total
}

/**
 * How much mana a partial alternative-payment selection *looks* short by, after floating mana
 * and every remaining source: 0 when the client's estimate says the rest is payable.
 *
 * This is a hint for the payment HUDs, never a gate. The engine is the authority on whether a
 * cast is payable — `CastSpellHandler.validatePayment` runs a colour-aware solve over the real
 * sources, and `AlternativePaymentHandler.validateForSpell` checks every convoke/delve/tap choice
 * — so a HUD that greyed its Cast button out on this number would be suppressing casts the
 * server would accept (a Phyrexian pip payable with life, a source this count can't see) and
 * letting through ones it wouldn't (two Mountains toward {U}{U}). The button stays live and the
 * server's answer, accept or a toast naming the problem, is the verdict.
 */
export function estimatedShortfall(
  remainingSymbols: string[],
  pool: Parameters<typeof applyManaPoolToCost>[1],
  eligibleRestricted: Parameters<typeof applyManaPoolToCost>[2],
  sources: readonly { entityId?: string; manaAmount?: number }[] | undefined | null,
  excludedIds: ReadonlySet<string> = new Set(),
): number {
  const needed = totalManaNeeded(applyManaPoolToCost(remainingSymbols, pool, eligibleRestricted))
  return Math.max(0, needed - totalManaFromSources(sources, excludedIds))
}

/**
 * Which of a creature's colours (backend `Color` names) it should pay for convoke given the pips
 * still open: an exact coloured pip first, then a hybrid pip one of its colours covers
 * (CR 107.4e), else null — pay generic. Only a *preference*; the server checks the creature
 * actually is that colour (`AlternativePaymentHandler.validateForSpell`).
 */
export function pickConvokeColor(remainingSymbols: readonly string[], creatureColors: readonly string[]): string | null {
  const pips = creatureColors.map((c) => COLOR_NAME_TO_PIP[c] ?? c)
  for (let i = 0; i < pips.length; i++) {
    if (remainingSymbols.includes(pips[i]!)) return creatureColors[i]!
  }
  for (let i = 0; i < pips.length; i++) {
    const pip = pips[i]!
    if (remainingSymbols.some((s) => s.includes('/') && s.split('/').includes(pip))) return creatureColors[i]!
  }
  return null
}

const PHYREXIAN_PIP_COLOR_NAME: Record<string, string> = {
  W: 'WHITE', U: 'BLUE', B: 'BLACK', R: 'RED', G: 'GREEN',
}

/**
 * The server colour names (`"WHITE"`, …) of [manaCost]'s Phyrexian pips at [lifePipIndices] — the
 * multiset the engine's `phyrexianLifePayments` fields take. A hybrid Phyrexian pip pays its life
 * as its first colour.
 */
export function phyrexianLifePaymentColors(manaCost: string, lifePipIndices: readonly number[]): string[] {
  const symbols = parseManaCost(manaCost)
  return lifePipIndices.map((index) => {
    const color = symbols[index]?.split('/')[0] ?? ''
    return PHYREXIAN_PIP_COLOR_NAME[color] ?? color
  })
}
