package com.wingedsheep.mtg.sets.definitions.mh2.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.SelfAlternativeCost
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val Asmoranomardicadaistinaculdacar = card("Asmoranomardicadaistinaculdacar") {
    manaCost = ""
    colorIdentity = "BR"
    colorIndicator = "BR"
    typeLine = "Legendary Creature — Human Wizard"
    power = 3
    toughness = 3
    oracleText = "As long as you've discarded a card this turn, you may pay {B/R} to cast this spell.\n" +
        "When Asmoranomardicadaistinaculdacar enters, you may search your library for a card named The Underworld Cookbook, reveal it, put it into your hand, then shuffle.\n" +
        "Sacrifice two Foods: Target creature deals 6 damage to itself."

    selfAlternativeCost = SelfAlternativeCost(
        manaCost = ManaCost.parse("{B/R}"),
        condition = Conditions.CompareAmounts(DynamicAmounts.cardsDiscardedThisTurn(), ComparisonOperator.GTE, 1)
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.May(Patterns.Library.searchLibrary(GameObjectFilter.Any.named("The Underworld Cookbook"), reveal = true))
    }

    activatedAbility {
        cost = Costs.SacrificeMultiple(2, GameObjectFilter.Permanent.withSubtype("Food"))
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(6, t, damageSource = t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "186"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/d/9/d99a9a7d-d9ca-4c11-80ab-e39d5943a315.jpg?1783926821"
        ruling("2021-06-14", "Pronunciation guide available here: https://www.youtube.com/watch?v=NrP62rgFAKQ")
        ruling("2021-06-18", "Asmoranomardicadaistinaculdacar has no mana cost and its mana value is 0. It cannot be cast normally. You'll need an alternative cost (like the one provided by Asmoranomardicadaistinaculdacar's own ability) to be able to cast it.")
        ruling("2021-06-18", "Asmoranomardicadaistinaculdacar doesn't allow you to discard cards. You'll need to find another way to discard a card to allow you to cast it.")
        ruling("2021-06-18", "The target creature of Asmoranomardicadaistinaculdacar's last ability is the source of the damage, not Asmoranomardicadaistinaculdacar itself. If the creature has deathtouch or lifelink, both will apply to the damage it deals to itself.")
        ruling("2021-06-18", "Asmoranomardicadaistinaculdacar is pronounced just like it's spelled.")
        ruling("2024-11-08", "Whatever you do, don't eat the delicious cards.")
        ruling("2024-11-08", "Food is an artifact type. Even though it appears on some creatures, it's never a creature type.")
        ruling("2024-11-08", "You can't sacrifice a Food to pay multiple costs. For example, you can't sacrifice a Food token to activate its own ability and also to activate Maraleaf Rider's ability.")
    }
}
