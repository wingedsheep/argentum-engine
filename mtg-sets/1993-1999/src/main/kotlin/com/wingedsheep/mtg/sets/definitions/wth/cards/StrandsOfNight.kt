package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val StrandsOfNight = card("Strands of Night") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "{B}{B}, Pay 2 life, Sacrifice a Swamp: Return target creature card from your graveyard to the " +
        "battlefield."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Mana("{B}{B}"),
            Costs.PayLife(2),
            Costs.Sacrifice(GameObjectFilter.Land.withSubtype("Swamp"))
        )
        val creature = target(TargetFilter.CreatureInYourGraveyard)
        effect = Effects.Move(creature, Zone.BATTLEFIELD, fromZone = Zone.GRAVEYARD)
        description = "{B}{B}, Pay 2 life, Sacrifice a Swamp: Return target creature card from your graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "82"
        artist = "Patrick Kochakji"
        flavorText = "\"I have seen the night torn into thin darkling strips and woven into shapes too bleak for dreams.\"\n—Crovax"
        imageUri = "https://cards.scryfall.io/normal/front/8/7/872ef62f-e119-470b-b212-9beb48469095.jpg?1783946730"
    }
}
