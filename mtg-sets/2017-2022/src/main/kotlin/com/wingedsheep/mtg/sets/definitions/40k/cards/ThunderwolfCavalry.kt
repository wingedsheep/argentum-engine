package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ThunderwolfCavalry = card("Thunderwolf Cavalry") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Astartes Warrior"
    power = 4
    toughness = 4
    oracleText = "First strike\n" +
        "Crushing Teeth — Whenever this creature deals combat damage to a player, put a +1/+1 counter on " +
        "each other creature you control."

    keywords(Keyword.FIRST_STRIKE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.ForEachInGroup(GroupFilter.OtherCreaturesYouControl, Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "Oleg Shekhovtsov"
        flavorText = "The practice of tracking and training Thunderwolves is a sort of initiation ritual into the upper echelons of the Wolf Guard."
        imageUri = "https://cards.scryfall.io/normal/front/3/e/3ec9bc4f-d8b8-4c68-bc4a-923b03a971cf.jpg?1783920942"
    }
}
