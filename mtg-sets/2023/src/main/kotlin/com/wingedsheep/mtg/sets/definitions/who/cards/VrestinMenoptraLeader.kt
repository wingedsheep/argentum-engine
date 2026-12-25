package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EntersWithDynamicCounters
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val VrestinMenoptraLeader = card("Vrestin, Menoptra Leader") {
    manaCost = "{X}{G}{G}{W}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Alien Insect Scout"
    power = 0
    toughness = 0
    oracleText = "Flying\n" +
        "Vrestin enters with X +1/+1 counters on it.\n" +
        "When Vrestin enters, create X 1/1 green and white Alien Insect creature tokens with flying.\n" +
        "Whenever you attack with one or more Insects, put a +1/+1 counter on each of them."

    keywords(Keyword.FLYING)

    replacementEffect(EntersWithDynamicCounters(count = DynamicAmounts.castX()))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = DynamicAmounts.castX(),
            creatureTypes = setOf("Alien", "Insect"),
            colors = setOf(Color.GREEN, Color.WHITE),
            keywords = setOf(Keyword.FLYING),
            imageUri = "https://cards.scryfall.io/normal/front/c/8/c832e03c-111a-409e-a88c-6edbb528a239.jpg?1783914702"
        )
    }

    triggeredAbility {
        trigger = Triggers.you.attacks(with = GameObjectFilter.Creature.withSubtype("Insect"))
        effect = Effects.ForEachInGroup(GroupFilter(GameObjectFilter.Creature.youControl().withSubtype("Insect").attacking()), Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 1, EffectTarget.IterationEntity))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "166"
        artist = "Ivan Dedov"
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b117d388-ac94-4e20-84f0-f4d242121d7f.jpg?1783914620"
    }
}
