package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RousingOfSouls = card("Rousing of Souls") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Sorcery"
    oracleText = "Parley — Each player reveals the top card of their library. For each nonland card revealed this way, you create a 1/1 white Spirit creature token with flying. Then each player draws a card."

    spell {
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.Each) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val nonlands = filter(cards, GameObjectFilter.Nonland)
            run(Effects.CreateToken(
                power = 1, toughness = 1,
                colors = setOf(Color.WHITE), creatureTypes = setOf("Spirit"),
                count = nonlands.count,
                keywords = setOf(Keyword.FLYING)
            ))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "19"
        artist = "Jeff Simpson"
        flavorText = "\"We remember. We rise.\""
        imageUri = "https://cards.scryfall.io/normal/front/1/b/1b7a47cc-9311-4f92-b19c-8956db5f2b5f.jpg?1783939377"
        ruling("2014-05-29", "Except in some very rare cases, the card each player draws will be the card revealed from the top of their library.")
    }
}
