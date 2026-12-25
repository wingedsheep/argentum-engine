package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val ContractualSafeguard = card("Contractual Safeguard") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Addendum — If you cast this spell during your main phase, put a shield counter on a creature you " +
        "control. (If it would be dealt damage or destroyed, remove a shield counter from it instead.)\n" +
        "Choose a kind of counter on a creature you control. Put a counter of that kind on each other " +
        "creature you control."

    spell {
        captureAtCast("main", Conditions.IsYourMainPhase)
        effect = Effects.Pipeline {
            ifThen(Conditions.CapturedAtCast("main")) {
                val creatures = gather(GameObjectFilter.Creature.youControl())
                val shielded = chooseExactly(1, creatures, prompt = "Choose a creature to receive a shield counter", useTargetingUI = true)
                run(Effects.AddCounters(CounterType.SHIELD, 1, shielded.asTarget))
            }
            val eligible = gather(GameObjectFilter.Creature.youControl().withAnyCounter())
            val chosen = chooseExactly(1, eligible, prompt = "Choose a creature with a counter", useTargetingUI = true)
            ifNotEmpty(chosen) {
                run(Effects.AddCountersOfChosenKind(
                    target = chosen.asTarget, chooseFrom = chosen.asTarget,
                    putOnOtherCreatures = true
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Gaboleps"
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0428cba-a895-4dbd-b495-8f358bb632cf.jpg?1783923376"
        ruling("2022-04-29", "If you cast this spell during your main phase, you may choose the shield counter for the second part of the spell.")
        ruling("2022-04-29", "A creature with a shield counter on it may still be destroyed by state-based actions if it has damage marked on it equal to its toughness or has been dealt unpreventable damage by a source with deathtouch.")
        ruling("2022-04-29", "If a permanent that would be dealt damage has more than one shield counter on it, that damage is prevented and only one shield counter is removed.")
        ruling("2022-04-29", "“Shield” is not an ability that creatures have and shield counters are not keyword counters. If a creature with a shield counter loses its abilities, the shield counter will still protect it as normal.")
        ruling("2022-04-29", "If a permanent with a shield counter is dealt unpreventable damage, that damage will be dealt and a shield counter will still be removed.")
        ruling("2022-04-29", "Shield counters don't prevent players from sacrificing creatures.")
        ruling("2022-04-29", "Removing a shield counter in this way isn't the same as regenerating a creature.")
    }
}
