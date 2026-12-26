package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction

val HallowedHealer = card("Hallowed Healer") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "{T}: Prevent the next 2 damage that would be dealt to any target this turn.\n" +
        "Threshold — {T}: Prevent the next 4 damage that would be dealt to any target this turn. Activate " +
        "only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(2, t)
    }

    activatedAbility {
        cost = Costs.Tap
        val t = target(Targets.Any)
        effect = Effects.PreventNextDamage(4, t)
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "25"
        artist = "Ben Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/2/5/254d5bf0-f985-4919-a142-d4578ae9a38e.jpg?1783945279"
    }
}
