package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnlessCoAttacker
import com.wingedsheep.sdk.scripting.CantBlockUnlessCoBlocker
import com.wingedsheep.sdk.scripting.GameObjectFilter

val OrcishConscripts = card("Orcish Conscripts") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Orc"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack unless at least two other creatures attack.\n" +
        "This creature can't block unless at least two other creatures block."

    staticAbility {
        ability = CantAttackUnlessCoAttacker(GameObjectFilter.Creature, minimum = 2)
    }

    staticAbility {
        ability = CantBlockUnlessCoBlocker(GameObjectFilter.Creature, minimum = 2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "206"
        artist = "Douglas Shuler"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e71394f8-3038-4cad-adea-a704f004777f.jpg?1783947485"
    }
}
