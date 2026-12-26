package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SneakyHomunculus = card("Sneaky Homunculus") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Homunculus Illusion"
    power = 1
    toughness = 1
    oracleText = "This creature can't block or be blocked by creatures with power 2 or greater."

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.powerAtMost(1))
    }

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtLeast(2))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "44"
        artist = "Scott M. Fischer"
        flavorText = "Keep watch only for the giants and you'll be eaten by the ants."
        imageUri = "https://cards.scryfall.io/normal/front/e/1/e1b2dadb-4ce3-4f7e-9ca7-79757543f04d.jpg?1783945833"
    }
}
