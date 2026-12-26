package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.EffectChoice
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Dismantle = card("Dismantle") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Destroy target artifact. If that artifact had counters on it, put that many +1/+1 counters or " +
        "charge counters on an artifact you control."

    spell {
        val t = target(TargetFilter.Artifact)
        effect = Effects.Pipeline {
            // Count every kind before destruction, even if the artifact survives.
            val counters = storeNumber(DynamicAmounts.countersOn(t, null))
            run(Effects.Destroy(t))
            ifThen(Conditions.CompareAmounts(counters.amount, ComparisonOperator.GT, 0)) {
                val artifacts = gather(GroupFilter(GameObjectFilter.Artifact.youControl()))
                val chosen = chooseExactly(
                    1, artifacts, useTargetingUI = true, prompt = "Choose an artifact to receive counters"
                )
                ifNotEmpty(chosen) {
                    run(Effects.ChooseAction(listOf(
                        EffectChoice(
                            "Put +1/+1 counters on it",
                            Effects.AddDynamicCounters(CounterType.PLUS_ONE_PLUS_ONE, counters.amount, chosen.asTarget)
                        ),
                        EffectChoice(
                            "Put charge counters on it",
                            Effects.AddDynamicCounters(CounterType.CHARGE, counters.amount, chosen.asTarget)
                        )
                    )))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "57"
        artist = "Brian Snõddy"
        flavorText = "\"If only the living were so easily salvaged.\"\n—Memnarch"
        imageUri = "https://cards.scryfall.io/normal/front/9/d/9d9915ff-a9b9-429c-bdc1-6a52d9f0e6d4.jpg?1783944440"
        ruling("2020-08-07", "Dismantle targets only the artifact that will be destroyed. When Dismantle resolves, you choose which type of counters you want and choose an artifact you control to put them on. No player make take actions between the time you make this choice and the time counters are on the artifact.")
        ruling("2020-08-07", "If the target artifact is an illegal target by the time Dismantle tries to resolve, the spell won't resolve. You won't put any counters on an artifact. If the target is legal but not destroyed (most likely because it has indestructible), you do put counters on an artifact.")
        ruling("2020-08-07", "It doesn't matter what kind of counters the destroyed artifact had on it, only how many. If an artifact had five fuse counters and two trap counters on it, you put seven +1/+1 counters or seven charge counters on an artifact.")
        ruling("2020-08-07", "You can put +1/+1 counters on a noncreature artifact. They won't do anything unless the artifact becomes a creature, at which time they'll add to the creature's power and toughness.")
    }
}
