package com.wingedsheep.mtg.sets.definitions.m10.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.ControllerPredicate

/**
 * Capricious Efreet — Magic 2010 #131 (canonical printing)
 * {4}{R}{R} · Creature — Efreet · 6/4
 *
 * At the beginning of your upkeep, choose target nonland permanent you control and up to two
 * target nonland permanents you don't control. Destroy one of them at random.
 *
 * The random pick happens on resolution over [CardSource.ChosenTargets], which holds only the
 * targets still legal then (CR 608.2b re-validation) — so per the 2009-10-01 ruling, a target
 * that became illegal is dropped from the draw instead of "using up" the destruction.
 * "You don't control" is `Not(ControlledByYou)`, not "an opponent controls" (as Rite of Undoing).
 */
val CapriciousEfreet = card("Capricious Efreet") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Efreet"
    power = 6
    toughness = 4
    oracleText = "At the beginning of your upkeep, choose target nonland permanent you control and " +
        "up to two target nonland permanents you don't control. Destroy one of them at random."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        target(TargetFilter(GameObjectFilter.NonlandPermanent.youControl()))
        targets(
            TargetFilter(
                GameObjectFilter.NonlandPermanent.withControllerPredicate(
                    ControllerPredicate.Not(ControllerPredicate.ControlledByYou)
                )
            ),
            count = 2,
            optional = true,
        )
        effect = Effects.Pipeline {
            val chosen = gather(CardSource.ChosenTargets)
            val victim = chooseRandom(1, chosen)
            destroy(victim)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "131"
        artist = "Justin Sweet"
        flavorText = "\"You wish for great destruction? It is done, my master.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3d844b29-3b5e-4824-befc-affe6aac6d87.jpg?1783942375"
        ruling("2009-10-01", "If Capricious Efreet is the only nonland permanent you control when its ability triggers, you'll have to target it.")
        ruling("2009-10-01", "You may target zero, one, or two nonland permanents you don't control.")
        ruling("2009-10-01", "You target between one and three permanents as you put the ability on the stack. You don't randomly choose which one will be destroyed until the ability resolves. If one of those permanents has become an illegal target by then, you randomly choose between the remaining ones.")
        ruling("2009-10-01", "As the ability resolves, there is no time to react between the time a permanent is chosen at random and the time it's destroyed. If you want to put a regeneration shield on one of those permanents, or sacrifice it for some effect, or anything else, you must do so before the ability resolves (and before you know which one of the permanents will be chosen at random).")
    }
}
