package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOther

val BlackPantherMostDangerous = card("Black Panther, Most Dangerous") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Warrior Hero"
    power = 3
    toughness = 3
    oracleText = "Whenever Black Panther is dealt damage, he deals that much damage to any other target.\n" +
        "Power-up — {5}{W}{W}: Put two +1/+1 counters on Black Panther. Other creatures you control get " +
        "+2/+2 until end of turn. (Activate each power-up ability only once. Reduce the cost by his mana " +
        "cost if he entered this turn.)"

    triggeredAbility {
        trigger = Triggers.self.isDealtDamage()
        val t = target(TargetOther(Targets.Any))
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t)
    }

    activatedAbility {
        cost = Costs.Mana("{5}{W}{W}")
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, EffectTarget.Self) then Patterns.Group.modifyStatsForAll(2, 2, GroupFilter.OtherCreaturesYouControl)
        isPowerUp = true
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "584"
        artist = "Dan Dos Santos"
        imageUri = "https://cards.scryfall.io/normal/front/a/1/a10f1578-2b8a-49c6-ab59-dd2c5fb1d69f.jpg?1783903088"
    }
}
