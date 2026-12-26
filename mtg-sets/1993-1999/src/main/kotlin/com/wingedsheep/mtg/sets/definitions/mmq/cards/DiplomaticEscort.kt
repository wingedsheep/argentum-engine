package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val DiplomaticEscort = card("Diplomatic Escort") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Human Spellshaper"
    power = 1
    toughness = 1
    oracleText = "{U}, {T}, Discard a card: Counter target spell or ability that targets a creature."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap, Costs.DiscardCard)
        val targetsCreature = CardPredicate.TargetsMatching(GameObjectFilter.Creature)
        target(
            TargetFilter(
                GameObjectFilter(
                    anyOf = listOf(
                        GameObjectFilter(cardPredicates = listOf(targetsCreature)),
                        GameObjectFilter(cardPredicates = listOf(CardPredicate.IsActivatedOrTriggeredAbility, targetsCreature))
                    )
                ),
                zone = Zone.STACK
            )
        )
        effect = Effects.CounterSpellOrAbility()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "74"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/9356bdbb-d647-4f51-a7a3-18ecea898a7f.jpg?1783945967"
    }
}
