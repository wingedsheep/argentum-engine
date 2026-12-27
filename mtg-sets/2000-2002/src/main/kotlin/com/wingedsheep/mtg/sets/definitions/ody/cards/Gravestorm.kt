package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Gravestorm = card("Gravestorm") {
    manaCost = "{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, target opponent may exile a card from their graveyard. If that " +
        "player doesn't, you may draw a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.Opponent)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Exile(zone = Zone.GRAVEYARD),
            player = t,
            suffer = Effects.May(Effects.DrawCards(1))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "141"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/5/e/5e273b71-85ca-49d2-ba96-70cc0ae8d718.jpg?1783945245"
    }
}
