package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.teamwork
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

val CrossoverCollaboration = card("Crossover Collaboration") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Instant"
    oracleText = "Teamwork 2 (As an additional cost to cast this spell, you may tap any number of creatures you " +
        "control with total power 2 or more.)\n" +
        "Exile the top two cards of your library. Until the end of your next turn, you may play those " +
        "cards. If this spell was cast using teamwork, create a Treasure token. (It's an artifact with " +
        "\"{T}, Sacrifice this token: Add one mana of any color.\")"

    teamwork(2)

    spell {
        effect = Patterns.Exile.impulse(2, MayPlayExpiry.UntilEndOfNextTurn) then
            Effects.If(Conditions.TeamworkWasPaid, Effects.CreateTreasure())
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "684"
        artist = "Lee Woo-chul"
        imageUri = "https://cards.scryfall.io/normal/front/1/d/1d632bef-ee93-4690-9c6d-07f70d18572a.jpg?1783903051"
    }
}
