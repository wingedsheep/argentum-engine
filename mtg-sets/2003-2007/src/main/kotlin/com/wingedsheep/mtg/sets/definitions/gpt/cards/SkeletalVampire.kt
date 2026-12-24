package com.wingedsheep.mtg.sets.definitions.gpt.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SkeletalVampire = card("Skeletal Vampire") {
    manaCost = "{4}{B}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Vampire Skeleton"
    power = 3
    toughness = 3
    oracleText = "Flying\n" +
        "When this creature enters, create two 1/1 black Bat creature tokens with flying.\n" +
        "{3}{B}{B}, Sacrifice a Bat: Create two 1/1 black Bat creature tokens with flying.\n" +
        "Sacrifice a Bat: Regenerate this creature."

    keywords(Keyword.FLYING)

    val bats = Effects.CreateToken(
        count = 2, power = 1, toughness = 1,
        colors = setOf(Color.BLACK),
        creatureTypes = setOf("Bat"), keywords = setOf(Keyword.FLYING)
    )

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = bats
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{3}{B}{B}"), Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Bat")))
        effect = bats
    }

    activatedAbility {
        cost = Costs.Sacrifice(GameObjectFilter.Permanent.withSubtype("Bat"))
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "62"
        artist = "Wayne Reynolds"
        imageUri = "https://cards.scryfall.io/normal/front/6/9/69251d44-3038-4b64-ab78-fc87f0406ba2.jpg?1783943506"
        ruling("2006-02-01", "You may pay the cost of Skeletal Vampire's activated abilities by sacrificing any Bat, not just a Bat token it created.")
    }
}
