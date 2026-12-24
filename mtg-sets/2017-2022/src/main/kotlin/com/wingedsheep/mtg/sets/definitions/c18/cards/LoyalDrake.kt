package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LoyalDrake = card("Loyal Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "Lieutenant — At the beginning of combat on your turn, if you control your commander, draw a card."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        interveningIf = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "10"
        artist = "Bayard Wu"
        flavorText = "\"Doves and pigeons are too subtle. When I send a message, I want it to have some teeth.\"\n—Aeschel, royal diplomat"
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1c719b37-6508-45bc-8cda-36aa85561e3b.jpg?1783934342"
        ruling("2018-07-13", "If you have multiple commanders, you need to control only one for the lieutenant effect to happen.")
        ruling("2018-07-13", "The lieutenant effect happens only once each combat, even if you somehow control multiple commanders (perhaps because you have two commanders with a partner ability from the Battlebond™ set).")
        ruling("2018-07-13", "If you don’t control your commander as the lieutenant ability resolves, you won’t get its effect.")
    }
}
