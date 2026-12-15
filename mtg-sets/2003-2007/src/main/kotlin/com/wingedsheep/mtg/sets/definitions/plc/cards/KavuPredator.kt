package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Kavu Predator — Planar Chaos #132
 * {1}{G} · Creature — Kavu · 2/2
 *
 * Trample
 * Whenever an opponent gains life, put that many +1/+1 counters on this creature.
 *
 * Triggers once per life-gain event (Sunbond's shape, watching an opponent instead of you);
 * "that many" is the amount of that event.
 */
val KavuPredator = card("Kavu Predator") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Kavu"
    power = 2
    toughness = 2
    oracleText = "Trample\n" +
        "Whenever an opponent gains life, put that many +1/+1 counters on this creature."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.anOpponent.gainsLife()
        effect = Effects.AddDynamicCounters(
            counterType = CounterType.PLUS_ONE_PLUS_ONE,
            amount = DynamicAmounts.triggerLifeGained(),
            target = EffectTarget.Self,
        )
        description = "Whenever an opponent gains life, put that many +1/+1 counters on this creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "132"
        artist = "Dan Murayama Scott"
        flavorText = "In a withered world, the scent of healthy prey is enough to drive a predator to frenzy."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/965048e6-a693-4858-a244-3b9ee10bfb56.jpg?1783943140"
        ruling("2018-03-16", "Kavu Predator's last ability triggers just once for each life-gaining event, whether it's 1 life from Kor Firewalker or 6 life from Renewed Faith.")
        ruling("2018-03-16", "Each creature with lifelink dealing combat damage is a single life-gaining event. For example, if two creatures an opponent controls with lifelink deal combat damage at the same time, Kavu Predator's ability will trigger twice. However, if a single creature an opponent controls with lifelink deals combat damage to multiple creatures, players, and/or planeswalkers at the same time (perhaps because it has trample or was blocked by more than one creature), the ability will trigger only once.")
        ruling("2018-03-16", "If an opponent gains an amount of life \"for each\" of something (such as from Congregate), that life is gained as one event and Kavu Predator's ability triggers only once.")
    }
}
