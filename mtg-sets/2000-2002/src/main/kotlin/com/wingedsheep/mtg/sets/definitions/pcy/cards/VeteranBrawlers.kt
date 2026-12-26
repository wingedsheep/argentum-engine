package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackUnless
import com.wingedsheep.sdk.scripting.CantBlockUnless
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

val VeteranBrawlers = card("Veteran Brawlers") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 4
    toughness = 4
    oracleText = "This creature can't attack if defending player controls an untapped land.\n" +
        "This creature can't block if you control an untapped land."

    staticAbility {
        ability = CantAttackUnless(
            Exists(Player.DefendingPlayer, Zone.BATTLEFIELD, GameObjectFilter.Land.untapped(), negate = true)
        )
    }

    staticAbility {
        ability = CantBlockUnless(Conditions.YouControl(GameObjectFilter.Land.untapped(), negate = true))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "106"
        artist = "Paolo Parente"
        flavorText = "Death awaits them on both fronts."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee4d3acb-68be-409d-beb7-92a7cbc0402f.jpg?1783945774"
    }
}
