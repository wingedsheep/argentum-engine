package com.wingedsheep.mtg.sets.definitions.tla.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardDefinition
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.IsYourTurn
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.effects.MayPlayExpiry

/**
 * Hama, the Bloodbender
 * {2}{U/B}{U/B}{U/B}
 * Legendary Creature — Human Warlock
 * 3/3
 *
 * When Hama enters, target opponent mills three cards. Exile up to one noncreature, nonland card
 * from that player's graveyard. For as long as you control Hama, you may cast the exiled card during
 * your turn by waterbending {X} rather than paying its mana cost, where X is its mana value. (While
 * paying a waterbend cost, you can tap your artifacts and creatures to help. Each one pays for {1}.)
 *
 * The ETB triggered ability targets an opponent and, in one resolution, mills them three
 * ([Patterns.Library.mill]), then exiles up to one noncreature/nonland card from *that player's*
 * graveyard (a [CardSource.FromZone] over the target's graveyard filtered to
 * `Noncreature and Nonland`, a [SelectionMode.ChooseUpTo] `1` select, then a move to exile), and
 * finally grants the caster a waterbend-cast permission over the exiled card via
 * [Effects.WaterbendCastFromExile]. That grant stamps a
 * `PlayWithFixedAlternativeManaCostComponent(waterbend = true)` whose fixed cost is the exiled card's
 * mana value — the alternative cost is a waterbend {mana value} (CR 701.67): payable with mana and/or
 * by tapping untapped artifacts/creatures, each {1}. The permission is gated on [IsYourTurn],
 * re-checked on every legal-action query, and lasts [MayPlayExpiry.WhileYouControlSource]: it ends
 * for good once Hama leaves or is stolen, and a Hama that comes back is a new object (CR 400.7).
 */
val HamaTheBloodbender: CardDefinition = card("Hama, the Bloodbender") {
    manaCost = "{2}{U/B}{U/B}{U/B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Warlock"
    power = 3
    toughness = 3
    oracleText = "When Hama enters, target opponent mills three cards. Exile up to one noncreature, " +
        "nonland card from that player's graveyard. For as long as you control Hama, you may cast " +
        "the exiled card during your turn by waterbending {X} rather than paying its mana cost, " +
        "where X is its mana value. (While paying a waterbend cost, you can tap your artifacts and " +
        "creatures to help. Each one pays for {1}.)"

    triggeredAbility {
        trigger = Triggers.self.enters()
        val opponent = target(Targets.Opponent)
        effect = Effects.Pipeline {
            // target opponent mills three cards
            run(Patterns.Library.mill(3, opponent))
            // Exile up to one noncreature, nonland card from that player's graveyard.
            val hamaGraveyard = gather(
                CardSource.FromZone(
                    zone = Zone.GRAVEYARD,
                    player = opponent.asPlayer,
                    filter = GameObjectFilter.Noncreature and GameObjectFilter.Nonland,
                )
            )
            val hamaChosen = chooseUpTo(
                1,
                from = hamaGraveyard,
                prompt = "Exile up to one noncreature, nonland card from that player's graveyard"
            )
            // The exiled card is owned by the target opponent — keep it in that player's
            // exile (a graveyard→exile move doesn't collapse to owner automatically the way a
            // battlefield→exile move does).
            val hamaExiled = moveTracked(hamaChosen, CardDestination.ToZone(Zone.EXILE, opponent.asPlayer))
            // For as long as you control Hama, you may cast the exiled card during your turn by
            // waterbending {its mana value} rather than paying its mana cost.
            run(Effects.WaterbendCastFromExile(
                from = hamaExiled,
                condition = IsYourTurn,
                expiry = MayPlayExpiry.WhileYouControlSource("Hama"),
            ))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "224"
        artist = "Le Vuong"
        imageUri = "https://cards.scryfall.io/normal/front/6/f/6fa1197d-7b19-4d86-81e2-5c87de87757b.jpg?1764121634"
    }
}
