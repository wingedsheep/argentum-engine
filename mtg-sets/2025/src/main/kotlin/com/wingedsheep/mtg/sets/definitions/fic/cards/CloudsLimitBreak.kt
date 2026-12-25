package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CloudsLimitBreak = card("Cloud's Limit Break") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Tiered (Choose one additional cost.)\n" +
        "• Cross-Slash — {0} — Destroy target tapped creature.\n" +
        "• Blade Beam — {1} — Destroy any number of target tapped creatures with different controllers.\n" +
        "• Omnislash — {3}{W} — Destroy all tapped creatures."

    spell {
        tiered {
            tier("Cross-Slash", "{0}", "Destroy target tapped creature.") {
                val t = target(TargetFilter(GameObjectFilter.Creature.tapped()))
                effect = Effects.Destroy(t)
            }
            tier("Blade Beam", "{1}", "Destroy any number of target tapped creatures with different controllers.") {
                target = TargetObject(
                    filter = TargetFilter(GameObjectFilter.Creature.tapped()), unlimited = true,
                    differentControllers = true
                )
                effect = Effects.ForEachTarget(Effects.Destroy(EffectTarget.ContextTarget(0)))
            }
            tier("Omnislash", "{3}{W}", "Destroy all tapped creatures.") {
                effect = Patterns.Group.destroyAll(GroupFilter(GameObjectFilter.Creature.tapped()))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "14"
        artist = "Billy Christian"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1eb10082-4f0a-41f9-9a70-0d3c7ead249f.jpg?1783906371"
        ruling("2025-06-06", "You must choose exactly one of the listed modes and pay its associated additional cost in order to cast a spell with tiered.")
        ruling("2025-06-06", "If an effect allows you to cast a spell with tiered \"without paying its mana cost,\" you must still choose exactly one mode and pay the associated additional cost.")
        ruling("2025-06-06", "The mana value of a spell with tiered is determined only by its mana cost (in the upper right corner of the card). It doesn't matter which mode you choose or which additional costs you pay, including any additional costs imposed by other effects.")
        ruling("2025-06-06", "You choose the mode as you cast the spell with tiered. Once the mode is chosen, it can't be changed.")
        ruling("2025-06-06", "If a mode requires a target, you can select that mode only if there's a legal target available. Ignore the targeting requirements for modes you don't choose.")
        ruling("2025-06-06", "If a spell with tiered is copied, the effect that creates the copy may allow you to choose new targets. You cannot choose a new mode.")
    }
}
