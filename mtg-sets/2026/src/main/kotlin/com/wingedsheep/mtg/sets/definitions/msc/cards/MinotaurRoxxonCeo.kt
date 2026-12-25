package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val MinotaurRoxxonCeo = card("Minotaur, Roxxon CEO") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Minotaur Villain"
    power = 4
    toughness = 4
    oracleText = "Whenever Minotaur, Roxxon CEO or another nontoken creature dies, you create a 2/1 black Villain " +
        "creature token with menace. (It can't be blocked except by two or more creatures.)"

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.dies(), Triggers.another(GameObjectFilter.Creature.nontoken()).dies())
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Villain"),
            colors = setOf(Color.BLACK),
            keywords = setOf(Keyword.MENACE),
            imageUri = "https://cards.scryfall.io/normal/front/c/d/cd76092f-0f5e-4890-996c-33f4f47c659c.jpg?1783902796"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "539"
        artist = "David Palumbo"
        flavorText = "\"When I became CEO, Roxxon was stepping up their renewable energy program. I took us in the opposite direction. Weaponry.\""
        imageUri = "https://cards.scryfall.io/normal/front/7/a/7a40c996-7b64-4d56-a21f-b68ac64c1e99.jpg?1783903103"
    }
}
