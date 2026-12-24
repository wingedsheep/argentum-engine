package com.wingedsheep.mtg.sets.definitions.ncc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormOfForms = card("Storm of Forms") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "When you cast this spell, copy it for each kind of counter among permanents you control. You may " +
        "choose new targets for the copies.\n" +
        "Return target nonland permanent to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.CopyTargetSpell(EffectTarget.Self, copies = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent).distinctCounterTypes())
    }

    spell {
        val t = target(TargetFilter.NonlandPermanent)
        effect = Effects.ReturnToHand(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "32"
        artist = "Campbell White"
        flavorText = "Beware the fine print."
        imageUri = "https://cards.scryfall.io/normal/front/5/f/5fab4f0d-006d-4a94-80ba-924f19b42f63.jpg?1783923367"
    }
}
