package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.cumulativeUpkeep
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CoverOfWinter = card("Cover of Winter") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Snow Enchantment"
    oracleText = "Cumulative upkeep {S} (At the beginning of your upkeep, put an age counter on this permanent, " +
        "then sacrifice it unless you pay its upkeep cost for each age counter on it. {S} can be paid with " +
        "one mana from a snow source.)\n" +
        "If a creature would deal combat damage to you and/or one or more creatures you control, prevent X " +
        "of that damage, where X is the number of age counters on this enchantment.\n" +
        "{S}: Put an age counter on this enchantment."

    cumulativeUpkeep(ManaCost.parse("{S}"))

    replacementEffect(
        PreventDamage(
            amount = DynamicAmounts.countersOnSelf(CounterType.AGE),
            appliesTo = EventPattern.DamageEvent(
                recipient = Recipient.AnyOf(listOf(Recipient.You, Recipient.CreatureYouControl)),
                source = GameObjectFilter.Creature,
                damageType = DamageType.Combat
            ),
            pooledPerSource = true
        )
    )

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.AddCounters(CounterType.AGE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "3"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/91d9bb89-d8f8-4dff-8b94-3f7b8aa8f299.jpg?1783943373"
    }
}
