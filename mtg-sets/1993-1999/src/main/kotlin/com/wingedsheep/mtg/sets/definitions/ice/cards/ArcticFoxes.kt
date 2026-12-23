package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBeBlockedBy
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.Exists
import com.wingedsheep.sdk.scripting.references.Player

val ArcticFoxes = card("Arctic Foxes") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox"
    power = 1
    toughness = 1
    oracleText = "This creature can't be blocked by creatures with power 2 or greater as long as defending player " +
        "controls a snow land."

    staticAbility {
        ability = CantBeBlockedBy(GameObjectFilter.Creature.powerAtLeast(2))
        condition = Exists(
            player = Player.DefendingPlayer,
            zone = Zone.BATTLEFIELD,
            filter = GameObjectFilter.Land.snow()
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "2"
        artist = "Mark Poole"
        flavorText = "\"Those Foxes are wily, swift, and ferocious. They are the warriors of the snows.\"\n—General Jarkeld, the Arctic Fox"
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98f99c3e-dddc-492f-aab6-1d899346a385.jpg?1783947530"
    }
}
