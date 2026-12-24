package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.SacrificeSelfEffect
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val GoblinGrenadiers = card("Goblin Grenadiers") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "Whenever this creature attacks and isn't blocked, you may sacrifice it. If you do, destroy target " +
        "creature and target land."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val creature = target(TargetFilter.Creature)
        val land = target(TargetFilter.Land)
        effect = Effects.MayPay(
            cost = SacrificeSelfEffect,
            then = Effects.Destroy(creature) then Effects.Destroy(land)
        )
        description = "Whenever this creature attacks and isn't blocked, you may sacrifice it. If you do, destroy target creature and target land."
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "104"
        artist = "Dan Frazier"
        flavorText = "For once, Squee realized, *he* wasn't the dumb one."
        imageUri = "https://cards.scryfall.io/normal/front/5/a/5a73db23-727f-4d63-97d7-2ca542276722.jpg?1783946726"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2008-04-01", "Both a creature and a land must be targeted when the ability triggers. If there aren’t enough legal targets, the ability doesn’t go on the stack and Goblin Grenadiers can’t be sacrificed this way.")
        ruling("2008-04-01", "A permanent that’s both a land and a creature may be chosen as both of this ability’s targets.")
    }
}
