package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ofChosenCardTypeFromVariable
import com.wingedsheep.sdk.dsl.times
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.OptionType

val FertileImagination = card("Fertile Imagination") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Sorcery"
    oracleText = "Choose a card type. Target opponent reveals their hand. Create two 1/1 green Saproling creature " +
        "tokens for each card of the chosen type revealed this way. (Artifact, battle, creature, enchantment, " +
        "instant, kindred, land, planeswalker, and sorcery are card types.)"

    spell {
        val t = target(Targets.Opponent)
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CARD_TYPE)
            val hand = gather(CardSource.FromZone(Zone.HAND, t.asPlayer), revealed = true)
            val matches = filter(hand, GameObjectFilter.Any.ofChosenCardTypeFromVariable(type))
            run(
                Effects.CreateToken(
                    count = matches.count * 2,
                    power = 1,
                    toughness = 1,
                    colors = setOf(Color.GREEN),
                    creatureTypes = setOf("Saproling")
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "84"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/e/5/e5c879af-a092-4cc4-a53d-760553d94864.jpg?1783943414"
    }
}
