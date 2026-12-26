package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CanBlockAdditionalForCreatureGroup
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LuminousGuardian = card("Luminous Guardian") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 1
    toughness = 4
    oracleText = "{W}: This creature gets +0/+1 until end of turn.\n" +
        "{2}: This creature can block an additional creature this turn."

    activatedAbility {
        cost = Costs.Mana("{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{2}")
        effect = Effects.GrantStaticAbility(
            CanBlockAdditionalForCreatureGroup(filter = GroupFilter.source()),
            EffectTarget.Self,
            gainsAbility = false
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "31"
        artist = "Terese Nielsen"
        flavorText = "\"There is no victory without virtue.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a5becc51-4df8-4f67-a029-42a3da598a26.jpg?1783945276"
    }
}
