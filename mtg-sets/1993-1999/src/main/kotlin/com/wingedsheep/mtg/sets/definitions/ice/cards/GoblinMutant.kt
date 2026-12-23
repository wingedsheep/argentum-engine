package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanOnlyBlockCreaturesWith
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

val GoblinMutant = card("Goblin Mutant") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Mutant"
    power = 5
    toughness = 3
    oracleText = "Trample\n" +
        "This creature can't attack if defending player controls an untapped creature with power 3 or " +
        "greater.\n" +
        "This creature can't block creatures with power 3 or greater."

    keywords(Keyword.TRAMPLE)

    staticAbility {
        ability = CantAttackUnless(
            Exists(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Creature.untapped().powerAtLeast(3), negate = true)
        )
    }

    staticAbility {
        ability = CanOnlyBlockCreaturesWith(GameObjectFilter.Creature.powerAtMost(2))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "188"
        artist = "Daniel Gelon"
        flavorText = "If only it had three brains, too."
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6db54f95-6652-45a3-b960-c2fc118beca1.jpg?1783947490"
    }
}
