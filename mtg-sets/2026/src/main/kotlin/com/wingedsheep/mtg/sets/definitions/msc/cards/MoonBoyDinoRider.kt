package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CostModification
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifySpellCost
import com.wingedsheep.sdk.scripting.SpellCostTarget
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MoonBoyDinoRider = card("Moon-Boy, Dino Rider") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Legendary Creature — Ape Human"
    power = 2
    toughness = 2
    oracleText = "Dinosaur spells you cast cost {1} less to cast.\n" +
        "Whenever Moon-Boy attacks while you control a Dinosaur, Moon-Boy gets +1/+1 until end of turn."

    staticAbility {
        ability = ModifySpellCost(
            target = SpellCostTarget.YouCast(GameObjectFilter.Any.withSubtype("Dinosaur")),
            modification = CostModification.ReduceGeneric(1)
        )
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        triggerRestriction = Conditions.YouControl(GameObjectFilter.Permanent.withSubtype("Dinosaur"))
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "563"
        artist = "Wero Gallo"
        flavorText = "\"To have such a brother is to be filled with pride!\""
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3ee8468-3780-4887-8586-eaf418a95a21.jpg?1783903095"
    }
}
