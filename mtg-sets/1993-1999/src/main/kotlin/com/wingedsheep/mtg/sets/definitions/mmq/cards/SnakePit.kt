package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SnakePit = card("Snake Pit") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever an opponent casts a blue or black spell, you may create a 1/1 green Snake creature token."

    triggeredAbility {
        trigger = Triggers.anOpponent.casts(GameObjectFilter.Any.withColor(Color.BLUE) or GameObjectFilter.Any.withColor(Color.BLACK))
        effect = Effects.May(Effects.CreateToken(
            count = 1, power = 1, toughness = 1,
            colors = setOf(Color.GREEN), creatureTypes = setOf("Snake")
        ))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "271"
        artist = "Carl Critchlow"
        flavorText = "If the ground is smooth, the way will be rough.\n—Deepwood saying"
        imageUri = "https://cards.scryfall.io/normal/front/0/5/059a70a5-d4fb-445e-af98-e81821df2c59.jpg?1783945920"
    }
}
