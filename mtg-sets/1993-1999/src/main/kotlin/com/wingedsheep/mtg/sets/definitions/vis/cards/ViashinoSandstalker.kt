package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ViashinoSandstalker = card("Viashino Sandstalker") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard Warrior"
    power = 4
    toughness = 2
    oracleText = "Haste (This creature can attack and {T} as soon as it comes under your control.)\n" +
        "At the beginning of the end step, return this creature to its owner's hand. (Return it only if " +
        "it's on the battlefield.)"

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.anyPlayer.beginningOf(Step.END)
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "100"
        artist = "Andrew Robinson"
        flavorText = "\"Some believe Sandstalkers to be illusions; those with scars know better.\"\n—*Zhalfirin Guide to the Desert*"
        imageUri = "https://cards.scryfall.io/normal/front/0/1/01770e13-ebd4-4c83-9e72-99374239a63d.jpg?1783946984"
        ruling("2004-10-04", "It is returned to its owner’s hand at the end of any turn in which it is on the battlefield.")
    }
}
