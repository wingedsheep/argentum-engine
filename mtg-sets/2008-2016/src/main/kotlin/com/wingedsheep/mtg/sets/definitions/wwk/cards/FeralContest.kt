package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject
import com.wingedsheep.sdk.scripting.targets.TargetOther

/**
 * Feral Contest — Worldwake #100
 * {3}{G} · Sorcery
 *
 * Put a +1/+1 counter on target creature you control. Another target creature blocks it this turn
 * if able.
 *
 * The Hunt Down shape after a counter. "It" — the first creature — is only *referenced* by the
 * block requirement, so `ForceBlock` still names it when that target has become illegal by
 * resolution (CR 608.2b; the card's ruling): it gets no counter, but the second creature still has
 * to block it. An illegal second target gets no requirement.
 */
val FeralContest = card("Feral Contest") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Put a +1/+1 counter on target creature you control. Another target creature blocks it " +
        "this turn if able."

    spell {
        val creature = target(TargetFilter.CreatureYouControl)
        val blocker = target(TargetOther(TargetObject(filter = TargetFilter.Creature)))
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature) then
            Effects.ForceBlock(blocker, attacker = creature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "100"
        artist = "Daarken"
        flavorText = "The instinct for survival makes enemies of all."
        imageUri = "https://cards.scryfall.io/normal/front/2/1/215115fa-50a6-42c0-b3c6-8d18e7f65174.jpg?1783942045"
        ruling("2010-03-01", "You must choose two targets as you cast Feral Contest: a creature you control and any other creature. If you can’t (because there’s only one creature on the battlefield, perhaps), then you can’t cast the spell. Note that the second target may also be a creature you control.")
        ruling("2010-03-01", "If just the first targeted creature is an illegal target by the time Feral Contest resolves, it won’t get a +1/+1 counter. However, the second targeted creature is still affected by the blocking restriction the spell imposes, so it’ll have to block the first targeted creature that turn if able.")
        ruling("2010-03-01", "If just the second targeted creature is an illegal target by the time Feral Contest resolves, the first targeted creature will get a +1/+1 counter, but the second targeted creature won’t have to block it that turn.")
        ruling("2010-03-01", "Casting Feral Contest doesn’t force you to attack with the first targeted creature that turn. If that creature doesn’t attack, the second targeted creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2010-03-01", "If you attack with the first targeted creature but the second targeted creature isn’t able to block it (for example, because the first targeted creature has flying and the second one doesn’t), the requirement to block does nothing. The second targeted creature is free to block whichever creature its controller chooses, or block no creatures at all.")
        ruling("2010-03-01", "Tapped creatures, creatures that can’t block as the result of an effect, creatures with unpaid costs to block (such as those from War Cadence), and creatures that aren’t controlled by the defending player are exempt from effects that would require them to block. Such creatures can be targeted by Feral Contest, but the requirement to block does nothing.")
    }
}
