package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val AssembleTheEntmoot = card("Assemble the Entmoot") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Creatures you control have reach.\n" +
        "Sacrifice this enchantment: Create three tapped X/X green Treefolk creature tokens, where X is " +
        "the amount of life you gained this turn. Put a reach counter on each of them."

    staticAbility {
        ability = GrantKeyword(Keyword.REACH, GroupFilter.AllCreaturesYouControl)
    }

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Effects.CreateToken(
            power = 0, toughness = 0, count = 3,
            creatureTypes = setOf("Treefolk"),
            colors = setOf(Color.GREEN),
            dynamicPower = DynamicAmounts.lifeGainedThisTurn(), dynamicToughness = DynamicAmounts.lifeGainedThisTurn(),
            tapped = true, initialCounters = mapOf(CounterType.REACH to 1),
            imageUri = "https://cards.scryfall.io/normal/front/b/f/bf661b43-53eb-4e51-8152-420f6d8c925f.jpg?1783916059"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Alex Brock"
        flavorText = "\"Boom, boom, rumboom, boorar, boom boom, dahrar boom boom, dahrar boom...\""
        imageUri = "https://cards.scryfall.io/normal/front/4/0/409c226b-ef01-4ccd-b23e-d94bdc1e4aa5.jpg?1783916025"
        ruling("2023-06-16", "Assemble the Entmoot's activated ability counts the total amount of life you gained without taking into account any life you lost during that turn. For example, if you gained 3 life and lost 3 life earlier in the turn, you'll create three tapped 3/3 green Treefolk creature tokens, then put a reach counter on each of them.")
    }
}
