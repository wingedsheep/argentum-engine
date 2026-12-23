package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FalseDemise = card("False Demise") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "When enchanted creature dies, return that card to the battlefield under your control."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.PutOntoBattlefieldFromGraveyard(EffectTarget.TriggeringEntity, underYourControl = true)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "27a"
        artist = "Randy Gallegos"
        flavorText = "\"Far too many of our missing 'dead' seem to be turning up in Varchild's ranks!\"\n—King Darien of Kjeldor"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69773e2b-bfee-449d-b8e8-5646442f5487.jpg?1783947195"
    }
}
