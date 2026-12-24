package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivatedAbilityReach
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReduceActivatedAbilityCost
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val ConvergenceOfDominion = card("Convergence of Dominion") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "Dynastic Command Node — As long as you control your commander, activated abilities of cards in " +
        "your graveyard cost {2} less to activate. This effect can't reduce the mana in that ability's " +
        "activation cost to less than one mana.\n" +
        "Translocation Protocols — {3}, {T}: Mill three cards."

    staticAbility {
        ability = ReduceActivatedAbilityCost(
            filter = GroupFilter(GameObjectFilter.Any.ownedByYou().currentlyIn(Zone.GRAVEYARD)),
            amount = DynamicAmounts.fixed(2), manaFloor = 1, reach = ActivatedAbilityReach.ACTIVATED_BY_YOU
        )
        condition = Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou())
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}"), Costs.Tap)
        effect = Patterns.Library.mill(3)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "David Álvarez"
        imageUri = "https://cards.scryfall.io/normal/front/e/0/e03d8676-f693-4155-b75f-dcbe2890ccb0.jpg?1783920823"
        ruling("2022-10-07", "Convergence of Dominion doesn't allow you to activate abilities of cards in graveyards unless you could already activate those abilities.")
    }
}
