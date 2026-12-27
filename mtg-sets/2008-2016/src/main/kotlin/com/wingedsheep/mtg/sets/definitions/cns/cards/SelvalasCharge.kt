package com.wingedsheep.mtg.sets.definitions.cns.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SelvalasCharge = card("Selvala's Charge") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Parley — Each player reveals the top card of their library. For each nonland card revealed this way, you create a 3/3 green Elephant creature token. Then each player draws a card."

    spell {
        effect = Effects.Pipeline {
            val cards = collectFrom(Player.Each) {
                gather(CardSource.TopOfLibrary(1), revealed = true)
            }
            val nonlands = filter(cards, GameObjectFilter.Nonland)
            run(Effects.CreateToken(
                power = 3, toughness = 3,
                colors = setOf(Color.GREEN), creatureTypes = setOf("Elephant"),
                count = nonlands.count
            ))
            run(Effects.DrawCards(1, EffectTarget.PlayerRef(Player.Each)))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "39"
        artist = "Dan Murayama Scott"
        flavorText = "Selvala's arrival never goes unnoticed."
        imageUri = "https://cards.scryfall.io/normal/front/4/2/426b63f9-5788-45d2-b934-1579320bc775.jpg?1783939373"
        ruling("2014-05-29", "Except in some very rare cases, the card each player draws will be the card revealed from the top of their library.")
    }
}
