package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LimDulsHighGuard = card("Lim-Dûl's High Guard") {
    manaCost = "{1}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Skeleton"
    power = 2
    toughness = 1
    oracleText = "First strike\n" +
        "{1}{B}: Regenerate this creature."

    keywords(Keyword.FIRST_STRIKE)

    activatedAbility {
        cost = Costs.Mana("{1}{B}")
        effect = Effects.Regenerate(EffectTarget.Self)
        description = "{1}{B}: Regenerate this creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55a"
        artist = "Anson Maddocks"
        flavorText = "\"The Guard will forever stand ready. For them, death is merely an inconvenience, not an ending.\"\n—Chaeska, Keeper of Tresserhorn"
        imageUri = "https://cards.scryfall.io/normal/front/b/5/b5afe9b5-3be8-472a-95c3-2c34231bc042.jpg?1783947186"
    }
}
