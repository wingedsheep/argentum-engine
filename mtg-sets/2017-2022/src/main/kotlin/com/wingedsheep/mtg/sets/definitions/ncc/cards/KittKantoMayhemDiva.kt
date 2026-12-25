package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KittKantoMayhemDiva = card("Kitt Kanto, Mayhem Diva") {
    manaCost = "{1}{R}{G}{W}"
    colorIdentity = "WRG"
    typeLine = "Legendary Creature — Cat Bard Druid"
    power = 3
    toughness = 3
    oracleText = "When Kitt Kanto enters, create a 1/1 green and white Citizen creature token.\n" +
        "At the beginning of combat on each player's turn, you may tap two untapped creatures you control. " +
        "When you do, target creature that player controls gets +2/+2 and gains trample until end of turn. " +
        "Goad that creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Citizen"),
            colors = setOf(Color.GREEN, Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/f/8/f801903a-5db6-4566-ad33-2c1de8ac4287.jpg?1793363573"
        )
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.If(Conditions.YouControlAtLeast(2, GameObjectFilter.Creature.untapped()), Effects.ReflexiveTrigger(
            action = Effects.Pipeline {
            val untapped = gather(GameObjectFilter.Creature.untapped().youControl())
            ifNotEmpty(untapped, minSize = 2) {
                val chosen = chooseExactly(2, untapped, prompt = "Tap two untapped creatures", useTargetingUI = true)
                run(Effects.TapCollection(chosen))
            }
        },
            optional = true,
        ) {
            val t = target(TargetFilter(GameObjectFilter.Creature.controlledByActivePlayer()))
            effect = Effects.ModifyStats(2, 2, t) then
            Effects.GrantKeyword(Keyword.TRAMPLE, t) then
            Effects.Goad(t)
        })
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "4"
        artist = "Fariba Khamseh"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b9850d6-49d3-45ec-9a45-75aa0fce9ee5.jpg?1783923381"
    }
}
