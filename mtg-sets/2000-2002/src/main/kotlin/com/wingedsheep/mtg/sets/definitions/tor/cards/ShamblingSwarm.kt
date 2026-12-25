package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Shambling Swarm — Torment #82
 * {1}{B}{B}{B} · Creature — Horror · 3/3
 *
 * When this creature dies, distribute three -1/-1 counters among one, two, or three target
 * creatures. For each -1/-1 counter you put on a creature this way, remove a -1/-1 counter from that
 * creature at the beginning of the next end step.
 *
 * The division is announced as the ability is put on the stack, at least one counter to each target
 * (CR 603.3d, 601.2d); the share of a target that has become illegal is lost. The removal counts the
 * counters actually put on, and skips a creature that has left the battlefield, even if it returned
 * (CR 603.7c).
 */
val ShamblingSwarm = card("Shambling Swarm") {
    manaCost = "{1}{B}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 3
    toughness = 3
    oracleText = "When this creature dies, distribute three -1/-1 counters among one, two, or three target " +
        "creatures. For each -1/-1 counter you put on a creature this way, remove a -1/-1 counter from " +
        "that creature at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.self.dies()
        targets(TargetFilter.Creature, count = 3, minCount = 1)
        effect = Effects.DistributeCountersAmongTargets(
            totalCounters = 3,
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            removeAtStep = Step.END,
        )
        description = "When this creature dies, distribute three -1/-1 counters among one, two, or three " +
            "target creatures. For each -1/-1 counter you put on a creature this way, remove a -1/-1 " +
            "counter from that creature at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "82"
        artist = "Arnie Swekel"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5b93715-985f-4719-a3c3-044c2a150e96.jpg?1783945152"
        ruling(
            "2008-04-01",
            "The -1/-1 counters you remove don't have to be the same counters put on the creature by Shambling Swarm."
        )
    }
}
