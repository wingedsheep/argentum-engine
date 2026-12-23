package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MountainTitan = card("Mountain Titan") {
    manaCost = "{2}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Giant"
    power = 2
    toughness = 2
    oracleText = "{1}{R}{R}: Until end of turn, whenever you cast a black spell, put a +1/+1 counter on this creature."

    activatedAbility {
        cost = Costs.Mana("{1}{R}{R}")
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.you.casts(GameObjectFilter.Any.withColor(Color.BLACK)),
            effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "299"
        artist = "Melissa A. Benson"
        flavorText = "\"The Titans claimed to draw strength from the rocks, but I suspect them of some darker allegiance.\"\n—Disa the Restless, journal entry"
        imageUri = "https://cards.scryfall.io/normal/front/b/c/bcc1d589-02a2-4896-a283-9d0385534667.jpg?1783947464"
    }
}
