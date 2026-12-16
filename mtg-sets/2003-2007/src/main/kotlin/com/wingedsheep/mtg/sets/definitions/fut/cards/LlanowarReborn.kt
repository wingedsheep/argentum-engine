package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersTapped
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Llanowar Reborn — Future Sight #171
 * Land
 *
 * This land enters tapped.
 * {T}: Add {G}.
 * Graft 1
 *
 * Graft has no keyword of its own; it is spelled out as the two abilities CR 702.58a defines:
 * "This permanent enters with N +1/+1 counters on it" and "Whenever another creature enters, if this
 * permanent has a +1/+1 counter on it, you may move a +1/+1 counter from this permanent onto that
 * creature." The trigger sees *any* creature entering, an opponent's included, so it is the bare
 * `Triggers.another(GameObjectFilter.Creature)` with no "you control" clause. The counter-presence
 * check is an intervening "if" (checked on trigger and on resolution).
 */
val LlanowarReborn = card("Llanowar Reborn") {
    manaCost = ""
    colorIdentity = "G"
    typeLine = "Land"
    oracleText = "This land enters tapped.\n" +
        "{T}: Add {G}.\n" +
        "Graft 1 (This land enters with a +1/+1 counter on it. Whenever a creature enters, you may move " +
        "a +1/+1 counter from this land onto it.)"

    replacementEffect(EntersTapped())
    replacementEffect(EntersWithCounters(count = 1, selfOnly = true))

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.AddMana(Color.GREEN)
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature).enters()
        interveningIf = Conditions.SourceHasCounter(CounterType.PLUS_ONE_PLUS_ONE)
        optional = true
        effect = Effects.MoveCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            amount = DynamicAmounts.fixed(1),
            source = EffectTarget.Self,
            destination = EffectTarget.TriggeringEntity
        )
        description = "Graft — you may move a +1/+1 counter from this land onto the creature that entered."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "171"
        artist = "Philip Straub"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04d07c6b-1afa-4321-b4f9-f22e81a0b818.jpg?1783943090"
        ruling("2007-05-01", "The +1/+1 counter won't affect Llanowar Reborn in any way unless another effect turns it into a creature.")
    }
}
