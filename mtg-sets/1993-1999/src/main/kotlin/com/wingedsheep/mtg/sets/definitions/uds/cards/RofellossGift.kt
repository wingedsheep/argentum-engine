package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val RofellossGift = card("Rofellos's Gift") {
    manaCost = "{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Reveal any number of green cards in your hand. Return an enchantment card from your graveyard to " +
        "your hand for each card revealed this way."

    spell {
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.You, GameObjectFilter.Any.withColor(Color.GREEN))
            val shown = chooseAnyNumber(from = hand, prompt = "Reveal any number of green cards from your hand")
            reveal(shown)
            val enchantments = gather(Zone.GRAVEYARD, Player.You, GameObjectFilter.Enchantment)
            val chosen = chooseExactly(shown.count, from = enchantments, prompt = "Return enchantments to your hand")
            toHand(chosen)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "119"
        artist = "Pete Venters"
        flavorText = "\"Rise, elf. We are both of Gaea, and thus we are equal.\"\n—Multani, to Rofellos"
        imageUri = "https://cards.scryfall.io/normal/front/a/4/a41347ba-b2e3-4d7e-8018-e6fd30243559.jpg?1783946059"
        ruling("2004-10-04", "You reveal and you choose cards during the resolution.")
    }
}
