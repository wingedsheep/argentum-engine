package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PhantasmalSphere = card("Phantasmal Sphere") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 0
    toughness = 1
    oracleText = "Flying\n" +
        "At the beginning of your upkeep, put a +1/+1 counter on this creature, then sacrifice this " +
        "creature unless you pay {1} for each +1/+1 counter on it.\n" +
        "When this creature leaves the battlefield, target opponent creates an X/X blue Orb creature token " +
        "with flying, where X is the number of +1/+1 counters on this creature."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.Self) then
            Effects.MayPay(
                cost = Effects.PayDynamicMana(DynamicAmounts.countersOnSelf(CounterType.PLUS_ONE_PLUS_ONE)),
                then = Effects.Nothing,
                otherwise = Effects.SacrificeTarget(EffectTarget.Self),
                descriptionOverride = "Pay {1} for each +1/+1 counter or sacrifice Phantasmal Sphere?",
            )
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        val opponent = target(Targets.Opponent)
        val size = DynamicAmounts.lastKnownSourceCounters(CounterType.PLUS_ONE_PLUS_ONE)
        effect = Effects.CreateToken(
            power = 0, toughness = 0, dynamicPower = size, dynamicToughness = size,
            colors = setOf(Color.BLUE), creatureTypes = setOf("Orb"),
            keywords = setOf(Keyword.FLYING), controller = opponent,
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Mark Tedin"
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a84617c7-c70a-497c-b834-3d98346180cf.jpg?1783947194"
    }
}
