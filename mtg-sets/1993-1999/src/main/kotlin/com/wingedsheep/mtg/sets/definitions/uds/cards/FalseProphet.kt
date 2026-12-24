package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FalseProphet = card("False Prophet") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 2
    toughness = 2
    oracleText = "When this creature dies, exile all creatures."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.Move(EffectTarget.IterationEntity, Zone.EXILE))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "6"
        artist = "Eric Peterson"
        flavorText = "\"You lived for Serra's love. Will you not die for it?\""
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fcb46d3-1ddf-4e3b-9ac7-a3fee49f04c6.jpg?1783946085"
        ruling("2004-10-04", "False Prophet only exiles creatures, which means only creature permanents which are on the battlefield. It won’t exile itself since it is already in the graveyard.")
    }
}
