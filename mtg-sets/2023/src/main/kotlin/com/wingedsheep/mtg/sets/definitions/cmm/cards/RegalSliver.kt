package com.wingedsheep.mtg.sets.definitions.cmm.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val RegalSliver = card("Regal Sliver") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Sliver"
    power = 3
    toughness = 3
    oracleText = "Sliver creatures you control have \"When this creature enters, Slivers you control get +1/+1 until " +
        "end of turn if you're the monarch. Otherwise, you become the monarch.\""

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = grantedTriggeredAbility {
                trigger = Triggers.self.enters()
                effect = Effects.If(
                    condition = Conditions.YouAreTheMonarch,
                    then = Patterns.Group.modifyStatsForAll(1, 1, GroupFilter(GameObjectFilter.Permanent.withSubtype("Sliver").youControl())),
                    otherwise = Effects.BecomeMonarch()
                )
            },
            filter = GroupFilter(GameObjectFilter.Creature.withSubtype("Sliver").youControl())
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "724"
        artist = "Victor Adame Minguez"
        flavorText = "\"It is possible that some queens are not born queens, but evolve into that form over time.\"\n—Rukarumel, field notes"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b081723-41a1-4139-88ee-01c0238e50c3.jpg?1783915485"
        ruling("2023-07-28", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-07-28", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-07-28", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-07-28", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
        ruling("2023-07-28", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
    }
}
