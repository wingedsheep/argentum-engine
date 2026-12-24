package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val WKabiShieldOfTheNation = card("W'Kabi, Shield of the Nation") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 2
    toughness = 3
    oracleText = "Vigilance\n" +
        "Whenever you attack with your commander, if you control an artifact with mana value 4 or greater, " +
        "create a 4/4 green Rhino creature token with trample."

    keywords(Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.you.attacks(GameObjectFilter.Creature.commander().ownedByYou())
        interveningIf = Conditions.YouControl(GameObjectFilter.Artifact.manaValueAtLeast(4))
        effect = Effects.CreateToken(
            power = 4, toughness = 4, count = 1,
            creatureTypes = setOf("Rhino"),
            colors = setOf(Color.GREEN),
            keywords = setOf(Keyword.TRAMPLE),
            imageUri = "https://cards.scryfall.io/normal/front/d/3/d3f65365-03a7-48a4-9e9e-018330966124.jpg?1783902806"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Ovidio Cartagena"
        flavorText = "\"Direct me to that which you wish stomped flat. It shall be done.\""
        imageUri = "https://cards.scryfall.io/normal/front/9/f/9fb292a4-cf71-4aeb-b92e-eab2e3177653.jpg?1783903276"
    }
}
