package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Vengeful Dreams — Torment #21
 * {W}{W} · Instant
 *
 * As an additional cost to cast this spell, discard X cards.
 * Exile X target attacking creatures.
 *
 * X is announced with the spell (CR 601.2b) and sizes the targets before the discard is paid. The
 * creatures are exiled together, not one by one, so their leaves-the-battlefield abilities see each
 * other go (CR 603.10a).
 */
val VengefulDreams = card("Vengeful Dreams") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Exile X target attacking creatures."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        targets(TargetFilter.AttackingCreature, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline { exile(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "21"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48bfe8b2-cc98-4430-b576-085163bdf0b6.jpg?1783945165"
    }
}
