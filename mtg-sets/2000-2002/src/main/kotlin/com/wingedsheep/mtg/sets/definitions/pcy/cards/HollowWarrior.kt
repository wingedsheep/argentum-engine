package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.GameObjectFilter

val HollowWarrior = card("Hollow Warrior") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem Warrior"
    power = 4
    toughness = 4
    oracleText = "This creature can't attack or block unless you tap an untapped creature you control not declared " +
        "as an attacking or blocking creature this combat. (This cost is paid as attackers or blockers are " +
        "declared.)"

    staticAbility {
        ability = CantAttackOrBlockUnlessPay(DynamicAmounts.fixed(1), tapUndeclared = GameObjectFilter.Creature)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "138"
        artist = "Adam Rex"
        flavorText = "Though it moves like a living thing, anyone can tell it lacks a soul—not to mention mercy."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/163add05-9ee9-4a8f-8838-3c4143ddc2f5.jpg?1783945767"
        ruling("2004-10-04", "This card can’t tap itself to allow itself to attack or block. You have to tap a different creature which is not being declared as an attacker or blocker.")
    }
}
