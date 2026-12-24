package com.wingedsheep.mtg.sets.definitions.trc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GnarlingTarg = card("Gnarling Targ") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Boar"
    power = 4
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever you attack, Klingons and Warriors you control get +2/+0 and gain trample until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.attacks()
        effect = Effects.ForEachInGroup(GroupFilter((GameObjectFilter.Creature.youControl().withSubtype("Klingon") or GameObjectFilter.Creature.youControl().withSubtype("Warrior"))), Effects.ModifyStats(2, 0, EffectTarget.IterationEntity) then Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Borja Pindado"
        flavorText = "The Klingon pet of choice eagerly bites the hand that feeds it, teaching children to be wary and quick."
        imageUri = "https://cards.scryfall.io/normal/front/8/8/88d3aa36-0eb2-4b53-8384-9d8f309c4911.jpg?1793197024"
    }
}
