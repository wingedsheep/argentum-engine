package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.CardType
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.EntersWithCharacteristics
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CyberConversion = card("Cyber Conversion") {
    manaCost = "{U}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Turn target creature face down. It's a 2/2 Cyberman artifact creature."

    spell {
        val t = target(TargetFilter.Creature)
        effect = Effects.TurnFaceDown(
            t, EntersWithCharacteristics(addedCardTypes = setOf(CardType.ARTIFACT), addedSubtypes = setOf(Subtype("Cyberman")))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "38"
        artist = "Eddie Schillo"
        flavorText = "\"Do not fear. We will take your fear from you. You will be like us.\""
        imageUri = "https://cards.scryfall.io/normal/front/e/4/e4ce5aa7-70cb-4ab2-9a25-4363aa2b370f.jpg?1783914673"
        ruling("2023-10-13", "Double-faced permanents that are already on the battlefield can't be turned face down this way. However, a double-faced card can be put onto the battlefield face down from another zone this way.")
        ruling("2023-10-13", "Each creature turned face down this way or put onto the battlefield this way is a 2/2 Cyberman artifact creature with no name and no color.")
        ruling("2023-10-13", "If, for any reason, the face-down creature is turned face up, the effect making it a Cyberman ends. It will be whatever is printed on the card.")
        ruling("2023-10-13", "The player who controls a face-down permanent may look at it at any time. Notably, if the cards were put on the battlefield face down from another player's library, the player that owns them does not get to look at those cards.")
        ruling("2023-10-13", "If the face-down card has a morph ability, its controller may turn it face up by paying the associated morph cost.")
    }
}
