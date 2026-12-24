package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TyphoidMaryFractured = card("Typhoid Mary, Fractured") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Legendary Creature — Mutant Villain"
    power = 3
    toughness = 3
    oracleText = "Whenever Typhoid Mary attacks, choose one at random. If you discarded a card this turn, you " +
        "choose one instead.\n" +
        "• Mary — Create a Treasure token.\n" +
        "• Typhoid Mary — Draw a card.\n" +
        "• Bloody Mary — Each opponent loses 2 life and you gain 2 life."

    val mary = Mode.noTarget(Effects.CreateTreasure(), "Mary — Create a Treasure token")
    val typhoid = Mode.noTarget(Effects.DrawCards(1), "Typhoid Mary — Draw a card")
    val bloody = Mode.noTarget(
        Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2),
        "Bloody Mary — Each opponent loses 2 life and you gain 2 life"
    )

    triggeredAbility {
        trigger = Triggers.self.attacks()
        triggerRestriction = Conditions.YouDiscardedACardThisTurn
        effect = ModalEffect.chooseOne(mary, typhoid, bloody)
    }

    triggeredAbility {
        trigger = Triggers.self.attacks()
        triggerRestriction = Conditions.Not(Conditions.YouDiscardedACardThisTurn)
        effect = ModalEffect.chooseOneAtRandom(mary, typhoid, bloody)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "99"
        artist = "Javier Charro"
        imageUri = "https://cards.scryfall.io/normal/front/6/8/6880df6d-2ec3-459d-aa4f-92f595fab9b8.jpg?1783903264"
    }
}
