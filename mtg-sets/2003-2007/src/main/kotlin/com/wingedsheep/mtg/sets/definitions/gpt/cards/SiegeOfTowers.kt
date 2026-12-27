package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val SiegeOfTowers = card("Siege of Towers") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Replicate {1}{R} (When you cast this spell, copy it for each time you paid its replicate cost. You may choose new targets for the copies.)\n" +
        "Target Mountain becomes a 3/1 creature. It's still a land."

    keywordAbility(KeywordAbility.replicate("{1}{R}"))

    spell {
        val mountain = target(TargetFilter(GameObjectFilter.Land.withSubtype("Mountain")))
        effect = Effects.AnimateLand(mountain, power = 3, toughness = 1, duration = Duration.Permanent)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "76"
        artist = "Anthony S. Waters"
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4db24da9-8901-4e2d-9565-39ce1b7639c9.jpg"
        ruling("2006-02-01", "The Mountain will remain a creature for the rest of the game. It doesn't have a creature type.")
        ruling("2008-08-01", "A noncreature permanent that turns into a creature can attack, and its {T} abilities can be activated, only if its controller has continuously controlled that permanent since the beginning of their most recent turn. It doesn't matter how long the permanent has been a creature.")
        ruling("2024-01-12", "The copies that replicate creates are created on the stack, so they're not \"cast.\" Abilities that trigger when a player casts a spell won't trigger.")
    }
}
