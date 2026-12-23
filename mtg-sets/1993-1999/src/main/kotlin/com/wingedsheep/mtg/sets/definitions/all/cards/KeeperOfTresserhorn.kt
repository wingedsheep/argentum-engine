package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KeeperOfTresserhorn = card("Keeper of Tresserhorn") {
    manaCost = "{5}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Avatar"
    power = 6
    toughness = 6
    oracleText = "Whenever this creature attacks and isn't blocked, it assigns no combat damage this turn and " +
        "defending player loses 2 life."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.GrantKeyword(AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn) then
            Effects.LoseLife(2, EffectTarget.PlayerRef(Player.DefendingPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Zak Plucinski & D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/a/a/aaf8b0ec-f81a-488c-850c-098a8a3119e5.jpg?1783947186"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
        ruling("2004-10-04", "The ability triggers on declaration of blockers if the criteria is met.")
    }
}
