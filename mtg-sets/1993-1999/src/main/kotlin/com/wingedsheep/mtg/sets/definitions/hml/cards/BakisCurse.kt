package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.AttachmentKind
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val BakisCurse = card("Baki's Curse") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Baki's Curse deals 2 damage to each creature for each Aura attached to that creature."

    spell {
        val creature = EffectTarget.IterationEntity
        val auras = DynamicAmounts.propertyOf(creature, EntityNumericProperty.AttachmentCount(AttachmentKind.AURA))
        effect = Effects.ForEachInGroup(GroupFilter.AllCreatures, Effects.DealDamage(auras * 2, creature))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Nicola Leonard"
        flavorText = "\"Those who fling spells too quickly should have reason to regret it.\"\n—Baki, Wizard Attendant"
        imageUri = "https://cards.scryfall.io/normal/front/e/3/e3261b4c-7963-4ca0-875d-77b7c8571b3f.jpg?1783947298"
    }
}
