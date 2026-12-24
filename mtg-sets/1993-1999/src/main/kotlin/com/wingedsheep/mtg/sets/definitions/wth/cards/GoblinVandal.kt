package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinVandal = card("Goblin Vandal") {
    manaCost = "{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin Rogue"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature attacks and isn't blocked, you may pay {R}. If you do, destroy target " +
        "artifact defending player controls and this creature assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        val artifact = target(TargetFilter.Artifact.defendingPlayerControls())
        effect = Effects.MayPay(
            ManaCost.parse("{R}"),
            Effects.Destroy(artifact) then
                Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn)
        )
        description = "Whenever this creature attacks and isn't blocked, you may pay {R}. If you do, destroy target artifact defending player controls and this creature assigns no combat damage this turn."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "105"
        artist = "Franz Vohwinkel"
        imageUri = "https://cards.scryfall.io/normal/front/b/7/b7ad3b81-f706-4b33-b1ec-7600182a5232.jpg?1783946726"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2008-04-01", "If the defending player controls no artifacts that you can target, the ability doesn’t go on the stack and you can’t pay {R}.")
    }
}
