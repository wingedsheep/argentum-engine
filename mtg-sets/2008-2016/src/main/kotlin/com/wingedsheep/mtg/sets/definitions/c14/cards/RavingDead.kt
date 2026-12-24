package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RavingDead = card("Raving Dead") {
    manaCost = "{4}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 2
    toughness = 6
    oracleText = "Deathtouch\n" +
        "At the beginning of combat on your turn, choose an opponent at random. This creature attacks that " +
        "player this combat if able.\n" +
        "Whenever this creature deals combat damage to a player, that player loses half their life, " +
        "rounded down."

    keywords(Keyword.DEATHTOUCH)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ChooseOpponent(random = true) then
            Effects.MarkMustAttackThisCombat(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
        description = "At the beginning of combat on your turn, choose an opponent at random. " +
            "This creature attacks that player this combat if able."
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.LoseHalfLife(
            roundUp = false,
            target = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            lifePlayer = Player.TriggeringPlayer,
        )
        description = "Whenever this creature deals combat damage to a player, that player loses half their life, rounded down."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "29"
        artist = "Daarken"
        imageUri = "https://cards.scryfall.io/normal/front/5/d/5d24d153-a014-4524-a496-9fe1c41cbc2b.jpg?1783938869"
        ruling("2014-11-07", "If Raving Dead can't attack the chosen player for one of the above reasons but it can still attack elsewhere, you may choose to have it attack another player, attack a planeswalker, or not attack at all.")
        ruling("2014-11-07", "If your turn has multiple combat phases, Raving Dead's ability triggers at the beginning of each of them. Ignore any choices made during previous combat phases that turn.")
        ruling("2014-11-07", "The last ability triggers and resolves after combat damage has been dealt. For example, if an opponent has 17 life and Raving Dead deals 2 combat damage to them, they will end up at 8 life.")
        ruling("2014-11-07", "If, as attackers are declared, Raving Dead is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under your control continuously since your turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having Raving Dead attack the chosen player, you aren't forced to pay that cost, so it doesn't have to attack that player in that case either.")
        ruling("2014-11-07", "Raving Dead must attack the chosen player if able, not a planeswalker controlled by that player.")
    }
}
