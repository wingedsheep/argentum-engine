package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.PlayWithHandRevealed
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StromgaldSpy = card("Stromgald Spy") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Human Rogue"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature attacks and isn't blocked, you may have defending player play with their " +
        "hand revealed for as long as this creature remains on the battlefield. If you do, this creature " +
        "assigns no combat damage this turn."

    triggeredAbility {
        trigger = Triggers.self.attacksAndIsntBlocked()
        effect = Effects.May(
            Effects.GrantStaticAbility(
                PlayWithHandRevealed,
                target = EffectTarget.PlayerRef(Player.DefendingPlayer),
                duration = Duration.WhileSourceOnBattlefield("this creature")
            ) then Effects.GrantKeyword(
                AbilityFlag.ASSIGNS_NO_COMBAT_DAMAGE, EffectTarget.Self, Duration.EndOfTurn
            ),
            prompt = "Have defending player reveal their hand and assign no combat damage this turn?"
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "62"
        artist = "Zak Plucinski"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0cf8cecc-449f-4cc6-ac4d-440722df0ab9.jpg?1783947182"
        ruling("2013-04-15", "An ability that triggers when something “attacks and isn’t blocked” triggers in the declare blockers step after blockers are declared if (1) that creature is attacking and (2) no creatures are declared to block it. It will trigger even if that creature was put onto the battlefield attacking rather than having been declared as an attacker in the declare attackers step.")
    }
}
