package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Mirozel = card("Mirozel") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Illusion"
    power = 2
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature becomes the target of a spell or ability, return this creature to its owner's " +
        "hand."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "41"
        artist = "Jim Nelson"
        flavorText = "The mirozels are the only stars in Rath's opaque skies."
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16417e94-e33f-4ed4-bb3e-52f29f7d441b.jpg?1783946522"
        ruling("2004-10-04", "Triggers on a spell or ability being changed to target this card.")
        ruling("2004-10-04", "Triggers on any spell or ability being announced which targets this card. This means it returns to owner’s hand before that spell resolves.")
    }
}
