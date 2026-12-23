package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val CaribouRange = card("Caribou Range") {
    manaCost = "{2}{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land you control\n" +
        "Enchanted land has \"{W}{W}, {T}: Create a 0/1 white Caribou creature token.\"\n" +
        "Sacrifice a Caribou token: You gain 1 life."

    auraTarget = TargetObject(filter = TargetFilter.LandYouControl)

    staticAbility {
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap)
                effect = Effects.CreateToken(
                    power = 0,
                    toughness = 1,
                    colors = setOf(Color.WHITE),
                    creatureTypes = setOf("Caribou")
                )
            }
        )
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.token().withSubtype("Caribou"))
        effect = Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Ruth Thompson"
        imageUri = "https://cards.scryfall.io/normal/front/1/e/1e5f8041-67fc-4e00-b119-d216e5cc5a3a.jpg?1783947528"
        ruling("2007-10-01", "You can only sacrifice a Caribou token to this, not any creature with the type Caribou.")
    }
}
