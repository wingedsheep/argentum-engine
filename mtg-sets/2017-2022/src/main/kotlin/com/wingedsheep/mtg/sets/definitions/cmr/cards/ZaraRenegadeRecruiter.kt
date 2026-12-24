package com.wingedsheep.mtg.sets.definitions.cmr.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.EnteringAttackDefender
import com.wingedsheep.sdk.scripting.effects.ZonePlacement
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ZaraRenegadeRecruiter = card("Zara, Renegade Recruiter") {
    manaCost = "{3}{U}{R}"
    colorIdentity = "UR"
    typeLine = "Legendary Creature — Human Pirate"
    power = 4
    toughness = 3
    oracleText = "Flying\n" +
        "Whenever Zara attacks, look at defending player's hand. You may put a creature card from it onto " +
        "the battlefield under your control tapped and attacking that player or a planeswalker they " +
        "control. Return that creature to its owner's hand at the beginning of the next end step."

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.Pipeline {
            val hand = gather(Zone.HAND, Player.DefendingPlayer)
            val chosen = chooseUpTo(1, from = hand, filter = GameObjectFilter.Creature, prompt = "Choose a creature to put onto the battlefield")
            val entered = moveTracked(
                chosen,
                CardDestination.ToZone(Zone.BATTLEFIELD, Player.You, ZonePlacement.TappedAndAttacking),
                attackDefender = EnteringAttackDefender.CONTROLLER_CHOOSES,
                attackedPlayer = EffectTarget.PlayerRef(Player.DefendingPlayer),
            )
            ifNotEmpty(entered) {
                run(Effects.CreateDelayedTrigger(
                    step = Step.END,
                    carry = listOf(entered),
                    effect = Effects.ReturnToHand(entered.asTarget(0)),
                ))
            }
        }
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "294"
        artist = "Chris Rallis"
        imageUri = "https://cards.scryfall.io/normal/front/3/4/34b1455e-b9c2-4501-a24f-b50534466c31.jpg?1783928766"
        ruling("2020-11-10", "If a creature is attacking a planeswalker, that planeswalker's controller is the defending player.")
        ruling("2020-11-10", "Although the creature is attacking, it was never declared as an attacking creature. This means that abilities that trigger whenever a creature attacks won't trigger when the creature enters the battlefield attacking.")
        ruling("2020-11-10", "Any effects that say the creature can't attack affect only the declaration of attackers. They won't stop the creature from entering the battlefield attacking. For example, you could put a creature card with defender onto the battlefield tapped and attacking this way.")
        ruling("2020-11-10", "The creature is returned to its owner's hand only if it's still on the battlefield as the delayed triggered ability resolves. If it's somewhere else at that time, it stays where it is.")
        ruling("2020-11-10", "If you lose the game before the creature put onto the battlefield under your control returns to its owner's hand, that creature is exiled. If that creature's owner loses the game while you control the creature, the creature leaves the game with them.")
    }
}
