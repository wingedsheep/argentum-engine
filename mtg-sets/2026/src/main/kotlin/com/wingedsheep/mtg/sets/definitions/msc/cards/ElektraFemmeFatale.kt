package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ElektraFemmeFatale = card("Elektra, Femme Fatale") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Human Assassin Hero"
    power = 3
    toughness = 2
    oracleText = "When Elektra enters, you may have her deal 2 damage to you. When you do, she deals 4 damage to " +
        "target creature."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.ReflexiveTrigger(
            action = Effects.DealDamage(2, EffectTarget.Controller),
            optional = true,
        ) {
            val t = target(TargetFilter.Creature)
            effect = Effects.DealDamage(4, t)
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "687"
        artist = "David Seeley"
        flavorText = "\"To look upon me . . . is to see the end of life.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/8/a89e2707-33eb-40b1-a883-bab02995da21.jpg?1783903051"
    }
}
