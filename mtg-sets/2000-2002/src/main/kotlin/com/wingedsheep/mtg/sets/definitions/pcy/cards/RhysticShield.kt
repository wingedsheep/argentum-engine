package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RhysticShield = card("Rhystic Shield") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Instant"
    oracleText = "Creatures you control get +0/+1 until end of turn. They get an additional +0/+2 until end of turn " +
        "unless any player pays {2}."

    spell {
        val team = GroupFilter(GameObjectFilter.Creature.youControl())
        effect = Patterns.Group.modifyStatsForAll(0, 1, team) then
            Effects.UnlessAnyPlayerPays(Costs.pay.Mana("{2}"), Patterns.Group.modifyStatsForAll(0, 2, team))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "20"
        artist = "Kev Walker"
        flavorText = "A shield for one is good. A shield for everyone is even better."
        imageUri = "https://cards.scryfall.io/normal/front/4/9/49af7b3f-f56a-4102-b398-5c215dd4fa11.jpg?1783945795"
        ruling("2004-10-04", "Only affects creatures you control when it resolves.")
        ruling("2004-10-04", "Each player (starting with the current player and going in turn order) gets the option to pay when this spell resolves.")
    }
}
