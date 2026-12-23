package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChaosHarlequin = card("Chaos Harlequin") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human"
    power = 2
    toughness = 4
    oracleText = "{R}: Exile the top card of your library. If that card is a land card, this creature gets -4/-0 " +
        "until end of turn. Otherwise, this creature gets +2/+0 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1))
            exile(top)
            run(Effects.If(
                condition = Conditions.CollectionContainsMatch(top, GameObjectFilter.Land),
                then = Effects.ModifyStats(-4, 0, EffectTarget.Self),
                otherwise = Effects.ModifyStats(2, 0, EffectTarget.Self)
            ))
        }
        description = "{R}: Exile the top card of your library. If that card is a land card, this creature gets -4/-0 until end of turn. Otherwise, this creature gets +2/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Alan Rabinowitz"
        imageUri = "https://cards.scryfall.io/normal/front/e/c/ec7d7c80-4e3c-454e-b2ed-6f0436df19c9.jpg?1783947179"
    }
}
