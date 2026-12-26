package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Cowardice = card("Cowardice") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature becomes the target of a spell or ability, return that creature to its owner's " +
        "hand. (It won't be affected by the spell or ability.)"

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).becomesTarget()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "70"
        artist = "Scott M. Fischer"
        flavorText = "Gerrard was the Mercadian soldiers' greatest hero; they followed him blindly. When he left, they stumbled around blindly."
        imageUri = "https://cards.scryfall.io/normal/front/d/2/d2e46d3d-7c7f-487f-8cc6-078b17c113a0.jpg?1783945968"
    }
}
