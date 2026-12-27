package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val NoSecretIsHiddenFromMe = card("No Secret Is Hidden from Me") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, exile cards from the top of your library until you exile a nonland card. You may cast that card without paying its mana cost. Then if you control six or more lands, repeat this process once."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val revealAndCast = Effects.Pipeline {
            val (hit, cards) = gatherUntilMatch(GameObjectFilter.Nonland)
            exile(cards)
            castOneForFree(hit)
        }
        effect = revealAndCast then Effects.If(
            Conditions.YouControlAtLeast(6, GameObjectFilter.Land),
            revealAndCast
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "349"
        artist = "Jeremy Wilson"
        imageUri = "https://cards.scryfall.io/normal/front/9/a/9a1f7e63-42b5-4b3a-9403-50766900a473.jpg?1783909547"
        ruling("2024-09-20", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2024-09-20", "If you cast a spell for another cost \"rather than pay its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, such as that of Abhorrent Oculus, those must be paid to cast the spell.")
    }
}
