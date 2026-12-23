package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ElvishHealer = card("Elvish Healer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Elf Cleric"
    power = 1
    toughness = 2
    oracleText = "{T}: Prevent the next 1 damage that would be dealt to any target this turn. If it's a green " +
        "creature, prevent the next 2 damage instead."

    activatedAbility {
        cost = Costs.Tap
        val recipient = target(Targets.Any)
        effect = Effects.If(
            condition = Conditions.EntityMatches(recipient, GameObjectFilter.Creature.withColor(Color.GREEN)),
            then = Effects.PreventNextDamage(2, recipient),
            otherwise = Effects.PreventNextDamage(1, recipient)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "22"
        artist = "Rick Emond"
        flavorText = "\"The Kjeldorans keep the Orcs at bay and we train their healers. Most human bargains aren't as fair.\"\n—Laina of the Elvish Council"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00bd8485-d63a-4077-a3d1-4d0f2f4d8035.jpg?1783947526"
        ruling("2004-10-04", "It checks the color of the creature on resolution of the ability.")
    }
}
