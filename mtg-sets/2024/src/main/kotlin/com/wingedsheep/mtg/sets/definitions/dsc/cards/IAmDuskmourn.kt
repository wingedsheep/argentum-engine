package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.VariantEffects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val IAmDuskmourn = card("I Am Duskmourn") {
    colorIdentity = ""
    typeLine = "Ongoing Scheme"
    oracleText = "(An ongoing scheme remains face up until it's abandoned.)\nAt the beginning of your end step, you may cast a spell from your hand without paying its mana cost. If you do, abandon this scheme."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.Pipeline {
            val cast = castSpellsForFreeTracked(gather(Zone.HAND), maxCasts = 1)
            ifNotEmpty(cast) { run(VariantEffects.abandonScheme()) }
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "334"
        artist = "Liiga Smilshkalne"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe69d226-ded2-43b3-aa37-b311f97199c5.jpg?1783909556"
        ruling("2024-09-20", "If you cast a spell for another cost \"rather than pay its mana cost,\" you can't choose to cast it for any alternative costs. You can, however, pay additional costs. If the spell has any mandatory additional costs, such as that of Abhorrent Oculus, those must be paid to cast the spell.")
        ruling("2024-09-20", "You choose whether to cast the spell as I Am Duskmourn's ability resolves. If you do, you do so as part of the resolution of the ability. Timing restrictions based on the card's types are ignored.")
        ruling("2024-09-20", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
    }
}
