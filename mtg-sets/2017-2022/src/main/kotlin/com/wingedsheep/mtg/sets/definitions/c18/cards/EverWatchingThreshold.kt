package com.wingedsheep.mtg.sets.definitions.c18.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AttackedDefenders

val EverWatchingThreshold = card("Ever-Watching Threshold") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent attacks, if they attacked you and/or a planeswalker you control, draw a card."

    triggeredAbility {
        trigger = Triggers.you.isAttacked(defenders = AttackedDefenders.YOU_AND_PLANESWALKERS_YOU_CONTROL)
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Ravenna Tran"
        flavorText = "\"You think they know we're here?\"\n—Orlo, goblin raider"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b711a0aa-90e5-4f16-9dc3-9cc331fc3101.jpg?1783934344"
        ruling("2018-07-13", "You’ll draw only one card for each opponent attacking you or your planeswalkers, no matter how many creatures they’re attacking with. If multiple opponents are attacking you or your planeswalkers at once, you’ll draw one card for each of those opponents.")
    }
}
