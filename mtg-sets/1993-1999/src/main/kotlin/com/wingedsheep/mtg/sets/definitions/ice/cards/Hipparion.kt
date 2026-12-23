package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackOrBlockUnlessPay
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Hipparion = card("Hipparion") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Horse"
    power = 1
    toughness = 3
    oracleText = "This creature can't block creatures with power 3 or greater unless you pay {1}."

    staticAbility {
        ability = CantAttackOrBlockUnlessPay(
            amount = DynamicAmounts.fixed(1),
            appliesToAttacking = false,
            blockedAttackers = GameObjectFilter.Creature.powerAtLeast(3)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Dameon Willich"
        flavorText = "\"Someone once said that Hipparions are to Warriors what Aesthir are to Skyknights. Don't believe it.\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/5/9/5969875a-f647-4daf-b76c-d1514d45c312.jpg?1783947524"
    }
}
