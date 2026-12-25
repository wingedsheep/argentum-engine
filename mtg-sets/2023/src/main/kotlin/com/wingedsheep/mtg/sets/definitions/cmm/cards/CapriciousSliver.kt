package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val CapriciousSliver = card("Capricious Sliver") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "Sliver creatures you control have \"Whenever this creature deals combat damage to a player, exile " +
        "the top card of your library. You may play that card this turn.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
                effect = Patterns.Exile.impulse()
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "734"
        artist = "Brent Hollowell"
        flavorText = "They hunt on pure instinct, driven by the will of the hive mind with no time wasted on independent thought."
        imageUri = "https://cards.scryfall.io/normal/front/4/8/48938cd4-9158-4eb8-acb7-21ce7a11cfa7.jpg?1783915481"
        ruling("2023-07-28", "You must pay all costs and follow all normal timing rules for cards played this way. For example, you may only play a land from exile this way during your main phase while the stack is empty, and only if you haven't played a land yet this turn. ")
    }
}
