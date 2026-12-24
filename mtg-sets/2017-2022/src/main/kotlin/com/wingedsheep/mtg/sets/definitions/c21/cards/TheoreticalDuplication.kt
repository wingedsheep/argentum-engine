package com.wingedsheep.mtg.sets.definitions.c21.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheoreticalDuplication = card("Theoretical Duplication") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Whenever a nontoken creature an opponent controls enters this turn, create a token that's a copy " +
        "of that creature."

    spell {
        effect = Effects.CreateDelayedTrigger(
            trigger = Triggers.a(GameObjectFilter.Creature.nontoken().opponentControls()).enters(),
            effect = Effects.CreateTokenCopyOfTarget(EffectTarget.TriggeringEntity),
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "34"
        artist = "Anna Christenson"
        flavorText = "\"You made it asymmetrical just to annoy me, didn't you?\"\n—Imbraham, Quandrix dean"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/1575a14e-fa70-44f0-8384-95cb90031337.jpg?1783927601"
    }
}
