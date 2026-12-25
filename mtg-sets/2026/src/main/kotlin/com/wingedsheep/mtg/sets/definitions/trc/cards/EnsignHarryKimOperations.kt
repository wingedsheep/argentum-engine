package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EnsignHarryKimOperations = card("Ensign Harry Kim, Operations") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Legendary Creature — Human Officer"
    power = 1
    toughness = 2
    oracleText = "Whenever another creature you control enters, if it has greater power than Ensign Kim, put a " +
        "+1/+1 counter on Ensign Kim.\n" +
        "{2}, Remove two +1/+1 counters from among creatures you control: Draw a card."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        interveningIf = Conditions.CompareAmounts(DynamicAmounts.powerOf(EffectTarget.TriggeringEntity), ComparisonOperator.GT, DynamicAmounts.powerOf(EffectTarget.Self))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.RemovePlusOnePlusOneCounters(GameObjectFilter.Creature, 2))
        effect = Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "15"
        artist = "Lixin Yin"
        flavorText = "\"Where's your sense of adventure?\""
        imageUri = "https://cards.scryfall.io/normal/front/1/c/1ccd6aeb-e6f4-4673-b4f5-a4b66b869992.jpg?1793111690"
        ruling("2026-10-07", "If a creature you control with power less than or equal to Ensign Kim's power enters, Ensign Kim's first ability doesn't trigger at all. Raising that creature's power or lowering Ensign Kim's power after that creature enters won't cause Ensign Kim's ability to trigger.")
        ruling("2026-10-07", "To determine if Ensign Kim's first ability triggers when a creature you control enters, use the creature's power after applying any static abilities (such as that of Locutus, the One Who Speaks) that modify its power.")
        ruling("2026-10-07", "If the entering creature leaves the battlefield while Ensign Kim's first ability is still on the stack, use its power as it last existed on the battlefield to determine whether or not Ensign Kim's ability resolves.")
        ruling("2026-10-07", "As Ensign Kim's first ability tries to resolve, it'll check to see if the power of the creature that entered is still greater than Ensign Kim's power. If it isn't, the ability won't resolve.")
    }
}
