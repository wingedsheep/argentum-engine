package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Norin the Wary
 * {R}
 * Legendary Creature — Human Warrior
 * 2/1
 * When a player casts a spell or a creature attacks, exile Norin. Return it to the battlefield
 * under its owner's control at the beginning of the next end step.
 */
val NorinTheWary = card("Norin the Wary") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Warrior"
    power = 2
    toughness = 1
    oracleText = "When a player casts a spell or a creature attacks, exile Norin. Return it to the battlefield " +
        "under its owner's control at the beginning of the next end step."

    triggeredAbility {
        trigger = Triggers.or(Triggers.anyPlayer.casts(), Triggers.a().attacks())
        effect = Patterns.Exile.exileUntilEndStep(EffectTarget.Self)
        description = "When a player casts a spell or a creature attacks, exile Norin. Return it to the " +
            "battlefield under its owner's control at the beginning of the next end step."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "171"
        artist = "Heather Hudson"
        flavorText = "\"I have a bad feeling about this.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/6/f61ea59a-1db0-4e6b-bcde-19787c76a49b.jpg?1783943219"
        ruling("2006-09-25", "Norin the Wary will be exiled if it attacks.")
    }
}
