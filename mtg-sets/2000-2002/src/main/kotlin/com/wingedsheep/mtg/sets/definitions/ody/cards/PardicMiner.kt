package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val PardicMiner = card("Pardic Miner") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dwarf"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Target player can't play lands this turn."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val t = target(Targets.Player)
        effect = Effects.CantPlayLandsThisTurn(t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "212"
        artist = "Tony Szczudlo"
        flavorText = "\"Punch and drag, Toss the slag, Sift the soil, Leave the spoil.\""
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a734abe-7bfd-4153-be2d-1c289fb60996.jpg?1783945226"
        ruling("2004-10-04", "The ability won’t stop lands from being put onto the battlefield by a spell or ability.")
        ruling("2004-10-04", "The ability won’t stop players from activating the abilities of lands. It only stops land cards from being played.")
    }
}
