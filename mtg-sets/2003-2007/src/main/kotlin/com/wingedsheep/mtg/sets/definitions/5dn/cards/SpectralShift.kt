package com.wingedsheep.mtg.sets.definitions.`5dn`.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.entwine
import com.wingedsheep.sdk.dsl.entwineModal
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.TextWordCategory
import com.wingedsheep.sdk.scripting.targets.TargetSpellOrPermanent

val SpectralShift = card("Spectral Shift") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Choose one —\n" +
        "• Change the text of target spell or permanent by replacing all instances of one basic land type " +
        "with another. (This effect lasts indefinitely.)\n" +
        "• Change the text of target spell or permanent by replacing all instances of one color word with " +
        "another. (This effect lasts indefinitely.)\n" +
        "Entwine {2} (Choose both if you pay the entwine cost.)"

    entwine("{2}")

    spell {
        entwineModal {
            mode("Replace a basic land type on target spell or permanent") {
                val subject = target(TargetSpellOrPermanent())
                effect = Effects.ChangeWordInText(
                    setOf(TextWordCategory.BASIC_LAND_TYPE), subject, Duration.Permanent
                )
            }
            mode("Replace a color word on target spell or permanent") {
                val subject = target(TargetSpellOrPermanent())
                effect = Effects.ChangeWordInText(
                    setOf(TextWordCategory.COLOR_WORD), subject, Duration.Permanent
                )
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1a3f75d-9a79-4c16-8f50-43a18add4579.jpg?1783944402"
        ruling("2005-04-01", "Because of updated targeting rulings, it’s possible to target the same spell or permanent with both abilities when cast with Entwine.")
    }
}
