package com.wingedsheep.engine.mechanics.mana

import com.wingedsheep.engine.state.components.identity.CardComponent

/**
 * The subtypes an object effectively has when evaluating mana-spending restrictions.
 *
 * Changeling makes a card every creature type in every zone, so a Shapeshifter spell on the
 * stack (Firdoch Core) is an Elf spell, a Goblin spell, … and restricted mana keyed to a chosen
 * creature type (Eclipsed Realms, Cavern of Souls, Unclaimed Territory) must be spendable on it.
 * The printed type line alone doesn't say so — spells aren't projected by the layer system, so
 * the expansion the projector does for battlefield permanents has to be redone here.
 */
internal fun paymentSubtypesOf(cardComponent: CardComponent): Set<String> =
    cardComponent.printedNames.subtypesWithChangeling

/** [paymentSubtypesOf] for [cardComponent] as a spell [casterId] casts, after cross-zone type grants. */
internal fun spellSubtypesOf(
    state: com.wingedsheep.engine.state.GameState,
    casterId: com.wingedsheep.sdk.model.EntityId,
    cardComponent: CardComponent,
): Set<String> =
    state.projectedState.spellSubtypes(casterId, cardComponent.typeLine.isCreature, paymentSubtypesOf(cardComponent))

/**
 * The mana-spending context for casting the spell described by [cardComponent] — the shape every
 * cast path (enumeration, validation, payment) needs so conditional mana ("spend this mana only
 * to …") is judged against the same characteristics.
 *
 * [SpellPaymentContext.manaValue] is the card's *printed* mana value: cost reductions and
 * alternative payments like convoke pay part of a cost, they never change the spell's mana value
 * (CR 202.3), so a {3}{R}{R} spell convoked down to one real mana is still MV 5 for
 * [com.wingedsheep.sdk.scripting.effects.ManaRestriction.SpellsWithManaValueAtLeast] (Ashling, Rimebound).
 */
internal fun spellPaymentContextFor(
    cardComponent: CardComponent,
    isKicked: Boolean = false,
    isFromExile: Boolean = false,
    spellCard: com.wingedsheep.engine.state.ObjectRef? = null,
    isOwnCommander: Boolean = false,
    isFromHand: Boolean = true,
    isFromGraveyard: Boolean = false,
    // Any player's graveyard, the caster's own included ("from a graveyard").
    isFromAnyGraveyard: Boolean = false,
    caster: com.wingedsheep.sdk.model.EntityId? = null,
    isDisturbCast: Boolean = false,
    // Cast via flashback — printed or granted (Snapcaster Mage, FlashbackGrants), so the spell has
    // flashback even when its printed keywords don't ("spells with flashback", Altar of the Lost).
    isFlashbackCast: Boolean = false,
    // The spell's actual colors — `ProjectedState.colorSetOf`, so an off-battlefield SetColors
    // (Mycosynth Lattice) decides "colorless spells only" mana, not the printed card.
    hasGrantedAbility: () -> Boolean = { false },
    colors: Set<com.wingedsheep.sdk.core.Color>,
    // The spell's actual subtypes — [spellSubtypesOf], so a cross-zone type grant (Conspiracy, Leyline
    // of Transformation) decides "creature spells of the chosen type only" mana, not the printed card.
    subtypes: Set<String>,
): SpellPaymentContext = SpellPaymentContext(
    isInstantOrSorcery = cardComponent.typeLine.isInstant || cardComponent.typeLine.isSorcery,
    isKicked = isKicked,
    isCreature = cardComponent.typeLine.isCreature,
    hasNoAbilities = !isFlashbackCast && cardComponent.baseKeywords.isEmpty() &&
        (cardComponent.oracleText.isBlank() || (cardComponent.oracleText.startsWith("(") &&
            !com.wingedsheep.engine.mechanics.AbilityPresence.printsAbility(cardComponent.oracleText))) &&
        !hasGrantedAbility(),
    isLegendary = cardComponent.typeLine.isLegendary,
    manaValue = cardComponent.manaCost.cmc,
    hasXInCost = cardComponent.manaCost.hasX,
    costSymbols = cardComponent.manaCost.symbols.toSet(),
    isColorless = colors.isEmpty(),
    colorCount = colors.size,
    colors = colors,
    subtypes = subtypes,
    isFromExile = isFromExile,
    spellCard = spellCard,
    isOwnCommander = isOwnCommander,
    isFromHand = isFromHand,
    isFromGraveyard = isFromGraveyard,
    isFromAnyGraveyard = isFromAnyGraveyard,
    notOwnedByCaster = caster != null && cardComponent.ownerId != null && cardComponent.ownerId != caster,
    isDisturbCast = isDisturbCast,
    cardTypes = cardComponent.typeLine.cardTypes,
    keywords = if (isFlashbackCast) cardComponent.baseKeywords + com.wingedsheep.sdk.core.Keyword.FLASHBACK
        else cardComponent.baseKeywords,
)
