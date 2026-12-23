package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter

val Taniwha = card("Taniwha") {
    manaCost = "{3}{U}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Serpent"
    power = 7
    toughness = 7
    oracleText = "Trample\n" +
        "Phasing (This phases in or out before you untap during each of your untap steps. While it's " +
        "phased out, it's treated as though it doesn't exist.)\n" +
        "At the beginning of your upkeep, all lands you control phase out. (They phase in before you untap " +
        "during your next untap step.)"

    keywords(Keyword.TRAMPLE, Keyword.PHASING)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        effect = Effects.Pipeline {
            val lands = gather(GameObjectFilter.Land.youControl())
            run(Effects.PhaseOutCollection(lands))
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "95"
        artist = "Ian Miller"
        flavorText = "\"Taniwha rolls in its sleep, and the land is awash with the waves.\"\n—Poetics of Hanan"
        imageUri = "https://cards.scryfall.io/normal/front/7/2/72d12315-4220-470d-9628-b9a3ea904ca7.jpg?1783947101"
    }
}
