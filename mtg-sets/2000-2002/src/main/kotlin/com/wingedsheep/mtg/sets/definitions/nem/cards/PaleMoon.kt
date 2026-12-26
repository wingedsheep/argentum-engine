package com.wingedsheep.mtg.sets.definitions.nem.cards

import com.wingedsheep.sdk.core.ManaSymbol
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ReplaceLandManaColor
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PaleMoon = card("Pale Moon") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Instant"
    oracleText = "Until end of turn, if a player taps a nonbasic land for mana, it produces colorless mana instead " +
        "of any other type."

    spell {
        effect = Effects.GrantStaticAbility(
            ability = ReplaceLandManaColor(GameObjectFilter.Land.nonbasic(), produces = ManaSymbol.Colorless),
            target = EffectTarget.Controller,
            gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "36"
        artist = "Pete Venters"
        flavorText = "Denizens of Rath had never seen the moon before. It was a symbol of change, not constancy."
        imageUri = "https://cards.scryfall.io/normal/front/a/e/aeb282bb-d0b8-4822-8197-ff0523549309.jpg?1783945834"
        ruling("2004-10-04", "The ability does not change the amount of mana produced, only the color.")
    }
}
