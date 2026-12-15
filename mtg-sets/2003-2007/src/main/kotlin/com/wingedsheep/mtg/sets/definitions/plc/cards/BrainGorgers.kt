package com.wingedsheep.mtg.sets.definitions.plc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.madness
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Brain Gorgers
 * {3}{B}
 * Creature — Zombie
 * 4/2
 * When you cast this spell, any player may sacrifice a creature of their choice. If a player does,
 * counter Brain Gorgers.
 * Madness {1}{B}
 *
 * The 2007-02-01 ruling fixes the shape: the active player is offered the sacrifice first, then each
 * other player in turn order, and once someone sacrifices "the remaining players still get the
 * option". So it is a `ForEachPlayer(ActivePlayerFirst)` over a per-player `MayPay` — not
 * `AnyPlayerMayPay`, which stops asking at the first payer. Each iteration rebinds the controller,
 * so the sacrifice comes from (and the pick is offered to) the player being asked. A second payer's
 * counter finds the spell already gone and does nothing, but their sacrifice still happens.
 *
 * `Gate.MayPay` checks that the sacrifice is payable, so a player who controls no creature isn't
 * offered the choice (2013-07-01 ruling). A madness cast is still a cast, so the trigger applies.
 */
val BrainGorgers = card("Brain Gorgers") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Zombie"
    power = 4
    toughness = 2
    oracleText = "When you cast this spell, any player may sacrifice a creature of their choice. " +
        "If a player does, counter Brain Gorgers.\n" +
        "Madness {1}{B} (If you discard this card, discard it into exile. When you do, cast it for its " +
        "madness cost or put it into your graveyard.)"

    madness("{1}{B}")

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.ForEachPlayer(
            Player.ActivePlayerFirst,
            Effects.MayPay(
                cost = Effects.SacrificeOwn(GameObjectFilter.Creature),
                then = Effects.CounterTriggeringSpell(),
                descriptionOverride = "You may sacrifice a creature. If you do, counter Brain Gorgers.",
            ),
        )
        description = "When you cast this spell, any player may sacrifice a creature of their choice. " +
            "If a player does, counter Brain Gorgers."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "65"
        artist = "Kev Walker"
        flavorText = "In spite of their hunger, they're slow eaters."
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b02161f4-505c-4c01-ae33-5c61598c71d7.jpg?1783943156"

        ruling("2022-12-08", "If you discard a card with madness while a spell or ability is resolving, it moves immediately to exile. Continue resolving that spell or ability, noting that the card you discarded is not in your graveyard at this time. Its madness triggered ability will be placed onto the stack once that spell or ability has completely resolved.")
        ruling("2022-12-08", "To determine the total cost of a spell, start with the mana cost or alternative cost (such as a madness cost) you're paying, add any cost increases, then apply any cost reductions. The mana value of the spell is determined by only its mana cost, no matter what the total cost to cast that spell was.")
        ruling("2022-12-08", "If you choose not to cast a card with madness when the madness triggered ability resolves, it's put into your graveyard. Madness doesn't give you another chance to cast it later.")
        ruling("2022-12-08", "If you discard a card with madness to pay the cost of a spell or activated ability, that card's madness triggered ability (and the spell that card becomes, if you choose to cast it) will resolve before the spell or ability the discard paid for.")
        ruling("2022-12-08", "Cards are discarded in a Magic game only from a player's hand. Effects that put cards into a player's graveyard from anywhere else do not cause those cards to be discarded.")
        ruling("2022-12-08", "Madness works independently of why you're discarding the card. You could discard it to pay a cost, because a spell or ability tells you to, or because you have too many cards in your hand during your cleanup step. You can't discard a card with madness just because you want to, though.")
        ruling("2022-12-08", "A card with madness that's discarded counts as having been discarded even though it's put into exile rather than a graveyard. If it was discarded to pay a cost, that cost is still paid. Abilities that trigger when a card is discarded will still trigger.")
        ruling("2022-12-08", "A spell cast for its madness cost is put onto the stack like any other spell. It can be countered, copied, and so on. As it resolves, it's put onto the battlefield if it's a permanent card or into its owner's graveyard if it's an instant or sorcery card.")
        ruling("2022-12-08", "Casting a spell with madness ignores the timing rules based on the card's card type. For example, you can cast a sorcery with madness if you discard it during an opponent's turn.")
        ruling("2013-07-01", "A player can't choose to sacrifice a creature unless they actually control a creature that can be sacrificed. For example, if the action were \"discard three cards,\" a player with two or fewer cards in hand couldn't take the option to counter the spell.")
        ruling("2007-02-01", "As the triggered ability resolves, the active player gets the option to perform the action. If that player declines, the next player in turn order gets the option. As soon as any player performs the action, the spell is countered, but the remaining players still get the option. If all players decline, the spell remains on the stack.")
        ruling("2007-02-01", "When this spell is cast, its \"when you cast\" ability triggers and goes on the stack on top of it.")
    }
}
