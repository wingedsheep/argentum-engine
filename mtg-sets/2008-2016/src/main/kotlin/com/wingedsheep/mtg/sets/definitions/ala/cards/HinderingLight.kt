package com.wingedsheep.mtg.sets.definitions.ala.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.references.Player

/**
 * Hindering Light — Shards of Alara #173 (canonical printing)
 * {W}{U} · Instant
 *
 * Counter target spell that targets you or a permanent you control.
 * Draw a card.
 *
 * Keep Safe with Siren Stormtamer's target: the disjunction of the player half
 * ([CardPredicate.TargetsPlayer]) and the object half ([CardPredicate.TargetsMatching]) of the
 * stack-targeting predicates, so a spell with several targets qualifies as long as one is you or a
 * permanent you control. The draw is unconditional, so an uncounterable target still draws a card.
 */
val HinderingLight = card("Hindering Light") {
    manaCost = "{W}{U}"
    colorIdentity = "WU"
    typeLine = "Instant"
    oracleText = "Counter target spell that targets you or a permanent you control.\nDraw a card."

    spell {
        target(
            TargetFilter(
                baseFilter = GameObjectFilter(
                    cardPredicates = listOf(
                        CardPredicate.Or(
                            listOf(
                                CardPredicate.TargetsPlayer(Player.You),
                                CardPredicate.TargetsMatching(GameObjectFilter.Permanent.youControl()),
                            )
                        )
                    )
                ),
                zone = Zone.STACK
            )
        )
        effect = Effects.CounterSpell() then Effects.DrawCards(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "173"
        artist = "Chris Rahn"
        flavorText = "Centuries of careful practice have elevated the casting of protective spells to an art form. What little offensive magic remains on Bant stands little chance of breaching them."
        imageUri = "https://cards.scryfall.io/normal/front/9/8/98e43870-4bed-4d76-a633-a6326c736d22.jpg?1783942544"
        ruling("2008-10-01", "Hindering Light can target a spell that has multiple targets, as long as at least one of those targets is you or a permanent you control.")
        ruling("2008-10-01", "You may choose to target a spell that “can’t be countered.” If you do, the first part of Hindering Light’s effect won’t do anything, but you’ll still get to draw a card.")
    }
}
