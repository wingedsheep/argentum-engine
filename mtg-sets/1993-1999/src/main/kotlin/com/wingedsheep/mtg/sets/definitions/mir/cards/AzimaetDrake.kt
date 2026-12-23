package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val AzimaetDrake = card("Azimaet Drake") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Drake"
    power = 1
    toughness = 3
    oracleText = "Flying\n" +
        "{U}: This creature gets +1/+0 until end of turn. Activate only once each turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{U}")
        restrictions = listOf(ActivationRestriction.OncePerTurn)
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "53"
        artist = "Gerry Grace"
        flavorText = "\"A vizier's dish, best served drenched in honey and almonds.\"\n—Suq'Ata royal recipe"
        imageUri = "https://cards.scryfall.io/normal/front/8/5/854ba4e0-f6f3-4b6c-b6cb-ab2b93d64601.jpg?1783947113"
    }
}
