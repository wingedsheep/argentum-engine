package com.wingedsheep.mtg.sets.definitions.nph.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.revealFromOpeningHand
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Chancellor of the Spires — New Phyrexia #31
 * {4}{U}{U}{U} · Creature — Phyrexian Sphinx · 5/7
 *
 * The opening-hand reveal (CR 103.6b) follows Providence: no `fireOnPlayer`, because "the first
 * upkeep" is the game's first upkeep whoever's turn it is. Each revealed copy creates its own
 * delayed trigger, so two copies mill fourteen (2011-06-01 ruling).
 *
 * The enters trigger follows Goblin Dark-Dwellers: the card is targeted on the stack and cast
 * during resolution; declining or being unable to cast it leaves it in its owner's graveyard. No
 * exile rider, so the resolved spell goes to its owner's graveyard as usual.
 */
val ChancellorOfTheSpires = card("Chancellor of the Spires") {
    manaCost = "{4}{U}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Phyrexian Sphinx"
    power = 5
    toughness = 7
    oracleText = "You may reveal this card from your opening hand. If you do, at the beginning of the " +
        "first upkeep, each opponent mills seven cards.\n" +
        "Flying\n" +
        "When this creature enters, you may cast target instant or sorcery card from an opponent's " +
        "graveyard without paying its mana cost."

    revealFromOpeningHand(
        Effects.CreateDelayedTrigger(
            step = Step.UPKEEP,
            effect = Patterns.Library.mill(7, EffectTarget.PlayerRef(Player.EachOpponent))
        )
    )

    keywords(Keyword.FLYING)

    triggeredAbility {
        trigger = Triggers.self.enters()
        target(
            TargetFilter(
                GameObjectFilter.InstantOrSorcery.ownedByOpponent(),
                zone = Zone.GRAVEYARD,
            )
        )
        effect = Effects.Pipeline {
            val card = gather(CardSource.ChosenTargets)
            run(
                Effects.May(
                    Effects.CastFromCollectionWithoutPayingCost(card),
                    descriptionOverride = "You may cast target instant or sorcery card from an opponent's " +
                        "graveyard without paying its mana cost.",
                )
            )
        }
        description = "When this creature enters, you may cast target instant or sorcery card from an " +
            "opponent's graveyard without paying its mana cost."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "31"
        artist = "Nils Hamm"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1e06e16-96fa-4611-b4a9-512eeeeddd3c.jpg?1783941321"
        ruling(
            "2021-03-19",
            "A player's \"opening hand\" is the hand of cards the player has after all players have taken " +
                "mulligans. If players have any cards in hand that allow actions to be taken with them from a " +
                "player's opening hand, the starting player takes all such actions first in any order, followed " +
                "by each other player in turn order. Then the first turn begins."
        )
        ruling(
            "2011-06-01",
            "If you reveal more than one Chancellor of the Spires from your opening hand, each opponent will " +
                "put the top seven cards of their library into their graveyard that many times (for a total of " +
                "fourteen, twenty-one, or twenty-eight cards)."
        )
        ruling(
            "2011-06-01",
            "The instant or sorcery card you target with the \"enters\" triggered ability is cast as part of " +
                "the resolution of that ability. Timing restrictions based on the card's type are ignored. Other " +
                "restrictions, such as \"Cast [this card] only during combat,\" are not."
        )
        ruling(
            "2011-06-01",
            "If you are unable to cast the card, perhaps because there are no legal targets available, the " +
                "card remains in its owner's graveyard."
        )
        ruling(
            "2011-06-01",
            "You may pay additional costs, such as kicker costs, of the instant or sorcery card."
        )
        ruling(
            "2011-06-01",
            "If the card has any mandatory additional costs, then you must pay them in order to cast the spell."
        )
    }
}
