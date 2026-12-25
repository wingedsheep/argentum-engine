package com.wingedsheep.mtg.sets.definitions.tdc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val TranscendentDragon = card("Transcendent Dragon") {
    manaCost = "{4}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Dragon"
    power = 4
    toughness = 3
    oracleText = "Flash\n" +
        "Flying\n" +
        "When this creature enters, if you cast it, counter target spell. If that spell is countered this " +
        "way, exile it instead of putting it into its owner's graveyard, then you may cast it without " +
        "paying its mana cost."

    keywords(Keyword.FLASH, Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        interveningIf = Conditions.YouCastIt()
        target(TargetFilter.SpellOnStack)
        effect = Effects.Pipeline {
            val countered = runStoringCollection { Effects.CounterSpellToExile(storeCounteredAs = it) }
            castOneForFree(countered)
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "22"
        artist = "Diego Gisbert"
        imageUri = "https://cards.scryfall.io/normal/front/3/c/3c9a4205-eda8-4858-9d46-2428058c94fc.jpg?1783907181"
        ruling("2025-04-04", "If a spell has {X} in its mana cost, you must choose 0 as the value of X when casting it without paying its mana cost.")
        ruling("2025-04-04", "If you wish to cast the exiled card, you do so as part of the resolution of Transcendent Dragon’s last ability. You can’t wait to cast it later. Timing permissions based on the card’s type are ignored.")
        ruling("2025-04-04", "If you cast a spell “without paying its mana cost,” you can’t choose to cast it for any alternative costs. You can, however, pay additional costs, such as kicker costs. If the spell has any mandatory additional costs those must be paid to cast the spell.")
    }
}
