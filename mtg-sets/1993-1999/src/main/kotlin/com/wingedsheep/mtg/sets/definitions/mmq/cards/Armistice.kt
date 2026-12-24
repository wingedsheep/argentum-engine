package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val Armistice = card("Armistice") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "{3}{W}{W}: You draw a card and target opponent gains 3 life."

    activatedAbility {
        cost = Costs.Mana("{3}{W}{W}")
        val t = target(Targets.Opponent)
        effect = Effects.DrawCards(1) then Effects.GainLife(3, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Dan Frazier"
        flavorText = "We all must profit for peace to last.\n—Mercadian saying"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eb4402a-f263-4f82-b4c0-cf0aa58dc946.jpg?1783945985"
    }
}
