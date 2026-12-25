package com.wingedsheep.mtg.sets.definitions.lcc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Subtype
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.predicates.CardPredicate
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val WrathfulRaptors = card("Wrathful Raptors") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dinosaur"
    power = 5
    toughness = 5
    oracleText = "Trample\n" +
        "Whenever a Dinosaur you control is dealt damage, it deals that much damage to any target that " +
        "isn't a Dinosaur."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.youControl().withSubtype("Dinosaur")).isDealtDamage()
        val t = target(Targets.Any(GameObjectFilter.Any.withCardPredicate(CardPredicate.Not(CardPredicate.HasSubtype(Subtype.DINOSAUR)))))
        effect = Effects.DealDamage(DynamicAmounts.triggerDamageAmount(), t, damageSource = EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "56"
        artist = "April Prime"
        flavorText = "They gulp down their prey on the run, claws dripping with blood as they hunt for their next meal."
        imageUri = "https://cards.scryfall.io/normal/front/c/3/c3325df6-93ff-48f7-bf77-948053c15d64.jpg?1783913917"
        ruling("2023-11-10", "If lethal damage is dealt to a Dinosaur you control while you control Wrathful Raptors, Wrathful Raptors's last ability still triggers.")
        ruling("2023-11-10", "If multiple sources deal damage to a Dinosaur you control while you control Wrathful Raptors, most likely because multiple creatures blocked that Dinosaur, Wrathful Raptors's last ability triggers only once.")
        ruling("2023-11-10", "If Wrathful Raptors and one or more other Dinosaurs you control are dealt damage at the same time, Wrathful Raptors's ability triggers for itself and for each of those Dinosaurs, regardless of whether or not Wrathful Raptors was dealt lethal damage.")
        ruling("2023-11-10", "\"Any target that isn't a Dinosaur\" means any non-Dinosaur creature, any planeswalker or battle, or any player (no matter how old they are).")
    }
}
