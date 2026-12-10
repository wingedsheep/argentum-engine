package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wild Swing
 * {3}{R}
 * Sorcery
 * Choose three target nonenchantment permanents. Destroy one of them at random.
 *
 * Exactly three targets under one requirement. On resolution the spell's targets are already
 * narrowed to the ones still legal (CR 608.2b), so gathering [CardSource.ChosenTargets] and picking
 * one at random draws from the survivors only — one illegal target leaves a coin flip between the
 * other two, two illegal targets leave the last one destroyed with no randomness (ruling). The
 * random pick and the destroy happen inside one resolution, so nobody can respond in between.
 */
val WildSwing = card("Wild Swing") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose three target nonenchantment permanents. Destroy one of them at random."

    spell {
        targets(TargetFilter(GameObjectFilter.Permanent and GameObjectFilter.Nonenchantment), count = 3)
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val victim = chooseRandom(1, from = chosen)
            destroy(victim)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "108"
        artist = "Richard Kane Ferguson"
        flavorText = "Though the shaman rarely got what she wanted, she was never disappointed in the result."
        imageUri = "https://cards.scryfall.io/normal/front/3/2/320ade77-30be-4930-80ca-86028c010b1b.jpg?1783942745"
        ruling("2008-05-01", "You target three permanents as you cast Wild Swing. You don't randomly choose which one will be destroyed until Wild Swing resolves. If one of those permanents has become an illegal target by then, you randomly choose between the other two. If two of those permanents have become illegal targets by then, there is no random choice — the remaining permanent is destroyed.")
        ruling("2008-05-01", "As Wild Swing resolves, there is no time to react between the time a permanent is chosen at random and the time it's destroyed. If you want to put a regeneration shield on one of those permanents, or sacrifice it for some effect, or anything else, you must do so before Wild Swing resolves (and before you know which one of the permanents will be chosen at random).")
    }
}
