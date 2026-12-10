package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithCounters
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Leech Bonder
 * {2}{U}
 * Creature — Merfolk Soldier
 * 3 / 3
 *
 * This creature enters with two -1/-1 counters on it.
 * {U}, {Q}: Move a counter from target creature onto a second target creature.
 * ({Q} is the untap symbol.)
 *
 * - The -1/-1 counters are an [EntersWithCounters] replacement (`selfOnly = true`), so it is a
 *   1/1 on the battlefield.
 * - `{Q}` is [Costs.Untap]: the Bonder must already be tapped, and summoning sickness gates it
 *   like `{T}`.
 * - The kind of counter is chosen on resolution; [Effects.MoveCounterOfAnyKind] asks only when the
 *   first target carries more than one kind. The second target is a [TargetOther] — it must differ
 *   from the first, but either target may be the Bonder itself (the usual play: move its own -1/-1
 *   counters onto an opposing creature).
 */
val LeechBonder = card("Leech Bonder") {
    manaCost = "{2}{U}"
    typeLine = "Creature — Merfolk Soldier"
    power = 3
    toughness = 3
    oracleText = "This creature enters with two -1/-1 counters on it.\n" +
        "{U}, {Q}: Move a counter from target creature onto a second target creature. ({Q} is the untap symbol.)"

    replacementEffect(
        EntersWithCounters(
            counterType = CounterType.MINUS_ONE_MINUS_ONE,
            count = 2,
            selfOnly = true
        )
    )

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Untap)
        val from = target(TargetFilter.Creature)
        val onto = target(TargetOther(TargetObject(filter = TargetFilter.Creature), excludeSource = false))
        effect = Effects.MoveCounterOfAnyKind(source = from, destination = onto)
        description = "{U}, {Q}: Move a counter from target creature onto a second target creature."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "43"
        artist = "E. M. Gist"
        flavorText = "Some don't know his face, but his pets are a dead giveaway."
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a86562c6-91bd-4866-a2a9-0062ffdf07ce.jpg?1783942760"
    }
}
