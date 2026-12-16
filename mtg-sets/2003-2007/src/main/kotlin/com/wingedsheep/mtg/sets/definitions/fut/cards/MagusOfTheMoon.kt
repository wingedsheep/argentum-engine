package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SetLandTypesForGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Magus of the Moon — Future Sight #101 (canonical printing)
 * {2}{R} · Creature — Human Wizard · 2/2
 *
 * Nonbasic lands are Mountains.
 *
 * Blood Moon on a body: the same [SetLandTypesForGroup] over nonbasic lands.
 */
val MagusOfTheMoon = card("Magus of the Moon") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Wizard"
    oracleText = "Nonbasic lands are Mountains."
    power = 2
    toughness = 2

    staticAbility {
        ability = SetLandTypesForGroup(
            filter = GroupFilter(GameObjectFilter.NonbasicLand),
            landTypes = setOf("Mountain"),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Franz Vohwinkel"
        flavorText = "Tidal forces of the blood moon wrench and buckle the land, drawing monoliths of stone and soil toward the flaming orb."
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c06a4443-6851-4873-8fb8-2ef76c9d6d2c.jpg?1783943105"
        ruling("2021-03-19", "If a nonbasic land has an ability that triggers \"when\" it enters the battlefield, it will lose that ability before it can trigger.")
        ruling("2021-03-19", "If a nonbasic land has an ability that causes it to enter the battlefield tapped, it will lose that ability before it can apply. The same is also true of any other abilities that modify how a land enters the battlefield or apply \"as\" a land enters the battlefield, such as that of Vesuva or Cavern of Souls.")
        ruling("2021-03-19", "Nonbasic lands lose any other land types and abilities they had. They gain the land type Mountain and gain the ability \"{T}: Add {R}.\"")
        ruling("2021-03-19", "Magus of the Moon doesn't affect names or supertypes. It won't turn any land into a basic land or remove the legendary supertype from a legendary land, and the lands won't be named \"Mountain.\"")
        ruling("2021-03-19", "If Magus of the Moon loses its abilities, it continues to turn nonbasic lands into Mountains. This is because effects that change subtypes are applied before considering effects that remove abilities, regardless of the order in which those effects started.")
    }
}
