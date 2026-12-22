package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val CrystalGolem = card("Crystal Golem") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Golem"
    power = 3
    toughness = 3
    oracleText = "At the beginning of your end step, this creature phases out. (While it's phased out, it's treated " +
        "as though it doesn't exist. It phases in before you untap during your next untap step.)"

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.PhaseOut()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "298"
        artist = "Mike Dringenberg"
        flavorText = "\"Once, a wealthy king commissioned an artificial creature to be crafted from the royal treasury, thinking it a clever ploy to have the jewels guard themselves.\"\n—Azeworai, \"The Golem's Wish\""
        imageUri = "https://cards.scryfall.io/normal/front/4/b/4b1d3280-f3e1-42ea-93e1-dbab7336fb73.jpg?1783947043"
    }
}
