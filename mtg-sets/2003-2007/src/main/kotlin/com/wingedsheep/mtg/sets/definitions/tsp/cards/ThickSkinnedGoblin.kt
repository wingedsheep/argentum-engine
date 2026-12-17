package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.FreeKeywordCosts
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Thick-Skinned Goblin
 * {1}{R}
 * Creature — Goblin Shaman
 * 2/1
 * You may pay {0} rather than pay the echo cost for permanents you control.
 * {R}: This creature gains protection from red until end of turn.
 */
val ThickSkinnedGoblin = card("Thick-Skinned Goblin") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Shaman"
    power = 2
    toughness = 1
    oracleText = "You may pay {0} rather than pay the echo cost for permanents you control.\n" +
        "{R}: This creature gains protection from red until end of turn."

    staticAbility {
        ability = FreeKeywordCosts(Keyword.ECHO)
    }

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.GrantProtectionFromColor(Color.RED, EffectTarget.Self)
        description = "{R}: This creature gains protection from red until end of turn."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "182"
        artist = "Ralph Horsley"
        flavorText = "The shaman of the tribe is responsible for keeping track of all its treasures, including angry pets and cursed lamps of fiery doom."
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5b1a82da-ae5c-4f3d-8aa0-4bd3de7bf0b6.jpg?1783943215"
    }
}
