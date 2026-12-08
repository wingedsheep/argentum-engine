package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Cradle of Vitality — Shards of Alara #7
 * {3}{W} · Enchantment
 *
 * Whenever you gain life, you may pay {1}{W}. If you do, put a +1/+1 counter on target creature
 * for each 1 life you gained.
 *
 * One trigger per life-gain event; the target is chosen as it triggers, the optional {1}{W}
 * ([Effects.MayPay]) only on resolution. The counter count is the triggering event's amount
 * ([DynamicAmounts.triggerLifeGained]), the same reading Sunbond and Well of Lost Dreams use.
 */
val CradleOfVitality = card("Cradle of Vitality") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "Whenever you gain life, you may pay {1}{W}. If you do, put a +1/+1 counter on " +
        "target creature for each 1 life you gained."

    triggeredAbility {
        trigger = Triggers.you.gainsLife()
        val creature = target(TargetFilter.Creature)
        effect = Effects.MayPay(
            cost = ManaCost.parse("{1}{W}"),
            then = Effects.AddDynamicCounters(
                CounterType.PLUS_ONE_PLUS_ONE,
                DynamicAmounts.triggerLifeGained(),
                creature,
            ),
        )
        description = "Whenever you gain life, you may pay {1}{W}. If you do, put a +1/+1 counter on " +
            "target creature for each 1 life you gained."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Trevor Hairsine"
        flavorText = "Naya's trees grow tall and sturdy. Their foliage intertwines to form dewcups, " +
            "rainwater pools where the elves gather to celebrate life."
        imageUri = "https://cards.scryfall.io/normal/front/c/5/c5e54ce5-b496-4669-af2b-04a41ba20423.jpg?1783942583"
        ruling(
            "2008-10-01",
            "You choose a target when the ability triggers. You don't choose whether to pay {1}{W} " +
                "until the ability resolves.",
        )
        ruling(
            "2008-10-01",
            "Cradle of Vitality triggers just once for each life-gaining event, whether it's 1 life from " +
                "Deathgreeter or 8 life from Soul's Grace. You pay the cost just once, but the targeted " +
                "creature will get a number of counters equal to the amount of life you gained.",
        )
    }
}
