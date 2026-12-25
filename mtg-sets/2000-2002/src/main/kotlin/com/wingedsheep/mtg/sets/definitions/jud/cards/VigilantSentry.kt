package com.wingedsheep.mtg.sets.definitions.jud.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val VigilantSentry = card("Vigilant Sentry") {
    manaCost = "{1}{W}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Nomad"
    power = 2
    toughness = 2
    oracleText = "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +1/+1 and has \"{T}: Target attacking or blocking creature gets +3/+3 until end of turn.\""

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = ModifyStats(1, 1, GroupFilter.source())
    }

    staticAbility {
        condition = Conditions.CardsInGraveyardAtLeast(7)
        ability = GrantActivatedAbility(
            ability = grantedActivatedAbility {
                cost = Costs.Tap
                val creature = target(TargetFilter.AttackingOrBlockingCreature)
                effect = Effects.ModifyStats(3, 3, creature)
            },
            filter = GroupFilter.source(),
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Eric Peterson"
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3790282-ea04-4600-8912-dac541ffd081.jpg"
        ruling("2022-12-08", "Losing threshold after activation does not remove the ability from the stack.")
    }
}
