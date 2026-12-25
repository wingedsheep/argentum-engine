package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val CouncilsJudgment = card("Council's Judgment") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Will of the council — Starting with you, each player votes for a nonland permanent you don't " +
        "control. Exile each permanent with the most votes or tied for most votes."

    spell {
        effect = Effects.Pipeline {
            val candidates = gather(GameObjectFilter.NonlandPermanent.youDontControl())
            exile(vote(candidates))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "16"
        artist = "Kev Walker"
        flavorText = "When its power is threatened, the council speaks with a unified voice."
        imageUri = "https://cards.scryfall.io/normal/front/1/7/17f28b16-da65-41a8-ba4f-f1c5e104aad6.jpg?1783939378"
        ruling("2020-08-07", "Because the votes are cast in turn order, each player will know the votes of players who voted beforehand.")
        ruling("2020-08-07", "None of the candidate permanents are targeted. Players may vote for a permanent with protection from white, for example.")
        ruling("2020-08-07", "Players can't do anything after they finishing voting but before the \"winning\" permanent or permanents are exiled.")
        ruling("2020-08-07", "In the unusual case that no permanents have any votes, nothing is exiled.")
        ruling("2020-08-07", "No player votes until the spell or ability resolves. Any responses to that spell or ability must be made without knowing the outcome of the vote.")
        ruling("2020-08-07", "Each player must vote for one of the candidate permanents. They can't abstain.")
    }
}
