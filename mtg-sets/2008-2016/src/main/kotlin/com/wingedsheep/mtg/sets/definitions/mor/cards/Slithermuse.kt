package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.minus
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Slithermuse — Morningtide #50
 * {2}{U}{U} · Creature — Elemental · 3/3
 *
 * When this creature leaves the battlefield, choose an opponent. If that player has more cards in
 * hand than you, draw cards equal to the difference.
 * Evoke {3}{U}
 *
 * "Choose an opponent" is a resolution-time choice, not a target ([Effects.ChooseOpponent]); the
 * pick rides the resolution's chosen-opponent slot, so it still reads after Slithermuse itself has
 * left the battlefield. The difference is floored at zero, so an opponent with no more cards than
 * you draws you nothing.
 */
val Slithermuse = card("Slithermuse") {
    manaCost = "{2}{U}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Elemental"
    power = 3
    toughness = 3
    oracleText = "When this creature leaves the battlefield, choose an opponent. If that player has more " +
        "cards in hand than you, draw cards equal to the difference.\nEvoke {3}{U} (You may cast this " +
        "spell for its evoke cost. If you do, it's sacrificed when it enters.)"

    evoke = "{3}{U}"

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ChooseOpponent() then Effects.DrawCards(
            DynamicAmounts.nonNegative(
                DynamicAmounts.zone(Player.ChosenOpponent, Zone.HAND).count() -
                    DynamicAmounts.zone(Player.You, Zone.HAND).count()
            )
        )
        description = "When this creature leaves the battlefield, choose an opponent. If that player has " +
            "more cards in hand than you, draw cards equal to the difference."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "50"
        artist = "Steven Belledin"
        imageUri = "https://cards.scryfall.io/normal/front/2/e/2ec9df4e-2ee7-4c77-91b0-ad6e624340cd.jpg?1783942795"
        ruling(
            "2008-04-01",
            "You choose an opponent when the ability resolves. Once you determine how many more cards than " +
                "you that player has, that number is locked in as the amount you'll draw."
        )
    }
}
