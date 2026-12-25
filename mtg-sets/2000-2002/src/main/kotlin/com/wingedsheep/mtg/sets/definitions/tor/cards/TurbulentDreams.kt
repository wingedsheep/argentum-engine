package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Turbulent Dreams — Torment #49
 * {U}{U} · Sorcery
 *
 * As an additional cost to cast this spell, discard X cards.
 * Return X target nonland permanents to their owners' hands.
 *
 * X is announced with the spell (CR 601.2b) and sizes the targets before the discard is paid. The
 * permanents leave together, each to its owner's hand.
 */
val TurbulentDreams = card("Turbulent Dreams") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Return X target nonland permanents to their owners' hands."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        targets(TargetFilter.NonlandPermanent, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "49"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/d/8/d879226b-8ee3-4a48-b03a-d183594dc586.jpg?1783945160"
    }
}
