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

val BrandedBrawlers = card("Branded Brawlers") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Soldier"
    power = 2
    toughness = 2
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
        rarity = Rarity.COMMON
        collectorNumber = "84"
        artist = "Scott M. Fischer"
        flavorText = "\"The sword or the lash. Choose.\"\n—Akul, Keldon whip sergeant"
        imageUri = "https://cards.scryfall.io/normal/front/9/0/90a48065-fbf1-4f2a-993e-7061057a4c45.jpg?1783945780"
    }
}
