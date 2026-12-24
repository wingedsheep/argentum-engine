package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.CantBeBlocked
import com.wingedsheep.sdk.scripting.Duration
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WillieLumpkinPostman = card("Willie Lumpkin, Postman") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Legendary Creature — Human Citizen"
    power = 1
    toughness = 3
    oracleText = "Willie Lumpkin can't be blocked.\n" +
        "Whenever Willie Lumpkin deals combat damage to an opponent, you draw a card and that player may " +
        "draw a card. If they do, that player can't attack you or permanents you control during their next " +
        "turn."

    staticAbility {
        ability = CantBeBlocked()
    }

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Opponent)
        effect = Effects.DrawCards(1) then Effects.May(
            Effects.IfYouDo(
                Effects.DrawCards(1, EffectTarget.PlayerRef(Player.TriggeringPlayer)),
                Effects.GrantStaticAbility(
                    CantAttackYou(GroupFilter.AllCreatures, coversPlaneswalkers = true),
                    EffectTarget.PlayerRef(Player.TriggeringPlayer),
                    Duration.DuringAffectedPlayersNextTurn
                ),
                successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.DREW_CARD)
            ),
            decisionMaker = EffectTarget.PlayerRef(Player.TriggeringPlayer)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "101"
        artist = "Gintas Galvanauskas"
        flavorText = "Neither snow nor rain nor Doombots nor Galactus stays him from his appointed rounds."
        imageUri = "https://cards.scryfall.io/normal/front/2/0/2021033b-ccad-4cb0-9528-357a3c726008.jpg?1783903263"
    }
}
