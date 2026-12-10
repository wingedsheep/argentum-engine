package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * War-Spike Changeling — Morningtide #112
 * {3}{R} · Creature — Shapeshifter · 3/3
 *
 * Changeling (This card is every creature type.)
 * {R}: This creature gains first strike until end of turn.
 */
val WarSpikeChangeling = card("War-Spike Changeling") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Shapeshifter"
    power = 3
    toughness = 3
    oracleText = "Changeling (This card is every creature type.)\n" +
        "{R}: This creature gains first strike until end of turn."

    keywords(Keyword.CHANGELING)

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.GrantKeyword(Keyword.FIRST_STRIKE, EffectTarget.Self)
        description = "{R}: This creature gains first strike until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "112"
        artist = "Mark Poole"
        flavorText = "\"Aren't there boggarts enough in Lorwyn? Couldn't it turn into a sheep? Or a " +
            "sunflower?\"\n—Olly of Goldmeadow"
        imageUri = "https://cards.scryfall.io/normal/front/9/1/917081e0-8a5f-4edc-b5e9-9a7302bb5c06.jpg?1783942781"
    }
}
