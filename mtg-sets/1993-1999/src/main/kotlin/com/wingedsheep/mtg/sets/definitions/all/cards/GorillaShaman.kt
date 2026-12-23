package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GorillaShaman = card("Gorilla Shaman") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Ape Shaman"
    power = 1
    toughness = 1
    oracleText = "{X}{X}{1}: Destroy target noncreature artifact with mana value X."

    activatedAbility {
        cost = Costs.Mana("{X}{X}{1}")
        val t = target(TargetFilter(GameObjectFilter.Artifact.notCreature().manaValueEqualsX()))
        effect = Effects.Destroy(t)
        description = "{X}{X}{1}: Destroy target noncreature artifact with mana value X."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "72a"
        artist = "Anthony S. Waters"
        flavorText = "\"Frankly, destruction is best left to professionals.\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bf8b213e-31ca-4eb5-bf0b-515a0ad4fd31.jpg?1783947178"
        ruling("2008-10-01", "A tip on how this math works: The cost to destroy a noncreature artifact with mana value 0 is {0} + {0} + {1} = {1}. The cost to destroy a noncreature artifact with mana value 1 is {1} + {1} + {1} = {3}. The cost to destroy a noncreature artifact with mana value 2 is {2} + {2} + {1} = {5}. And so on.")
    }
}
