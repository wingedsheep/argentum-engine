package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val LivingWish = card("Living Wish") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "You may reveal a creature or land card you own from outside the game and put it into your hand. Exile Living Wish."

    spell {
        selfExile()
        effect = Patterns.Sideboard.wish(GameObjectFilter.CreatureOrLand)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "124"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/2478a8d2-ca44-4c42-8d75-dd9cb1b59f61.jpg"
        ruling("2009-10-01", "In sanctioned play, you can choose only from your sideboard. Exiled cards are still in the game.")
    }
}
