package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Windscouter = card("Windscouter") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Scout"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature attacks or blocks, return it to its owner's hand at end of combat. (Return it " +
        "only if it's on the battlefield.)"

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.attacks(), Triggers.self.blocks())
        effect = Effects.CreateDelayedTrigger(
            step = Step.END_COMBAT,
            effect = Effects.ReturnToHand(EffectTarget.Self)
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "53"
        artist = "Brian Snõddy"
        flavorText = "These nimble ships were designed for hit-and-run tactics."
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bb70925a-4bef-4067-a1d7-79114aff5847.jpg?1783945787"
    }
}
