package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttackYou
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Bloodthirster = card("Bloodthirster") {
    manaCost = "{5}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Demon"
    power = 6
    toughness = 6
    oracleText = "Flying, trample\n" +
        "Whenever this creature deals combat damage to a player, untap it. After this phase, there is an " +
        "additional combat phase.\n" +
        "This creature can't attack a player it has already attacked this turn."

    keywords(Keyword.FLYING, Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        effect = Effects.Untap(EffectTarget.Self) then Effects.AddCombatPhase
    }

    staticAbility {
        ability = CantAttackYou(previouslyAttackedThisTurn = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adf71a83-bd87-4d5d-a5d1-b794d1fd4c4b.jpg?1783920893"
    }
}
