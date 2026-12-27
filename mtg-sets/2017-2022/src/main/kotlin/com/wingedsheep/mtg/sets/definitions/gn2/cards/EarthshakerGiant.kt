package com.wingedsheep.mtg.sets.definitions.gn2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EarthshakerGiant = card("Earthshaker Giant") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Giant Druid"
    power = 6
    toughness = 6
    oracleText = "Trample\n" +
        "When this creature enters, other creatures you control get +3/+3 and gain trample until end of turn."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.youControl(), excludeSelf = true),
            Effects.ModifyStats(3, 3, EffectTarget.IterationEntity) then
                Effects.GrantKeyword(Keyword.TRAMPLE, EffectTarget.IterationEntity)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "5"
        artist = "Milivoj Ćeran"
        flavorText = "\"Come, my wild children. Let's give the interlopers a woodland welcome.\""
        imageUri = "https://cards.scryfall.io/normal/front/d/b/dbcdbf7a-9294-47ad-9f93-c16b78c7463a.jpg?1783931668"
    }
}
