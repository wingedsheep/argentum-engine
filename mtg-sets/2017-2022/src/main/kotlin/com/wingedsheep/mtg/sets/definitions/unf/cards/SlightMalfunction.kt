package com.wingedsheep.mtg.sets.definitions.unf.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SlightMalfunction = card("Slight Malfunction") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Choose one —\n" +
        "• Destroy target artifact.\n" +
        "• Roll a six-sided die. When you do, Slight Malfunction deals 1 damage to each of up to X target creatures, where X is the result."

    spell {
        effect = ModalEffect.chooseOne(
            mode("Destroy target artifact") {
                val artifact = target(TargetFilter.Artifact)
                effect = Effects.Destroy(artifact)
            },
            mode("Roll a six-sided die. When you do, deal 1 damage to each of up to that many target creatures.") {
                effect = Effects.ReflexiveTrigger(
                    action = Effects.RollDice(storeTotalAs = "rolled"),
                    optional = false
                ) {
                    val creatures = targets(
                        TargetFilter.Creature, optional = true, dynamicMaxCount = DynamicAmounts.storedNumber("rolled")
                    )
                    effect = Effects.ForEachTargetOf(creatures, Effects.DealDamage(1, EffectTarget.IterationEntity))
                }
            }
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "123"
        artist = "Greg Bobrowski"
        flavorText = "\"Attention, valued patrons. The Tilt-o-Squirrel is now closed.\"\n—Astrotorium public address system"
        imageUri = "https://cards.scryfall.io/normal/front/5/1/5128cc33-05e3-4b2b-8b24-7f574d3f0d53.jpg?1783920561"
        ruling("2022-10-07", "If you choose the second mode, Slight Malfunction goes on the stack without any targets. As it resolves, you roll a six-sided die. This causes the reflexive triggered ability trigger. You choose the targets for that ability as it goes on the stack.")
    }
}
