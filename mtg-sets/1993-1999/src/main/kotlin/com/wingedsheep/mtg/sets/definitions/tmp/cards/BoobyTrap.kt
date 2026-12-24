package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CardNamePool
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.RevealChosenOpponentDraws
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoobyTrap = card("Booby Trap") {
    manaCost = "{6}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "As this artifact enters, choose an opponent and a card name other than a basic land card name.\n" +
        "The chosen player reveals each card they draw.\n" +
        "When the chosen player draws a card with the chosen name, sacrifice this artifact. If you do, " +
        "this artifact deals 10 damage to that player."

    replacementEffect(EntersWithChoice(ChoiceType.OPPONENT))

    replacementEffect(
        EntersWithChoice(ChoiceType.CARD_NAME, cardNamePool = CardNamePool.EXCEPT_BASIC_LAND)
    )

    staticAbility {
        ability = RevealChosenOpponentDraws
    }

    triggeredAbility {
        trigger = Triggers.chosenOpponent.revealsDraw(GameObjectFilter.Any.namedFromChosenComponent())
        effect = Effects.IfYouDo(
            action = Effects.SacrificeTarget(EffectTarget.Self),
            successCriterion = SuccessCriterion.PermanentsSacrificed,
            then = Effects.DealDamage(10, EffectTarget.PlayerRef(Player.TriggeringPlayer))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "277"
        artist = "Doug Chaffee"
        imageUri = "https://cards.scryfall.io/normal/front/b/f/bfedc78e-47dc-43e3-aed7-2d5c8e97fdac.jpg?1783946607"
        ruling("2005-08-01", "The choice of which card to name is part of the resolution of the spell or ability which puts Booby Trap onto the battlefield. It can’t be countered.")
        ruling("2005-08-01", "If an effect causes the player to draw multiple cards, each card is revealed as it’s drawn. If Booby Trap’s ability triggers, it will go on the stack once the card-drawing effect has concluded.")
        ruling("2005-08-01", "If a single Booby Trap’s ability triggers multiple times, then only the first ability to resolve causes Booby Trap to be sacrificed and damage to be dealt.")
        ruling("2005-08-01", "If Booby Trap’s last ability is countered, Booby Trap remains on the battlefield (and no damage is dealt).")
        ruling("2004-10-04", "The “if you do” part is only done if you successfully sacrifice this card. In other words, it has to be on the battlefield when the trigger resolves or it does not deal damage.")
    }
}
