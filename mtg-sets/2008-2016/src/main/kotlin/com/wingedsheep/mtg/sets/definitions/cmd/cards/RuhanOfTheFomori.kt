package com.wingedsheep.mtg.sets.definitions.cmd.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RuhanOfTheFomori = card("Ruhan of the Fomori") {
    manaCost = "{1}{U}{R}{W}"
    colorIdentity = "WUR"
    typeLine = "Legendary Creature — Giant Warrior"
    power = 7
    toughness = 7
    oracleText = "At the beginning of combat on your turn, choose an opponent at random. Ruhan attacks that player " +
        "this combat if able."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ChooseOpponent(random = true) then Effects.MarkMustAttackThisCombat(
            EffectTarget.Self,
            EffectTarget.PlayerRef(Player.ChosenOpponent)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "221"
        artist = "Raymond Swanland"
        flavorText = "Unfettered by allegiance, driven by war."
        imageUri = "https://cards.scryfall.io/normal/front/7/f/7fa40fde-2c11-4dec-b788-01f8d90198df.jpg?1783941169"
        ruling("2011-09-22", "Ruhan must attack the chosen player if able, not a planeswalker controlled by the chosen player.")
        ruling("2011-09-22", "If, during your declare attackers step, Ruhan is tapped, is affected by a spell or ability that says it can't attack, or hasn't been under your control continuously since your turn began (and doesn't have haste), then it doesn't attack. If there's a cost associated with having Ruhan attack the chosen player, you aren't forced to pay that cost, so it doesn't have to attack that player in that case either.")
        ruling("2011-09-22", "If your turn has multiple combat phases, Ruhan's ability triggers at the beginning of each of them. Ignore any choices made during previous combat phases.")
        ruling("2011-09-22", "If Ruhan isn't forced to attack the chosen player for one of the above reasons but can still attack, you may choose to have Ruhan attack another player, attack a planeswalker, or not attack at all.")
    }
}
