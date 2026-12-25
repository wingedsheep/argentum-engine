package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val SOLDIERMilitaryProgram = card("SOLDIER Military Program") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "At the beginning of combat on your turn, choose one. If you control a commander, you may choose " +
        "both instead.\n" +
        "• Create a 1/1 white Soldier creature token.\n" +
        "• Put a +1/+1 counter on each of up to two Soldiers you control."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.Modal(
            chooseCount = 2, minChooseCount = 1,
            dynamicChooseCount = DynamicAmounts.conditional(Conditions.YouControl(GameObjectFilter.Permanent.commander()), 2, 1),
            modes = listOf(
                mode("Create a Soldier token") {
                    effect = Effects.CreateToken(
                        power = 1, toughness = 1, creatureTypes = setOf("Soldier"), colors = setOf(Color.WHITE),
                        imageUri = "https://cards.scryfall.io/normal/front/c/4/c459f2ec-2aa3-44f6-999f-b1467dd4e27c.jpg?1783906142"
                    )
                },
                mode("Put a +1/+1 counter on each of up to two Soldiers") {
                    effect = Effects.Pipeline {
                        val soldiers = gather(GameObjectFilter.Permanent.youControl().withSubtype("Soldier"))
                        val chosen = chooseUpTo(2, soldiers, prompt = "Choose up to two Soldiers", useTargetingUI = true)
                        run(Effects.AddCountersToCollection(chosen, CounterType.PLUS_ONE_PLUS_ONE))
                    }
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Yoshio Sugiura"
        imageUri = "https://cards.scryfall.io/normal/front/d/d/dddad2c2-bd19-42bd-aad6-bbf23ccef269.jpg?1783906364"
        ruling("2025-06-06", "There's no extra bonus if you control more than one commander.")
        ruling("2025-06-06", "The commander you control doesn't have to be your commander.")
    }
}
