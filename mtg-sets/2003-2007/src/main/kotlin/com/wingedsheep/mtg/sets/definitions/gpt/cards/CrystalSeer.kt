package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val CrystalSeer = card("Crystal Seer") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Vedalken Wizard"
    power = 2
    toughness = 2
    oracleText = "When this creature enters, look at the top four cards of your library, then put them back in any order.\n" +
        "{4}{U}: Return this creature to its owner's hand."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Patterns.Library.lookAtTopAndReorder(4)
    }

    activatedAbility {
        cost = Costs.Mana("{4}{U}")
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Glen Angus"
        flavorText = "\"Surprise is a useless, untidy emotion—the plaything of goblins and fools.\""
        imageUri = "https://cards.scryfall.io/normal/front/5/4/549ed5bd-da29-4cd4-893e-9e53e33a8557.jpg"
    }
}
