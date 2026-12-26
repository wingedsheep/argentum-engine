package com.wingedsheep.mtg.sets.definitions.apc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CetaSanctuary = card("Ceta Sanctuary") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your upkeep, if you control a red or green permanent, draw a card, then " +
        "discard a card. If you control a red permanent and a green permanent, instead draw two cards, " +
        "then discard a card."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val first = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.RED))
        val second = Conditions.YouControl(GameObjectFilter.Permanent.withColor(Color.GREEN))
        interveningIf = Conditions.Any(first, second)
        effect = Effects.If(Conditions.All(first, second),
            Effects.DrawCards(2) then Effects.Discard(1),
            Effects.DrawCards(1) then Effects.Discard(1)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "20"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/3/2/32cec6f3-295a-45e3-8466-e35fb043a596.jpg?1783945354"
        ruling("2004-10-04", "The ability has you draw one or two cards, but never three.")
    }
}
