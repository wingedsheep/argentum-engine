package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrevenPredatorCaptain = card("Greven, Predator Captain") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Phyrexian Human Warrior"
    power = 5
    toughness = 5
    oracleText = "Menace\n" +
        "Greven gets +X/+0, where X is the amount of life you've lost this turn.\n" +
        "Whenever Greven attacks, you may sacrifice another creature. If you do, you draw cards equal to " +
        "that creature's power and you lose life equal to that creature's toughness."

    keywords(Keyword.MENACE)

    staticAbility {
        ability = GrantDynamicStats(GroupFilter.source(), DynamicAmounts.lifeLostThisTurn(), DynamicAmounts.fixed(0))
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val creatures = gather(CardSource.ControlledPermanents(Player.You, GameObjectFilter.Creature.notSourceItself()))
            val offering = chooseUpTo(1, creatures, prompt = "You may sacrifice another creature", useTargetingUI = true)
            ifNotEmpty(offering) {
                val power = storeNumber(DynamicAmounts.powerOf(offering.asTarget))
                val toughness = storeNumber(DynamicAmounts.toughnessOf(offering.asTarget))
                sacrifice(offering)
                ifThen(Conditions.CompareAmounts(DynamicAmounts.permanentsSacrificedThisWay(), ComparisonOperator.GT, 0)) {
                    run(Effects.DrawCards(power.amount))
                    run(Effects.LoseLife(toughness.amount, EffectTarget.Controller))
                }
            }
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "43"
        artist = "Zack Stella"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bda22fc3-31a5-451a-9a8b-372884f7bc61.jpg?1783932799"
        ruling("2019-08-23", "A player loses life if they're dealt damage or if they pay life.")
        ruling("2019-08-23", "The sacrificed creature's power and toughness are determined by its last known information before it left the battlefield.")
        ruling("2019-08-23", "Greven checks for how much life you lost, not how much your life total has changed. If you lost 4 life but also gained 6 life, you still lost 4 life and Greven gets +4/+0.")
        ruling("2019-08-23", "You sacrifice a creature (or choose not to), draw cards, and lose life all while Greven's triggered ability is resolving. Nothing can happen in between, and no player may choose to take actions.")
    }
}
