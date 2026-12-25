package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val WillOfTheAbzan = card("Will of the Abzan") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Choose one. If you control a commander as you cast this spell, you may choose both instead.\n" +
        "• Any number of target opponents each sacrifice a creature with the greatest power among " +
        "creatures that player controls and lose 3 life.\n" +
        "• Return target creature card from your graveyard to the battlefield."

    spell {
        modal(
            chooseCount = 2,
            minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(
                condition = Conditions.YouControlACommander,
                ifTrue = 2,
                ifFalse = 1
            )
        ) {
            mode("Any number of target opponents each sacrifice a creature with the greatest power they control and lose 3 life") {
                target(TargetOpponent(unlimited = true))
                effect = Effects.ForEachTarget(
                    Effects.Sacrifice(GameObjectFilter.Creature.hasGreatestPower(), 1, EffectTarget.ContextTarget(0)),
                    Effects.LoseLife(3, EffectTarget.ContextTarget(0))
                )
            }
            mode("Return target creature card from your graveyard to the battlefield") {
                val creature = target(TargetFilter.CreatureInYourGraveyard)
                effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Yigit Koroglu"
        imageUri = "https://cards.scryfall.io/normal/front/e/7/e7e92b6b-ec63-477b-8a83-18c0e52615cc.jpg?1783907175"
        ruling("2025-04-04", "The commander you control doesn’t have to be your commander.")
        ruling("2025-04-04", "Whether or not you control a commander is determined only once, as you choose the modes for this spell. If you somehow lose control of that commander before you finish casting the spell (perhaps because you sacrifice it to activate a mana ability), it won’t change the number of modes chosen.")
        ruling("2025-04-04", "Once you’ve announced that you’re casting this spell, players can’t take any actions until you’ve finished doing so. Notably, opponents can’t try to remove your commander to change how many modes you may choose.")
    }
}
