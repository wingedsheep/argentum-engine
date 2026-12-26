package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Nostalgic Dreams — Torment #135
 * {G}{G} · Sorcery
 *
 * As an additional cost to cast this spell, discard X cards.
 * Return X target cards from your graveyard to your hand. Exile Nostalgic Dreams.
 *
 * Exactly X targets. They are chosen (CR 601.2c) before the cost is paid (CR 601.2h), so the cards
 * discarded to cast it can't be among them. With every target illegal the spell doesn't resolve and
 * goes to the graveyard, not to exile (CR 608.2b); with X = 0 it resolves and exiles itself.
 */
val NostalgicDreams = card("Nostalgic Dreams") {
    manaCost = "{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "As an additional cost to cast this spell, discard X cards.\n" +
        "Return X target cards from your graveyard to your hand. Exile Nostalgic Dreams."

    additionalCost(Costs.additional.DiscardVariableCards())

    spell {
        selfExile()
        targets(
            TargetFilter(GameObjectFilter.Any.ownedByYou(), zone = Zone.GRAVEYARD),
            exactly = DynamicAmounts.xValue(),
        )
        effect = Effects.Pipeline { toHand(gather(CardSource.ChosenTargets)) }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "135"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/7/0/70f1e794-a32e-4f91-acbb-7e60dad4cf53.jpg?1783945140"
    }
}
