package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Furystoke Giant — Shadowmoor #93
 * {3}{R}{R} · Creature — Giant Warrior · 3/3
 *
 * When this creature enters, other creatures you control gain "{T}: This creature deals 2 damage
 * to any target" until end of turn.
 * Persist
 *
 * The Flame Fusillade grant aimed at the Giant's teammates: `ForEachInGroup` snapshots the other
 * creatures you control as the trigger resolves (a creature entering later doesn't gain it), and
 * each gets the `{T}` pinger for the turn. Inside the granted ability `EffectTarget.Self` is the
 * host, so that creature taps and is the damage source. Summoning sickness still applies to the
 * `{T}` cost, so creatures that entered this turn can't use it. Persist is engine-live via the keyword.
 */
val FurystokeGiant = card("Furystoke Giant") {
    manaCost = "{3}{R}{R}"
    typeLine = "Creature — Giant Warrior"
    power = 3
    toughness = 3
    oracleText = "When this creature enters, other creatures you control gain \"{T}: This creature deals " +
        "2 damage to any target\" until end of turn.\n" +
        "Persist (When this creature dies, if it had no -1/-1 counters on it, return it to the " +
        "battlefield under its owner's control with a -1/-1 counter on it.)"

    keywords(Keyword.PERSIST)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter.OtherCreaturesYouControl,
            Effects.GrantActivatedAbility(
                ability = grantedActivatedAbility {
                    cost = Costs.Tap
                    val anyTarget = target(Targets.Any)
                    effect = Effects.DealDamage(
                        amount = 2,
                        target = anyTarget,
                        damageSource = EffectTarget.Self
                    )
                },
                target = EffectTarget.IterationEntity,
                duration = Duration.EndOfTurn
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "93"
        artist = "Ralph Horsley"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b102dc6-d7ef-48dd-8b77-2ce43955f7fa.jpg?1783942748"
    }
}
