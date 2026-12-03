package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val LoseFocus = card("Lose Focus") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Replicate {U} (When you cast this spell, copy it for each time you paid its replicate cost. " +
        "You may choose new targets for the copies.)\n" +
        "Counter target spell unless its controller pays {2}."

    keywordAbility(KeywordAbility.replicate("{U}"))

    spell {
        target(TargetFilter.SpellOnStack)
        effect = Effects.CounterUnlessPays("{2}")
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "49"
        artist = "Martina Fačková"
        flavorText = "The spell wavered, caught on the tip of his tongue and at the edge of his awareness."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/985bdb0c-ce6c-4506-8163-76f3b2fdf5fb.jpg?1792506017"
        ruling(
            "2021-06-18",
            "As the replicate triggered ability resolves, you'll copy Lose Focus for each time you paid its " +
                "replicate cost, even if the original spell is no longer on the stack at that time (perhaps " +
                "because it was countered)."
        )
        ruling(
            "2021-06-18",
            "The copies that replicate creates are created on the stack, so they're not \"cast.\" Abilities " +
                "that trigger when a player casts a spell won't trigger."
        )
    }
}
