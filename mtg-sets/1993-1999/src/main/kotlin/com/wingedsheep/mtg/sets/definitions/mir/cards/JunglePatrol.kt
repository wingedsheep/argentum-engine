package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val JunglePatrol = card("Jungle Patrol") {
    manaCost = "{3}{G}"
    colorIdentity = "RG"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 2
    oracleText = "{1}{G}, {T}: Create a 0/1 green Wall creature token with defender named Wood.\n" +
        "Sacrifice a token named Wood: Add {R}."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{G}"), Costs.Tap)
        effect = Effects.CreateToken(
            power = 0,
            toughness = 1,
            colors = setOf(Color.GREEN),
            creatureTypes = setOf("Wall"),
            keywords = setOf(Keyword.DEFENDER),
            name = "Wood"
        )
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.token().named("Wood"))
        effect = Effects.AddMana(Color.RED)
        manaAbility = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "223"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91c343b8-bbfd-4bc5-b80a-4bc4565cdd40.jpg?1783947064"
    }
}
