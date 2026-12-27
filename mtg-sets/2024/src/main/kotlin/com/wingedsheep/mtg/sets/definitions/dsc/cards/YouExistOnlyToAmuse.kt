package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YouExistOnlyToAmuse = card("You Exist Only to Amuse") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, choose one. If you control six or more lands, choose both instead.\n• Create three 1/1 red Devil creature tokens with \"When this token dies, it deals 1 damage to any target.\"\n• Until your next turn, creatures your opponents control have base power and toughness 1/1 and lose all abilities."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val count = DynamicAmounts.conditional(Conditions.YouControlAtLeast(6, GameObjectFilter.Land), 2, 1)
        effect = Effects.Modal(
            modes = listOf(
                mode("Create three 1/1 red Devils with a damage ability") {
                    effect = Effects.CreateToken(
                        count = 3,
                        power = 1,
                        toughness = 1,
                        colors = setOf(Color.RED),
                        creatureTypes = setOf("Devil"),
                        triggeredAbilities = listOf(
                            grantedTriggeredAbility {
                                trigger = Triggers.self.dies()
                                effect = Effects.DealDamage(1, target(Targets.Any))
                            }
                        )
                    )
                },
                mode("Opposing creatures become 1/1 and lose all abilities until your next turn") {
                    val creature = EffectTarget.IterationEntity
                    effect = Effects.ForEachInGroup(
                        GroupFilter(GameObjectFilter.Creature.opponentControls()),
                        Effects.SetBasePowerAndToughness(1, 1, creature, Duration.UntilYourNextTurn) then
                            Effects.RemoveAllAbilities(creature, Duration.UntilYourNextTurn)
                    )
                }
            ),
            chooseCount = 2,
            dynamicChooseCount = count,
            dynamicMinChooseCount = count
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "361"
        artist = "WolfSkullJack"
        imageUri = "https://cards.scryfall.io/normal/front/0/f/0fea7f06-f607-42a2-bb2f-50af43a0ff3a.jpg?1783909529"
    }
}
