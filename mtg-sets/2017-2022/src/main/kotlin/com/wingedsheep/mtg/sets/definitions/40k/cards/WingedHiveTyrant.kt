package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val WingedHiveTyrant = card("Winged Hive Tyrant") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Creature — Tyranid"
    power = 4
    toughness = 4
    oracleText = "Flying, haste\n" +
        "The Will of the Hive Mind — Other creatures you control with counters on them have flying and haste."

    keywords(Keyword.FLYING, Keyword.HASTE)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter(), excludeSelf = true))
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter(GameObjectFilter.Creature.youControl().withAnyCounter(), excludeSelf = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "148★"
        artist = "Antonio José Manzanedo"
        flavorText = "A hive tyrant's synaptic link is the primary conduit through which the Hive Mind enforces its dominance over a hive fleet's lesser creatures."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2f21f7d3-377e-4436-885b-682ee42e362f.jpg?1783920828"
    }
}
