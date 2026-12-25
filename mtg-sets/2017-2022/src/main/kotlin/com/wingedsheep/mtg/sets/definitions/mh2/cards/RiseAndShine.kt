package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RiseAndShine = card("Rise and Shine") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Target noncreature artifact you control becomes a 0/0 artifact creature. Put four +1/+1 counters " +
        "on each artifact that became a creature this way.\n" +
        "Overload {4}{U}{U} (You may cast this spell for its overload cost. If you do, change \"target\" in " +
        "its text to \"each.\")"

    keywordAbility(KeywordAbility.overload("{4}{U}{U}"))

    spell {
        val artifacts = GameObjectFilter.Artifact.youControl().notCreature()
        val t = target(TargetFilter(artifacts))
        effect = Effects.BecomeCreature(t, 0, 0, duration = Duration.Permanent) then
            Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 4, t)
        overloadEffect = Effects.Pipeline {
            val all = gather(artifacts)
            run(Effects.ForEachInCollection(all, Effects.BecomeCreature(
                EffectTarget.IterationEntity, 0, 0, duration = Duration.Permanent
            )))
            run(Effects.AddCountersToCollection(all, CounterType.PLUS_ONE_PLUS_ONE, 4))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "58"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2e658cb2-11c5-4b59-a91c-f26ac28e82af.jpg?1783926873"
        ruling("2024-01-12", "To determine the total cost of a spell, start with the mana cost or alternative cost you're paying (such as an overload cost), add any cost increases, then apply any cost reductions. The mana value of the spell remains unchanged, no matter what the total cost to cast it was.")
        ruling("2024-01-12", "If you are instructed to cast a spell with overload \"without paying its mana cost,\" you can't choose to pay its overload cost instead.")
        ruling("2024-01-12", "Because a spell with overload doesn't target when its overload cost is paid, it may affect permanents with hexproof or with protection from the appropriate color.")
        ruling("2024-01-12", "If you don't pay the overload cost of a spell with overload, that spell will have a single target. If you pay the overload cost, the spell won't have any targets.")
    }
}
