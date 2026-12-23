package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StormShaman = card("Storm Shaman") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Cleric Shaman"
    power = 0
    toughness = 4
    oracleText = "{R}: This creature gets +1/+0 until end of turn."

    activatedAbility {
        cost = Costs.Mana("{R}")
        effect = Effects.ModifyStats(1, 0, EffectTarget.Self)
        description = "{R}: This creature gets +1/+0 until end of turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "81a"
        artist = "Carol Heyer"
        flavorText = "\"Let the lightning be your warning, and the thunder your battle cry.\"\n—Lovisa Coldeyes, Balduvian Chieftain"
        imageUri = "https://cards.scryfall.io/normal/front/9/2/92c30a0a-3083-4d9f-9fe0-de5d6294f80e.jpg?1783947175"
    }
}
