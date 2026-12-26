package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Restless Dreams — Torment #79
 * {B} · Sorcery
 *
 * As an additional cost to cast this spell, discard X cards.
 * Return X target creature cards from your graveyard to your hand.
 *
 * Targets are chosen (CR 601.2c) before the discard is paid (CR 601.2h), so the discarded cards can't
 * be among them. The cards return together.
 */
val RestlessDreams = card("Restless Dreams") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Return X target creature cards from your graveyard to your hand."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        targets(TargetFilter.CreatureInYourGraveyard, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "79"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63795680-5310-4c99-92c1-70e453391de9.jpg?1783945153"
    }
}
