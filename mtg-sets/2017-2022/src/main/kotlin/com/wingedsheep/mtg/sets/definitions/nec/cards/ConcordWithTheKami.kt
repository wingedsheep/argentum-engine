package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ConcordWithTheKami = card("Concord with the Kami") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "At the beginning of your end step, choose one or more —\n" +
        "• Put a +1/+1 counter on target creature with a counter on it.\n" +
        "• Draw a card if you control an enchanted creature.\n" +
        "• Create a 1/1 colorless Spirit creature token if you control an equipped creature."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = ModalEffect(
            chooseCount = 3, minChooseCount = 1,
            modes = listOf(
                mode("Put a +1/+1 counter on target creature with a counter on it") {
                    val creature = target(TargetFilter(GameObjectFilter.Creature.withAnyCounter()))
                    effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, creature)
                },
                mode("Draw a card if you control an enchanted creature") {
                    effect = Effects.If(Conditions.YouControl(GameObjectFilter.Creature.enchanted()), Effects.DrawCards(1))
                },
                mode("Create a Spirit if you control an equipped creature") {
                    effect = Effects.If(
                        Conditions.YouControl(GameObjectFilter.Creature.equipped()),
                        Effects.CreateToken(power = 1, toughness = 1, creatureTypes = setOf("Spirit"), imageUri = "https://cards.scryfall.io/normal/front/c/a/ca20548f-6324-4858-adbe-87303ff1ca52.jpg?1783923715")
                    )
                }
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "25"
        artist = "Marta Nael"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3e38dec-178b-497a-bfbd-371905690a39.jpg?1783923990"
        ruling("2022-02-18", "You cannot choose the first mode unless you have a legal target for it. You may choose the second and third mode even if you don't have an enchanted or equipped creature at the time this ability triggers.")
        ruling("2022-02-18", "If you choose the first mode, and the target creature becomes an illegal target by the time the ability tries to resolve, the ability won't resolve and none of its effects will happen, even if you chose other modes.")
    }
}
