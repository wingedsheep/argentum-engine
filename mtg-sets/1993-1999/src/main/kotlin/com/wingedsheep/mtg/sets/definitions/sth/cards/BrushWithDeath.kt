package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility

val BrushWithDeath = card("Brush with Death") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "Buyback {2}{B}{B} (You may pay an additional {2}{B}{B} as you cast this spell. If you do, put " +
        "this card into your hand as it resolves.)\n" +
        "Target opponent loses 2 life. You gain 2 life."

    keywordAbility(KeywordAbility.buyback("{2}{B}{B}"))

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.LoseLife(2, t) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "52"
        artist = "Stephen Daniele"
        imageUri = "https://cards.scryfall.io/normal/front/0/4/04013bc6-7774-400b-a6af-de755b4c324d.jpg?1783946564"
    }
}
