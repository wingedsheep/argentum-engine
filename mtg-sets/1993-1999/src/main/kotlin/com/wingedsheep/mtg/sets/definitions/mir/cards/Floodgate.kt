package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Floodgate = card("Floodgate") {
    manaCost = "{3}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Wall"
    power = 0
    toughness = 5
    oracleText = "Defender\n" +
        "When this creature has flying, sacrifice it.\n" +
        "When this creature leaves the battlefield, it deals damage to each nonblue creature without " +
        "flying equal to half the number of Islands you control, rounded down."

    keywords(Keyword.DEFENDER)

    stateTriggeredAbility {
        condition = Conditions.SourceMatches(GameObjectFilter.Any.withKeyword(Keyword.FLYING))
        effect = Effects.SacrificeTarget(EffectTarget.Self)
        description = "When this creature has flying, sacrifice it"
    }

    triggeredAbility {
        trigger = Triggers.self.leaves()
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.notColor(Color.BLUE).withoutKeyword(Keyword.FLYING),
            Effects.DealDamage(
                DynamicAmounts.count(Player.You, Zone.BATTLEFIELD, GameObjectFilter.Land.withSubtype("Island")) / 2,
                EffectTarget.IterationEntity
            )
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "67"
        artist = "Jeff Miracola"
        flavorText = "\"Quick, Rhirhok—teach me to swim!\"\n—Makht, goblin casualty"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fb2f594d-e608-444b-b81f-836de2452868.jpg?1783947109"
        ruling("2022-12-08", "Floodgate’s first triggered ability is a state trigger. It won’t trigger again while the ability is on the stack, but if the ability is countered and Floodgate still has flying, it will trigger again immediately.")
    }
}
