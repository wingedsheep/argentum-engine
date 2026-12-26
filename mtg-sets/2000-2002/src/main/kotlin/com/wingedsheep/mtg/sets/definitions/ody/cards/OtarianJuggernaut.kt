package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.MustAttack
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val OtarianJuggernaut = card("Otarian Juggernaut") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Juggernaut"
    power = 2
    toughness = 3
    oracleText = "This creature can't be blocked by Walls.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature gets +3/+0 " +
        "and attacks each combat if able."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.withSubtype(Subtype.WALL))
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 3, toughnessBonus = 0, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = MustAttack(),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "305"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/7/5/752420dc-d69a-4c9d-b563-f8928a4a0920.jpg?1783945202"
    }
}
