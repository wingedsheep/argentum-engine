package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val SeedTheLand = card("Seed the Land") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a land enters, its controller creates a 1/1 green Snake creature token."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Land).enters()
        effect = Effects.ForEachPlayer(
            Player.ControllerOfTriggeringEntity,
            Effects.CreateToken(
                power = 1,
                toughness = 1,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Snake"),
                imageUri = "https://cards.scryfall.io/normal/front/6/a/6aaa8539-8d21-4da1-8410-d4354078390f.jpg?1783936409"
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "146"
        artist = "Anthony S. Waters"
        flavorText = "With a sadness and a sense of hope, Senka left the colony of her birth and, with her attendants, set out to serve as broodmistress, founder of a new colony."
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec1b0a4e-e52e-4d4e-9b12-24676d8571b1.jpg?1783944134"
    }
}
