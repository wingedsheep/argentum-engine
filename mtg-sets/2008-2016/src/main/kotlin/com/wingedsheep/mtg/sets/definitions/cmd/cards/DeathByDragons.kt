package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

val DeathByDragons = card("Death by Dragons") {
    manaCost = "{4}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Each player other than target player creates a 5/5 red Dragon creature token with flying."

    spell {
        target(Targets.Player)
        effect = Effects.Pipeline {
            val others = filter(Player.ActivePlayerFirst, Conditions.Not(Conditions.PlayerIs(Player.You, Player.TargetPlayer)))
            forEachPlayer(others.asPlayers) {
                run(Effects.CreateToken(
                    power = 5,
                    toughness = 5,
                    colors = setOf(Color.RED),
                    creatureTypes = setOf("Dragon"),
                    keywords = setOf(Keyword.FLYING),
                    imageUri = "https://cards.scryfall.io/normal/front/9/9/993b3b90-74c3-479b-b3e6-3f1cd8f1da04.jpg?1783943087"
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "118"
        artist = "Austin Hsu"
        flavorText = "Suddenly, Eldo felt very alone."
        imageUri = "https://cards.scryfall.io/normal/front/2/f/2ffea759-c041-47e0-869a-a908c750a3a0.jpg?1783941210"
        ruling("2011-09-22", "If the player is an illegal target when Death by Dragons tries to resolve, it won’t resolve and none of its effects will happen. No player will put a Dragon token onto the battlefield.")
        ruling("2011-09-22", "If Death by Dragons resolves, the player who’s targeted is the only one who won’t put a Dragon token onto the battlefield.")
    }
}
