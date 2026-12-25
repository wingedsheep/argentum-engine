package com.wingedsheep.mtg.sets.definitions.ltc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantDynamicStats
import com.wingedsheep.sdk.scripting.ReduceEquipCost
import com.wingedsheep.sdk.scripting.references.Player

val CrownOfGondor = card("Crown of Gondor") {
    manaCost = "{3}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipped creature gets +1/+1 for each creature you control.\n" +
        "When a legendary creature you control enters, if there is no monarch, you become the monarch.\n" +
        "Equip {4}. This ability costs {3} less to activate if you're the monarch."

    val count = DynamicAmounts.battlefield(Player.You, GameObjectFilter.Creature).count()

    staticAbility {
        ability = GrantDynamicStats(Filters.EquippedCreature, count, count)
    }

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().legendary()).enters()
        interveningIf = Conditions.Not(Conditions.Any(Conditions.YouAreTheMonarch, Conditions.AnOpponentIsTheMonarch))
        effect = Effects.BecomeMonarch()
    }

    equipAbility("{4}")

    staticAbility {
        ability = ReduceEquipCost(amount = 3, onlyOwnEquip = true)
        condition = Conditions.YouAreTheMonarch
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "75"
        artist = "Jarel Threat"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00127acd-a284-4bc8-bdfa-895914e3cd49.jpg?1783916012"
        ruling("2023-06-16", "If the triggered ability that causes the monarch to draw a card goes on the stack and a different player becomes the monarch before that ability resolves, the first player will still draw the card.")
        ruling("2023-06-16", "There are two inherent triggered abilities associated with being the monarch. These triggered abilities have no source and are controlled by the player who was the monarch at the time the abilities triggered. The full texts of these abilities are \"At the beginning of the monarch's end step, that player draws a card\" and \"Whenever a creature deals combat damage to the monarch, its controller becomes the monarch.\"")
        ruling("2023-06-16", "The game starts with no monarch. Once an effect makes one player the monarch, the game will have exactly one monarch from that point forward. As a player becomes the monarch, the current monarch (if any) ceases being the monarch.")
        ruling("2023-06-16", "If combat damage dealt to the monarch causes that player to lose the game, the triggered ability that causes the controller of the attacking creature to become the monarch doesn't resolve. In most cases, the controller of the attacking creature will still become the monarch as it is likely their turn.")
        ruling("2023-06-16", "If the monarch leaves the game during another player's turn, that player becomes the monarch. If the monarch leaves the game during their turn, the next player in turn order becomes the monarch.")
    }
}
