package com.wingedsheep.mtg.sets.definitions.c19.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.AttackAssignment
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TahngarthFirstMate = card("Tahngarth, First Mate") {
    manaCost = "{2}{R}{G}"
    colorIdentity = "RG"
    typeLine = "Legendary Creature — Minotaur Warrior"
    power = 5
    toughness = 5
    oracleText = "Tahngarth can't be blocked by more than one creature.\n" +
        "Whenever an opponent attacks with one or more creatures, if Tahngarth is tapped, you may have " +
        "that opponent gain control of Tahngarth until end of combat. If you do, choose a player or " +
        "planeswalker that opponent is attacking. Tahngarth is attacking that player or planeswalker."

    flags(AbilityFlag.CANT_BE_BLOCKED_BY_MORE_THAN_ONE)

    triggeredAbility {
        trigger = Triggers.anOpponent.attacks()
        interveningIf = Conditions.SourceIsTapped
        effect = Effects.May(
            Effects.IfYouDo(
                action = Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.TriggeringPlayer), Duration.EndOfCombat),
                then = Effects.ReselectAttackDefender(EffectTarget.Self, AttackAssignment.JOIN_ATTACK),
                successCriterion = SuccessCriterion.ControlChanged,
            ),
            prompt = "Let the attacking opponent control Tahngarth until end of combat and join their attack?",
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Anna Steinbauer"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/1692c11b-018e-47bf-b38d-3c3e6b79b37c.jpg?1783932796"
        ruling("2019-08-23", "If an opponent attacks a player or planeswalker but each creature attacking that player or planeswalker is no longer attacking that player or planeswalker by the time Tahngarth's ability resolves (most likely because they've left the battlefield), that player or planeswalker can't be chosen for Tahngarth to attack. If there's no player or planeswalker to choose this way but you still choose to give the opponent control of Tahngarth, Tahngarth isn't attacking.")
        ruling("2019-08-23", "Any effects that say that Tahngarth can't attack or can't attack a certain player (such as that of Propaganda, or if Tahngarth gains defender) affect only the declaration of attackers. They won't stop Tahngarth from becoming an attacking creature through its triggered ability.")
        ruling("2019-08-23", "If an opponent is attacking a planeswalker but not that planeswalker's controller, Tahngarth can't attack that player.")
        ruling("2019-08-23", "Players can't take any actions between the time you choose to give control of Tahngarth to the attacking player and the time it becomes an attacking creature.")
        ruling("2019-08-23", "Commander damage is tracked for each commander. It doesn't matter who controls the commander as it deals damage. If Tahngarth deals 10 damage to one player while under your control and another 11 damage to that same player while under a third player's control, the player loses the game.")
        ruling("2019-08-23", "Tahngarth may end up attacking its owner this way.")
        ruling("2019-08-23", "Although Tahngarth is an attacking creature if it uses its triggered ability, it was never declared as an attacking creature. This means that abilities that trigger whenever a creature attacks won't trigger when it changes control and becomes attacking.")
        ruling("2019-08-23", "If Tahngarth gains menace, it can't be blocked at all.")
        ruling("2019-08-23", "Giving control of Tahngarth to an opponent doesn't cause it to become untapped. This means that Tahngarth may end up attacking several times between your turns.")
    }
}
