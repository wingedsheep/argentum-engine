package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val FightForTheThrone = card("Fight for the Throne") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Instant"
    oracleText = "Put a +1/+1 counter on target creature you control. Then it fights target creature an opponent " +
        "controls. When the creature an opponent controls dies this turn, if you control your commander, " +
        "you become the monarch."

    spell {
        val fighter = target(TargetFilter.CreatureYouControl)
        val enemy = target(TargetFilter.CreatureOpponentControls)
        effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, fighter) then
            Effects.CreateDelayedTrigger(
                trigger = Triggers.self.dies(),
                watchedTarget = enemy,
                effect = Effects.If(Conditions.YouControl(GameObjectFilter.Permanent.commander().ownedByYou()), Effects.BecomeMonarch())
            ) then Effects.Fight(fighter, enemy)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "65"
        artist = "Le Vuong"
        flavorText = "\"Let it end where it began, at Warrior Falls.\"\n—T'Challa, the Black Panther"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6da747ef-4d8f-49a2-8682-52ab87e6ad6e.jpg?1796744819"
    }
}
