package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val Chainflinger = card("Chainflinger") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Beast"
    power = 2
    toughness = 2
    oracleText = "{1}{R}, {T}: This creature deals 1 damage to any target.\n" +
        "Threshold — {2}{R}, {T}: This creature deals 2 damage to any target. Activate only if there are " +
        "seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{R}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}{R}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(2, t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "181"
        artist = "Scott M. Fischer"
        imageUri = "https://cards.scryfall.io/normal/front/6/7/670a5bba-a10f-41f6-88cd-cef1dfe4bfa9.jpg?1783945234"
    }
}
