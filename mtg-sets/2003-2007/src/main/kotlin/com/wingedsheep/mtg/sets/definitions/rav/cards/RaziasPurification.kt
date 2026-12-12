package com.wingedsheep.mtg.sets.definitions.rav.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val RaziasPurification = card("Razia's Purification") {
    manaCost = "{4}{R}{W}"
    colorIdentity = "RW"
    typeLine = "Sorcery"
    oracleText = "Each player chooses three permanents they control, then sacrifices the rest."

    spell {
        effect = Effects.Pipeline {
            eachPlayerKeepsAndSacrificesRest(3)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "224"
        artist = "Shishizaru"
        flavorText = "Only the chosen ones are spared."
        imageUri = "https://cards.scryfall.io/normal/front/7/3/73bfefd3-bddd-47bb-92f3-9356a7bca637.jpg?1783943615"
        ruling(
            "2005-10-01",
            "If a player doesn't control three permanents, that player chooses all the permanents " +
                "they do control and doesn't sacrifice anything."
        )
        ruling(
            "2005-10-01",
            "Players choose permanents in turn order around the table, then simultaneously " +
                "sacrifice all permanents not chosen."
        )
    }
}
