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
        ruling("2006-07-15", "Cover of Winter's replacement effect prevents combat damage creatures would deal to you and to attacking or blocking creatures you control.")
        ruling("2006-07-15", "If multiple creatures would deal combat damage to you and your creatures at the same time, this prevents X of the damage that would be dealt by each of them. This prevention is applied creature by creature. For example, if Cover of Winter has two age counters and you're being attacked by an unblocked 1/1 and an unblocked 4/4, this will prevent 2 of the combat damage that would be dealt by each one. All damage from the 1/1 is prevented and 2 damage from the 4/4 is prevented, meaning you're dealt 2 damage.")
        ruling("2006-07-15", "If a creature has double strike, Cover of Winter prevents X of the combat damage it would deal during each combat damage step.")
        ruling("2006-07-15", "If a creature's combat damage is assigned to multiple recipients (for example, if it has trample and is blocked by two creatures, and damage is assigned to each of those creatures and to you), you decide how to divide the prevention effect. You may prevent damage that would be dealt to the first creature, the second creature, and/or you, as long as the total amount of that creature's damage that would be prevented is X.")
    }
}
