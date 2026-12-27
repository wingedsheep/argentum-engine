package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.ofChosenCardTypeFromVariable
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.OptionType

val VigeanIntuition = card("Vigean Intuition") {
    manaCost = "{3}{G}{U}"
    colorIdentity = "GU"
    typeLine = "Instant"
    oracleText = "Choose a card type, then reveal the top four cards of your library. Put all cards of the " +
        "chosen type revealed this way into your hand and the rest into your graveyard. (Artifact, battle, " +
        "creature, enchantment, instant, kindred, land, planeswalker, and sorcery are card types.)"

    spell {
        effect = Effects.Pipeline {
            val type = chooseOption(OptionType.CARD_TYPE)
            run(
                Patterns.Library.revealTopPutAllMatchingToHand(
                    count = 4,
                    filter = GameObjectFilter.Any.ofChosenCardTypeFromVariable(type),
                    restDestination = CardDestination.ToZone(Zone.GRAVEYARD),
                    restOrder = CardOrder.Preserve,
                )
            )
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "136"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/b/e/be493737-0457-447b-802b-043d7a77f389.jpg?1783943392"
    }
}
