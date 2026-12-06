package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.AfterResolveDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

/**
 * Wrexial, the Risen Deep — Worldwake #120
 * {3}{U}{U}{B} · Legendary Creature — Kraken · 5/8
 *
 * Islandwalk, swampwalk
 * Whenever Wrexial deals combat damage to a player, you may cast target instant or sorcery card
 * from that player's graveyard without paying its mana cost. If that spell would be put into a
 * graveyard, exile it instead.
 *
 * "That player's graveyard" is the damaged player's — `ownedByTriggeringPlayer()` (Skullsnatcher's
 * shape). The cast happens during resolution (Torrential Gearhulk's shape): the targeted card is
 * offered through [Effects.May] around [Effects.CastFromCollectionWithoutPayingCost], and
 * `insteadOfGraveyard = EXILE` exiles the spell instead of returning it to its owner's graveyard,
 * whether it resolves or is countered.
 */
val WrexialTheRisenDeep = card("Wrexial, the Risen Deep") {
    manaCost = "{3}{U}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Kraken"
    power = 5
    toughness = 8
    oracleText = "Islandwalk, swampwalk (This creature can't be blocked as long as defending player " +
        "controls an Island or a Swamp.)\n" +
        "Whenever Wrexial deals combat damage to a player, you may cast target instant or sorcery card " +
        "from that player's graveyard without paying its mana cost. If that spell would be put into a " +
        "graveyard, exile it instead."

    keywords(Keyword.ISLANDWALK, Keyword.SWAMPWALK)

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.AnyPlayer)
        target(TargetFilter.InstantOrSorceryInGraveyard.ownedByTriggeringPlayer())
        effect = Effects.Pipeline {
            val spell = gather(CardSource.ChosenTargets)
            run(Effects.May(
                Effects.CastFromCollectionWithoutPayingCost(
                    from = spell,
                    insteadOfGraveyard = AfterResolveDestination.EXILE
                )
            ))
        }
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "120"
        artist = "Eric Deschamps"
        imageUri = "https://cards.scryfall.io/normal/front/d/e/deeb989b-aff4-4232-9ae1-c4f73dacf728.jpg?1783942042"
        ruling("2010-03-01", "If you want to cast the targeted card, you cast it as part of the resolution of Wrexial's triggered ability. Timing restrictions based on the card's type are ignored. Other restrictions are not (such as \"Cast [this card] only during your end step\").")
        ruling("2010-03-01", "If you are unable to cast the targeted card (there are no legal targets for the spell, for example), nothing happens when the ability resolves, and the card remains in its owner's graveyard.")
        ruling("2010-03-01", "If you cast a card \"without paying its mana cost,\" you can't pay any alternative costs. On the other hand, if the card has additional costs (such as kicker or multikicker), you may pay those.")
        ruling("2010-03-01", "If you cast the targeted card and it would be put into its owner's graveyard from the stack for any reason (either because it resolves or because it's countered), that card is exiled instead.")
    }
}
