package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeeringGargoyle = card("Leering Gargoyle") {
    manaCost = "{1}{W}{U}"
    colorIdentity = "WU"
    typeLine = "Creature — Gargoyle"
    power = 2
    toughness = 2
    oracleText = "Flying\n" +
        "{T}: This creature gets -2/+2 and loses flying until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ModifyStats(-2, 2, EffectTarget.Self) then
            Effects.RemoveKeyword(Keyword.FLYING, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "271"
        artist = "Dermot Power"
        flavorText = "\"Only a gargoyle would take such delight in a thunderstorm.\"\n—Qhattib, Vizier of Amiqat"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a05d1cac-7012-4d22-82d3-0f82b168fe68.jpg?1783947053"
    }
}
