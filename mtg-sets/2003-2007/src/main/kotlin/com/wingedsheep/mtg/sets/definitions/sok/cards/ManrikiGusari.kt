package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val ManrikiGusari = card("Manriki-Gusari") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+2 and has \"{T}: Destroy target Equipment.\"\n" +
        "Equip {1} ({1}: Attach to target creature you control. Equip only as a sorcery.)"

    staticAbility {
        ability = ModifyStats(1, 2)
    }

    staticAbility {
        ability = GrantActivatedAbility(
            grantedActivatedAbility {
                cost = Costs.Tap
                val t = target(TargetFilter(GameObjectFilter.Permanent.withSubtype("Equipment")))
                effect = Effects.Destroy(t)
            }
        )
    }

    equipAbility("{1}")

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "156"
        artist = "Thomas Gianni"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bc6542b-7672-4ea1-816c-33bc0c300f3c.jpg?1783944132"
    }
}
