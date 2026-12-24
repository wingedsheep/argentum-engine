package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.CostReductionSource
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeywordToOwnSpells
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget

val HenzieToolboxTorre = card("Henzie \"Toolbox\" Torre") {
    manaCost = "{B}{R}{G}"
    colorIdentity = "BRG"
    typeLine = "Legendary Creature — Devil Rogue"
    power = 3
    toughness = 3
    oracleText = "Each creature spell you cast with mana value 4 or greater has blitz. The blitz cost is equal to " +
        "its mana cost. (You may choose to cast that spell for its blitz cost. If you do, it gains haste " +
        "and \"When this creature dies, draw a card.\" Sacrifice it at the beginning of the next end step.)\n" +
        "Blitz costs you pay cost {1} less for each time you've cast your commander from the command zone " +
        "this game."

    staticAbility {
        ability = GrantKeywordToOwnSpells(Keyword.BLITZ, GameObjectFilter.Creature.manaValueAtLeast(4))
    }

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Creature),
            modification = CostModification.ReduceGenericBy(CostReductionSource.Dynamic(DynamicAmounts.commanderCastCount())),
            castUsing = Keyword.BLITZ
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2"
        artist = "Johannes Voss"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee228dcc-3170-4c24-80bc-28bcee07cb43.jpg?1783923381"
        ruling("2022-04-29", "If you choose to pay the blitz cost rather than the mana cost, you're still casting the spell. It goes on the stack and can be responded to and countered. You can cast a creature spell for its blitz cost only if you could cast that creature spell. Most of the time, this means during your main phase when the stack is empty.")
        ruling("2022-04-29", "You don't have to attack with the creature with blitz unless another ability says you do.")
        ruling("2022-04-29", "If a creature enters the battlefield as a copy of or becomes a copy of a creature whose blitz cost was paid, the copy won't have haste, won't be sacrificed, and its controller won't draw a card when it dies.")
        ruling("2022-04-29", "If the back face of a modal double-faced card is a creature with mana value 4 or greater, you may cast it using the blitz ability granted by Henzie.")
        ruling("2022-04-29", "If you pay the blitz cost to cast a creature spell, that permanent will be sacrificed only if it's still on the battlefield when that triggered ability resolves. If it dies or goes to another zone before then, it will stay where it is.")
        ruling("2022-04-29", "The triggered ability that lets its controller draw a card triggers when it dies for any reason, not just when you sacrifice it during the end step.")
    }
}
