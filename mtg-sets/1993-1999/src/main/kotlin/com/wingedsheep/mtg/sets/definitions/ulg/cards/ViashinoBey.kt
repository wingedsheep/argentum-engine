package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.JoinAttackOf
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ViashinoBey = card("Viashino Bey") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 4
    toughness = 3
    oracleText = "If this creature attacks, all creatures you control attack if able."

    staticAbility {
        ability = MustAttack(GroupFilter.AllCreaturesYouControl, joins = JoinAttackOf.Source)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Bradley Williams"
        flavorText = "When the bey runs, match his stride.\n—Viashino saying"
        imageUri = "https://cards.scryfall.io/normal/front/2/6/26cc07c6-60c7-4abe-8197-7544887ec64d.jpg?1783946233"
        ruling("2004-10-04", "The ability is not a triggered ability. It is a constraint on declaring an attack.")
    }
}
