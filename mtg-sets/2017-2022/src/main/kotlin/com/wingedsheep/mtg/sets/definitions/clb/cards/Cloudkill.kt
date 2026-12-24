package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.values.DynamicAmount

val Cloudkill = card("Cloudkill") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "All creatures get -X/-X until end of turn, where X is the greatest mana value of a commander you " +
        "own on the battlefield or in the command zone."

    val penalty = DynamicAmount.Subtract(DynamicAmounts.fixed(0), DynamicAmounts.max(DynamicAmounts.battlefield(Player.You, GameObjectFilter.Permanent.commander().ownedByYou()).maxManaValue(), DynamicAmounts.zone(Player.You, Zone.COMMAND, GameObjectFilter.Any.commander()).maxManaValue()))

    spell {
        effect = Patterns.Group.modifyStatsForAll(penalty, penalty, GroupFilter.AllCreatures)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "121"
        artist = "David Szabo"
        flavorText = "As the acrid fumes drifted through the Lower City, even the vermin ceased to stir."
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c71b2b8-f5ef-4885-9f8d-284fe335d184.jpg?1783922765"
        ruling("2022-06-10", "If your commander is under the control of another player as Cloudkill resolves, it is still on the battlefield and will still be used to determine the value of X.")
    }
}
