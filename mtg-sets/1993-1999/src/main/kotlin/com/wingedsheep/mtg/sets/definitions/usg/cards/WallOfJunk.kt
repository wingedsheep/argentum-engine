package com.wingedsheep.mtg.sets.definitions.usg.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WallOfJunk = card("Wall of Junk") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Wall"
    power = 0
    toughness = 7
    oracleText = "Defender (This creature can't attack.)\n" +
        "When this creature blocks, return it to its owner's hand at end of combat. (Return it only if " +
        "it's on the battlefield.)"

    keywords(Keyword.DEFENDER)

    triggeredAbility {
        trigger = Triggers.self.blocks()
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.ReturnToHand(EffectTarget.Self))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "315"
        artist = "Adam Rex"
        flavorText = "Urza saw the wall and realized that even if he tore every Phyrexian to pieces, they would still resist him."
        imageUri = "https://cards.scryfall.io/normal/front/c/d/cd3f88b3-9796-4d4d-af8b-543f0d280e77.jpg?1783946301"
        ruling("2004-10-04", "It only returns to owner's hand if it is still on the battlefield at end of combat.")
    }
}
