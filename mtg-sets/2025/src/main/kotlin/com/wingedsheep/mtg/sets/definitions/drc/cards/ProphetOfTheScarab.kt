package com.wingedsheep.mtg.sets.definitions.drc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

val ProphetOfTheScarab = card("Prophet of the Scarab") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Zombie Wizard"
    power = 3
    toughness = 4
    oracleText = "Vigilance\n" +
        "When this creature enters, draw cards equal to the number of Zombies you control or the number of " +
        "Zombie cards in your graveyard, whichever is greater."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        val zombies = GameObjectFilter.Any.withSubtype("Zombie")
        effect = Effects.DrawCards(
            DynamicAmounts.max(
                DynamicAmounts.battlefield(Player.You, zombies).count(),
                DynamicAmounts.zone(Player.You, Zone.GRAVEYARD, zombies).count()
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "9"
        artist = "Cristi Balanescu"
        flavorText = "\"Heed the Scarab's call, or be crushed upon their return!\""
        imageUri = "https://cards.scryfall.io/normal/front/0/2/0208b947-78d9-45bd-855f-846d9a7c547d.jpg?1783907751"
    }
}
