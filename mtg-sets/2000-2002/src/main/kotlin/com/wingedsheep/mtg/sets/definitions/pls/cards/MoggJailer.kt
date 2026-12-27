package com.wingedsheep.mtg.sets.definitions.pls.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

val MoggJailer = card("Mogg Jailer") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "This creature can't attack if defending player controls an untapped creature with power 2 or less."

    staticAbility {
        ability = CantAttackUnless(
            Exists(
                Player.DefendingPlayer, Zone.BATTLEFIELD,
                GameObjectFilter.Creature.untapped().powerAtMost(2),
                negate = true
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "68"
        artist = "Mark Romanoski"
        flavorText = "Hey, wake up!\n—Mogg secret password"
        imageUri = "https://cards.scryfall.io/normal/front/5/2/52513235-0e6c-40ea-8ead-a050e6da676e.jpg?1783945616"
    }
}
