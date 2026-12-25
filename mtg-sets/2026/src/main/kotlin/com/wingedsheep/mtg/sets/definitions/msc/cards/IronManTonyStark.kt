package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val IronManTonyStark = card("Iron Man, Tony Stark") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Artifact Creature — Human Hero"
    power = 3
    toughness = 3
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Attacking creatures you control get +1/+0.\n" +
        "Whenever you cast a red spell, create a 2/1 colorless Robot Hero artifact creature token with " +
        "flying."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = ModifyStats(1, 0, GroupFilter(GameObjectFilter.Creature.youControl().attacking()))
    }

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.RED))
        effect = Effects.CreateToken(
            power = 2, toughness = 1, count = 1,
            creatureTypes = setOf("Robot", "Hero"),
            keywords = setOf(Keyword.FLYING),
            artifactToken = true,
            imageUri = "https://cards.scryfall.io/normal/front/9/5/952d0fa0-86fe-4ddc-84e8-48dc96f9dcda.jpg?1788866307"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "851"
        artist = "David Szabo"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec18d8cd-67ed-4338-8ae7-69628469cd43.jpg?1783902992"
    }
}
