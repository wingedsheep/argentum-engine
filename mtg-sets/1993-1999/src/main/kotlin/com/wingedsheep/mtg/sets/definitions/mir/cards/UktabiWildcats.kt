package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val UktabiWildcats = card("Uktabi Wildcats") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Cat"
    oracleText = "Uktabi Wildcats's power and toughness are each equal to the number of Forests you control.\n" +
        "{G}, Sacrifice a Forest: Regenerate this creature."

    dynamicStats(DynamicAmounts.landsWithSubtype(Subtype.FOREST))

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{G}"), Costs.Sacrifice(GameObjectFilter.Land.withSubtype(Subtype.FOREST)))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "248"
        artist = "John Matson"
        imageUri = "https://cards.scryfall.io/normal/front/d/0/d0f287ff-1b1b-454a-9360-fac34c8e1f24.jpg?1783947058"
    }
}
