package com.wingedsheep.mtg.sets.definitions.afc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val KarazikarTheEyeTyrant = card("Karazikar, the Eye Tyrant") {
    manaCost = "{3}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Beholder"
    power = 5
    toughness = 5
    oracleText = "Whenever you attack a player, tap target creature that player controls and goad it. (Until your " +
        "next turn, that creature attacks each combat if able and attacks a player other than you if able.)\n" +
        "Whenever an opponent attacks another one of your opponents, you and the attacking player each " +
        "draw a card and lose 1 life."

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        val t = target(TargetFilter.Creature.controlledByTriggeringPlayer())
        effect = Effects.Tap(t) then Effects.Goad(t)
    }

    triggeredAbility {
        trigger = Triggers.anyPlayer.attacksAPlayer(attacked = Player.EachOpponent)
        triggerRestriction = Conditions.PlayerIsOpponentOf(Player.ActivePlayer)
        effect = Effects.DrawCards(1) then Effects.DrawCards(1, EffectTarget.PlayerRef(Player.ActivePlayer)) then
            Effects.LoseLife(1, EffectTarget.Controller) then Effects.LoseLife(1, EffectTarget.PlayerRef(Player.ActivePlayer))
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "49"
        artist = "Jason A. Engle"
        imageUri = "https://cards.scryfall.io/normal/front/d/a/da46b47b-0156-4a01-b4b1-28526a6826f4.jpg?1783926239"
    }
}
