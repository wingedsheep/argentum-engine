package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChokingVines = card("Choking Vines") {
    manaCost = "{X}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Cast this spell only during the declare blockers step.\n" +
        "X target attacking creatures become blocked. Choking Vines deals 1 damage to each of those " +
        "creatures. (This spell works on creatures that can't be blocked.)"

    spell {
        castOnlyDuring(Step.DECLARE_BLOCKERS)
        targets(TargetFilter.AttackingCreature, exactly = DynamicAmounts.xValue())
        effect = Effects.Pipeline {
            val attackers = gather(CardSource.ChosenTargets)
            run(Effects.ForEachInCollection(attackers, Effects.BecomeBlocked(EffectTarget.IterationEntity)))
            run(Effects.ForEachInCollection(attackers, Effects.DealDamage(1, EffectTarget.IterationEntity)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Ted Naifeh"
        imageUri = "https://cards.scryfall.io/normal/front/6/c/6cc4a7ee-f6f0-454a-9074-5988fdee1f34.jpg?1783946721"
        ruling("2008-04-01", "Choking Vines isn’t particularly effective against creatures with trample. Since the creature with trample has no blocker to assign damage to, all the damage will be assigned to the defending player.")
        ruling("2008-04-01", "You may target a blocked creature with Choking Vines. Choking Vines will deal 1 damage to it, and have no other effect on it.")
        ruling("2008-04-01", "If a previously unblocked creature becomes blocked as a result of Choking Vines, any “When this creature becomes blocked” abilities that creature has will trigger. Any “When this creature becomes blocked by a creature” abilities that creature has won’t trigger.")
        ruling("2004-10-04", "Choking Vines will make any creatures it targets become blocked, even if the creature had blocking restrictions on it. For example, you can make a creature with Islandwalk become blocked even if the defending player has Islands. This is because evasion abilities only prevent creatures from being assigned to block them.")
        ruling("2004-10-04", "You can declare zero targets, with X=0.")
    }
}
