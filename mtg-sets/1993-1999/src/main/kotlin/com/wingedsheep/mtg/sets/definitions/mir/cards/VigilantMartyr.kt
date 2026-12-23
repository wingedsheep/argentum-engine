package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate

val VigilantMartyr = card("Vigilant Martyr") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Cleric"
    power = 1
    toughness = 1
    oracleText = "Sacrifice this creature: Regenerate target creature.\n" +
        "{W}{W}, {T}, Sacrifice this creature: Counter target spell that targets an enchantment."

    activatedAbility {
        cost = Costs.SacrificeSelf
        val creature = target(TargetFilter.Creature)
        effect = Effects.Regenerate(creature)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}{W}"), Costs.Tap, Costs.SacrificeSelf)
        target(TargetFilter(
            GameObjectFilter(cardPredicates = listOf(CardPredicate.TargetsMatching(GameObjectFilter.Enchantment))),
            zone = Zone.STACK
        ))
        effect = Effects.CounterSpell()
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "45"
        artist = "Rebecca Guay"
        imageUri = "https://cards.scryfall.io/normal/front/a/0/a02e3c10-cc21-4e06-a987-b03aee61bd50.jpg?1783947114"
    }
}
