package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Insight = card("Insight") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a green spell, you draw a card."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Any.withColor(Color.GREEN))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Ron Chironna"
        flavorText = "\"We can fight with you or against you. After my day, I'd prefer the former.\"\n—Gerrard of the *Weatherlight*"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1dfd9cb9-51f6-4d09-b5c0-5b0ed9d16542.jpg?1783946655"
    }
}
