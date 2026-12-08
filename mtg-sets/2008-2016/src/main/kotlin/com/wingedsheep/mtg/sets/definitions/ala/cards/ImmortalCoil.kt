package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.PreventDamage
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Immortal Coil
 * {2}{B}{B}
 * Artifact
 * {T}, Exile two cards from your graveyard: Draw a card.
 * If damage would be dealt to you, prevent that damage. Exile a card from your graveyard for each
 * 1 damage prevented this way.
 * When there are no cards in your graveyard, you lose the game.
 *
 * The exile is the rest of the prevention effect ([PreventDamage.onPrevented]), not a trigger: it
 * runs as the damage is prevented, choosing that many cards. All the damage is prevented however
 * few cards the graveyard holds — `chooseExactly` clamps to what is there, so 5 damage against a
 * three-card graveyard exiles all three (2008-10-01 ruling).
 *
 * The last clause is a state-triggered ability (CR 603.8): it fires the moment the graveyard is
 * empty, and once on the stack it resolves regardless of cards put there afterwards.
 */
val ImmortalCoil = card("Immortal Coil") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Artifact"
    oracleText = "{T}, Exile two cards from your graveyard: Draw a card.\n" +
        "If damage would be dealt to you, prevent that damage. Exile a card from your graveyard for each 1 damage prevented this way.\n" +
        "When there are no cards in your graveyard, you lose the game."

    activatedAbility {
        cost = Costs.Composite(
            Costs.Tap,
            Costs.ExileFromGraveyard(2),
        )
        effect = Effects.DrawCards(1)
    }

    replacementEffect(
        PreventDamage(
            appliesTo = EventPattern.DamageEvent(recipient = Recipient.You),
            onPrevented = Effects.Pipeline {
                val graveyard = gather(CardSource.FromZone(zone = Zone.GRAVEYARD, player = Player.You))
                val exiled = chooseExactly(DynamicAmounts.preventedDamage(), from = graveyard)
                exile(exiled)
            }
        )
    )

    stateTriggeredAbility {
        condition = Conditions.CompareAmounts(
            DynamicAmounts.cardsInYourGraveyard(),
            ComparisonOperator.EQ,
            0,
        )
        effect = Effects.LoseGame()
        description = "When there are no cards in your graveyard, you lose the game."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "79"
        artist = "Dan Murayama Scott"
        imageUri = "https://cards.scryfall.io/normal/front/0/b/0b79ec57-7c45-4ef9-9051-449d473b65ea.jpg?1783942566"
        ruling("2008-10-01", "The first ability exiles two cards in your graveyard as a cost. You can't activate this ability unless you have at least two cards in your graveyard. Exiling those two cards can't be responded to.")
        ruling("2008-10-01", "The second ability prevents all damage that would be dealt to you, regardless of how many cards are in your graveyard. For example, if you have three cards in your graveyard and would be dealt 5 damage, Immortal Coil prevents all 5 damage and exiles all the cards in your graveyard.")
        ruling("2008-10-01", "The third ability checks whether your graveyard is empty only at the time it triggers. Putting a card into your graveyard after that doesn't help. You'll lose the game when the ability resolves.")
        ruling("2008-10-01", "If the third ability is countered, but your graveyard is still empty, the ability will immediately trigger again.")
        ruling("2008-10-01", "Similarly, if the third ability resolves but you don't lose the game for some reason (because you control Platinum Angel, perhaps), it will immediately trigger again if your graveyard is still empty. Immortal Coil + Platinum Angel + an empty graveyard is an involuntary infinite loop. Unless a player disrupts it, the game will end in a draw.")
    }
}
