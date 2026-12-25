package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetChooser

val MoggAssassin = card("Mogg Assassin") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Assassin"
    power = 2
    toughness = 1
    oracleText = "{T}: You choose target creature an opponent controls, and that opponent chooses target creature. " +
        "Flip a coin. If you win the flip, destroy the creature you chose. If you lose the flip, destroy " +
        "the creature your opponent chose."

    activatedAbility {
        cost = Costs.Tap
        val theirs = target(TargetFilter.CreatureOpponentControls)
        val chosen = target(TargetFilter.Creature, chooser = TargetChooser.OpponentControllingFirstTarget)
        effect = Effects.FlipCoin(wonEffect = Effects.Destroy(theirs), lostEffect = Effects.Destroy(chosen))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "88"
        artist = "Dermot Power"
        imageUri = "https://cards.scryfall.io/normal/front/1/1/1124725d-e643-43a1-873e-255636c7f334.jpg?1783946511"
        ruling("2004-10-04", "You and your opponent both pick the target creatures on announcing, which is before the coin is flipped. You pick first.")
    }
}
