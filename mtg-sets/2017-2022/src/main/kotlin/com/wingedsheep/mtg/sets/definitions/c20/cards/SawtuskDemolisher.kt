package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SawtuskDemolisher = card("Sawtusk Demolisher") {
    manaCost = "{4}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Beast"
    power = 6
    toughness = 6
    oracleText = "Mutate {3}{G} (If you cast this spell for its mutate cost, put it over or under target non-Human " +
        "creature you own. They mutate into the creature on top plus all abilities from under it.)\n" +
        "Trample\n" +
        "Whenever this creature mutates, destroy target noncreature permanent. Its controller creates a " +
        "3/3 green Beast creature token."

    keywordAbility(KeywordAbility.mutate("{3}{G}"))

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.self.mutates()
        val t = target(TargetFilter.NoncreaturePermanent)
        effect = Effects.Destroy(t) then
            Effects.CreateToken(
                power = 3,
                toughness = 3,
                colors = setOf(Color.GREEN),
                creatureTypes = setOf("Beast"),
                controller = EffectTarget.TargetController,
                imageUri = "https://cards.scryfall.io/normal/front/c/a/ca8e8a9a-d673-4644-9eec-f4f549307d9b.jpg?1793363664",
            )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "64"
        artist = "Aaron Miller"
        imageUri = "https://cards.scryfall.io/normal/front/5/7/574d1a02-a403-4b6e-8ce0-a472325c9c2c.jpg?1783931210"
        ruling("2020-04-17", "If the target noncreature permanent is an illegal target by the time Sawtusk Demolisher’s last ability tries to resolve, the ability won’t resolve. No player will create a Beast token. If the target is legal but not destroyed (most likely because it has indestructible), its controller does create a Beast token.")
    }
}
