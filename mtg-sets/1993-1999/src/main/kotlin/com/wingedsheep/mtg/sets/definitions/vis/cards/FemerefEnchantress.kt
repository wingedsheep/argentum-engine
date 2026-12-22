package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val FemerefEnchantress = card("Femeref Enchantress") {
    manaCost = "{G}{W}"
    colorIdentity = "WG"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 2
    oracleText = "Whenever an enchantment is put into a graveyard from the battlefield, draw a card."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Enchantment).dies()
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "129"
        artist = "D. Alexander Gregory"
        flavorText = "\"Then she spread a fine dust over the land, like a butterfly shaking its wing.\"\n—\"The Enchantress,\" Femeref tale"
        imageUri = "https://cards.scryfall.io/normal/front/2/0/20ba72c7-7957-4d02-b41e-c0132fe1f2e6.jpg?1783946978"
        ruling("2005-08-01", "If it goes to the graveyard, its ability will not trigger because of any Auras on herself unless those Auras are being destroyed by the same effect that is destroying the Enchantress. This is because those Auras are not put into the graveyard until after she is in the graveyard.")
    }
}
