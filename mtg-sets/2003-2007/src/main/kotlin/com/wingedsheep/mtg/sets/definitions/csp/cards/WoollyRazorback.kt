package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.events.DamageType
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WoollyRazorback = card("Woolly Razorback") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Boar Beast"
    power = 7
    toughness = 7
    oracleText = "This creature enters with three ice counters on it.\n" +
        "As long as this creature has an ice counter on it, prevent all combat damage it would deal and " +
        "it has defender.\n" +
        "Whenever this creature blocks, remove an ice counter from it."

    replacementEffect(EntersWithCounters(counterType = CounterType.ICE, count = 3, selfOnly = true))

    replacementEffect(
        PreventDamage(
            restrictions = listOf(Conditions.SourceHasCounter(CounterType.ICE)),
            appliesTo = EventPattern.DamageEvent(
                source = GameObjectFilter.Any.sourceItself(),
                damageType = DamageType.Combat
            )
        )
    )

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantKeyword(Keyword.DEFENDER, Filters.Self),
            condition = Conditions.SourceHasCounter(CounterType.ICE)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.RemoveCounters(CounterType.ICE, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Richard Sardinha"
        imageUri = "https://cards.scryfall.io/normal/front/9/5/95ed6354-161e-496e-9ac7-74432f9b0818.jpg?1783943364"
        ruling(
            "2006-07-15",
            "Having an ice counter on Woolly Razorback doesn’t prevent combat damage that would be dealt to " +
                "it."
        )
        ruling(
            "2006-07-15",
            "The third time Woolly Razorback blocks, its last ice counter will be removed, meaning the " +
                "combat damage it deals that combat won’t be prevented."
        )
    }
}
