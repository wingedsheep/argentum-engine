package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.SearchDestination

val CaptainAmericaLiberator = card("Captain America, Liberator") {
    manaCost = "{3}{W}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Soldier Hero"
    power = 5
    toughness = 5
    oracleText = "When Captain America enters, you may search your library for an Equipment card with mana value 3 " +
        "or less, put it onto the battlefield, then shuffle.\n" +
        "Whenever Captain America attacks, for each Equipment attached to him, create a 1/1 white Soldier " +
        "creature token."

    triggeredAbility {
        trigger = Triggers.self.enters()
        optional = true
        effect = Patterns.Library.searchLibrary(
            filter = GameObjectFilter.Any.withSubtype("Equipment").manaValueAtMost(3),
            count = 1, destination = SearchDestination.BATTLEFIELD
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.equipmentAttachedToSelf(),
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/7/0/70205fb6-7722-4974-a8c6-8909dbb1c96d.jpg?1783902798"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "587"
        artist = "E. M. Gist"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfa75d51-307f-45da-8fac-81bb32830ee9.jpg?1783903085"
    }
}
