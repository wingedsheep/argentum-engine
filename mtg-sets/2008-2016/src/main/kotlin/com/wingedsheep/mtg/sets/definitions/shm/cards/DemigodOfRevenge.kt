package com.wingedsheep.mtg.sets.definitions.shm.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Demigod of Revenge
 * {B/R}{B/R}{B/R}{B/R}{B/R}
 * Creature — Spirit Avatar
 * 5/4
 * Flying, haste
 * When you cast this spell, return all cards named Demigod of Revenge from your graveyard to the
 * battlefield.
 *
 * A *cast* trigger: it resolves before the Demigod spell itself, and still resolves if that spell is
 * countered first — then the countered Demigod is in the graveyard and comes back too. The spell on
 * the stack is not in the graveyard, so an uncountered Demigod never "returns" itself. The gather
 * happens on resolution, so only Demigods in your graveyard at that moment return.
 */
val DemigodOfRevenge = card("Demigod of Revenge") {
    manaCost = "{B/R}{B/R}{B/R}{B/R}{B/R}"
    colorIdentity = "BR"
    typeLine = "Creature — Spirit Avatar"
    power = 5
    toughness = 4
    oracleText = "Flying, haste\n" +
        "When you cast this spell, return all cards named Demigod of Revenge from your graveyard to the battlefield."

    keywords(Keyword.FLYING, Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.isCast()
        effect = Effects.Pipeline {
            val demigods = gather(
                CardSource.FromZone(
                    zone = Zone.GRAVEYARD,
                    player = Player.You,
                    filter = GameObjectFilter(
                        cardPredicates = listOf(CardPredicate.NameEquals("Demigod of Revenge"))
                    ),
                )
            )
            move(demigods, CardDestination.ToZone(Zone.BATTLEFIELD))
        }
        description = "When you cast this spell, return all cards named Demigod of Revenge from your " +
            "graveyard to the battlefield."
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "183"
        artist = "Jim Murray"
        flavorText = "\"His laugh, a bellowing, deathly din, slices through the heavens, making them bleed.\"\n—The Seer's Parables"
        imageUri = "https://cards.scryfall.io/normal/front/c/f/cfe235a9-9ecb-49a9-b91c-18e9725550cd.jpg?1783942728"
        ruling("2008-05-01", "This ability triggers when you cast Demigod of Revenge as a spell. It won't trigger if Demigod of Revenge is put directly onto the battlefield.")
        ruling("2008-05-01", "The triggered ability will resolve before Demigod of Revenge will.")
        ruling("2008-05-01", "If Demigod of Revenge is countered before its triggered ability resolves, the ability will still resolve. It will return that Demigod of Revenge from your graveyard to the battlefield, as well as any others.")
    }
}
