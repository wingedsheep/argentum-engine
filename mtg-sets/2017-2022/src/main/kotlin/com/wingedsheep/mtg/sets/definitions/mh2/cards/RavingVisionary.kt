package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val RavingVisionary = card("Raving Visionary") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Merfolk Wizard"
    power = 1
    toughness = 1
    oracleText = "{U}, {T}: Draw a card, then discard a card.\n" +
        "Delirium — {2}{U}, {T}: Draw a card. Activate only if there are four or more card types among cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        effect = Effects.DrawCards(1) then Patterns.Hand.discardCards(1)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{U}"), Costs.Tap)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.Delirium()))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "56"
        artist = "Eric Deschamps"
        flavorText = "\"Fear not, child. Open your eyes and witness Keranos's truth!\""
        imageUri = "https://cards.scryfall.io/normal/front/3/4/347cee3a-6e0e-43c2-85e5-531b19297c3d.jpg?1783926875"
    }
}
