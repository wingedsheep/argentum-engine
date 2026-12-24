package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val Kindle = card("Kindle") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Kindle deals X damage to any target, where X is 2 plus the number of cards named Kindle in all " +
        "graveyards."

    spell {
        val t = target(Targets.Any)
        effect = Effects.DealDamage(
            DynamicAmounts.fixed(2) + DynamicAmounts.count(Player.Each, Zone.GRAVEYARD, GameObjectFilter.Any.named("Kindle")),
            t
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "184"
        artist = "Donato Giancola"
        flavorText = "Hope of deliverance is scorched by the fire of futility."
        imageUri = "https://cards.scryfall.io/normal/front/9/3/930745eb-b038-4b55-97f3-bf8d99b54d32.jpg?1783946627"
        ruling("2018-03-16", "Because Kindle is still on the stack as you perform its instructions, it isn't in your graveyard and won't add to the amount of damage dealt.")
    }
}
