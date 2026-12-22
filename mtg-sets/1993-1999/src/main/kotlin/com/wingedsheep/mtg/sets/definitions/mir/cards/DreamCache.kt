package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.EffectChoice

val DreamCache = card("Dream Cache") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Sorcery"
    oracleText = "Draw three cards, then put two cards from your hand both on top of your library or both on the " +
        "bottom of your library."

    spell {
        effect = Effects.DrawCards(3) then Effects.ChooseAction(
            listOf(
                EffectChoice("Put both on top", Effects.Pipeline {
                    toLibraryTop(chooseExactly(2, gather(CardSource.FromZone(Zone.HAND))))
                }),
                EffectChoice("Put both on the bottom", Effects.Pipeline {
                    toLibraryBottom(chooseExactly(2, gather(CardSource.FromZone(Zone.HAND))))
                })
            )
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "62"
        artist = "D. Alexander Gregory"
        flavorText = "Dreams' riches are easily spent.\n—Suq'Ata adage"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b599422e-5f78-4d4f-bc67-684caf69458f.jpg?1783947111"
    }
}
