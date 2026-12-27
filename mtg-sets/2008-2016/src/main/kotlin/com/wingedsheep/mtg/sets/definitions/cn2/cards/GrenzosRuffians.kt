package com.wingedsheep.mtg.sets.definitions.cn2.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GrenzosRuffians = card("Grenzo's Ruffians") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 2
    toughness = 2
    oracleText = "Melee (Whenever this creature attacks, it gets +1/+1 until end of turn for each opponent you attacked this combat.)\n" +
        "Whenever this creature deals combat damage to an opponent, it deals that much damage to each other opponent."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        val x = DynamicAmounts.opponentsAttackedThisCombat()
        effect = Effects.ModifyStats(x, x, EffectTarget.Self)
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        effect = Effects.Pipeline {
            val others = filter(Player.EachOpponent, Conditions.Not(Conditions.TriggeringPlayerIs(Player.You)))
            forEachPlayer(others.asPlayers) {
                run(Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), EffectTarget.Controller))
            }
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "55"
        artist = "Svetlin Velinov"
        imageUri = "https://cards.scryfall.io/normal/front/8/b/8b29a4ae-0dcc-4cdd-a5f7-d0f6555c6052.jpg?1783937347"
        ruling("2016-08-23", "Melee will trigger if the creature with melee attacks a planeswalker. However, the effect counts only opponents (and not planeswalkers) that you attacked with a creature when determining the bonus.")
        ruling("2016-08-23", "You determine the size of the bonus as the melee ability resolves. Count each opponent that you attacked with one or more creatures. It doesn’t matter if the attacking creatures are still attacking or even if they are still on the battlefield. It also doesn’t matter if the opponent you attacked is still in the game.")
        ruling("2016-08-23", "Creatures that enter the battlefield attacking were never declared as attackers, so they won’t count toward melee’s effect. Similarly, if a creature with melee enters the battlefield attacking, melee won’t trigger.")
        ruling("2016-08-23", "It doesn’t matter how many creatures you attacked a player with, only that you attacked a player with at least one creature. For example, if you attack one player with Wings of the Guard and another player with five creatures, Wings of the Guard will get +2/+2 until end of turn.")
    }
}
