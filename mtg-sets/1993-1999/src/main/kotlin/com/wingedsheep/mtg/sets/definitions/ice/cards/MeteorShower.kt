package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.plus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.AnyTarget

val MeteorShower = card("Meteor Shower") {
    manaCost = "{X}{X}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Meteor Shower deals X plus 1 damage divided as you choose among any number of targets."

    spell {
        val damage = DynamicAmounts.xValue() + 1
        targets(AnyTarget(unlimited = true, minCount = 0, dynamicMaxCount = damage))
        effect = Effects.DividedDamage(dynamicTotal = damage, minTargets = 0)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "202"
        artist = "Rick Emond"
        flavorText = "\"Eenie, meenie, minie, moe . . . oh, why not all of them?\"\n—Jaya Ballard, Task Mage"
        imageUri = "https://cards.scryfall.io/normal/front/5/0/50b4851e-677b-468e-9baa-e47a3b4b8339.jpg?1783947486"
        ruling("2008-10-01", "A tip on how this math works: To deal a total of 1 damage, X is 0. The cost is {0} + {0} + {R} = {R}. To deal a total of 2 damage, X is 1. The cost is {1} + {1} + {R} = {2}{R}. To deal a total of 3 damage, X is 2. The cost is {2} + {2} + {R} = {4}{R}. And so on.")
        ruling("2008-10-01", "You divide the damage as you cast Meteor Shower, not as it resolves. Each target must be assigned at least 1 damage.")
        ruling("2004-10-04", "You can’t choose to do fractional damage to a target.")
    }
}
