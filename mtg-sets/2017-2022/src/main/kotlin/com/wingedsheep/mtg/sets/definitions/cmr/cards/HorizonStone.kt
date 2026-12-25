package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConvertEmptyingMana

val HorizonStone = card("Horizon Stone") {
    manaCost = "{5}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "If you would lose unspent mana, that mana becomes colorless instead."

    staticAbility {
        ability = ConvertEmptyingMana(color = null)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "315"
        artist = "Noah Bradley"
        flavorText = "Kruphix once dreamed that he traveled beyond the edge of the world to an unfamiliar land. Curious, he picked up a rock, and awoke to find it had followed him from the dream into reality."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6affd9c6-f7ab-488e-85fa-2a3a48383414.jpg?1783928757"
        ruling("2020-11-10", "If unspent mana you have has any restrictions or riders associated with it (for example, if it was produced by Jeweled Lotus), those restrictions or riders remain associated with that mana when it becomes colorless.")
        ruling("2020-11-10", "As long as Horizon Stone remains under your control, you'll retain unspent mana as steps and phases end, although that mana will become colorless. This means you can add mana and spend it during a future step, phase, or turn. Once Horizon Stone leaves your control, you'll have until the end of the current step or phase to spend the mana before it is lost.")
    }
}
