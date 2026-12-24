package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val NurglesRot = card("Nurgle's Rot") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature an opponent controls\n" +
        "When enchanted creature dies, return this card to its owner's hand and you create a 1/3 black " +
        "Demon creature token named Plaguebearer of Nurgle."

    auraTarget = TargetObject(filter = TargetFilter.CreatureOpponentControls)

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self) then Effects.CreateToken(
            power = 1, toughness = 3, count = 1,
            creatureTypes = setOf("Demon"),
            colors = setOf(Color.BLACK),
            name = "Plaguebearer of Nurgle",
            imageUri = "https://cards.scryfall.io/normal/front/9/e/9e458d71-3b76-4088-93f6-b87649615f3c.jpg?1783920660"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45★"
        artist = "Roman Tishenin"
        flavorText = "Each plaguebearer is formed from the blighted soul of a mortal slain by Nurgle's Rot."
        imageUri = "https://cards.scryfall.io/normal/front/3/d/3dc5e53f-20fe-43c3-a173-d54aa5397de8.jpg?1783920917"
    }
}
