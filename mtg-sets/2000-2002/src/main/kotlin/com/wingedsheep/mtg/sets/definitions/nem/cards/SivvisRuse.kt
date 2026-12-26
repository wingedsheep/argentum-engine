package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost

val SivvisRuse = card("Sivvi's Ruse") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "If an opponent controls a Mountain and you control a Plains, you may cast this spell without " +
        "paying its mana cost.\n" +
        "Prevent all damage that would be dealt this turn to creatures you control."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.ZERO,
        condition = Conditions.All(
            Conditions.OpponentControls(GameObjectFilter.Land.withSubtype("Mountain")),
            Conditions.YouControl(GameObjectFilter.Land.withSubtype("Plains"))
        )
    )

    spell {
        effect = Effects.PreventDamage(toGroup = GameObjectFilter.Creature.youControl())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "21"
        artist = "Kev Walker"
        imageUri = "https://cards.scryfall.io/normal/front/1/3/132112a0-0fb0-4a80-927d-39d34cf10159.jpg?1783945839"
    }
}
