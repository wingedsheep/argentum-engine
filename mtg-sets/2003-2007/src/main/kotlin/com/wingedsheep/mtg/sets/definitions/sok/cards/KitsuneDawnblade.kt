package com.wingedsheep.mtg.sets.definitions.sok.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KitsuneDawnblade = card("Kitsune Dawnblade") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Fox Samurai"
    power = 2
    toughness = 3
    oracleText = "Bushido 1 (Whenever this creature blocks or becomes blocked, it gets +1/+1 until end of turn.)\n" +
        "When this creature enters, you may tap target creature."

    keywordAbility(KeywordAbility.bushido(1))

    triggeredAbility {
        trigger = Triggers.self.enters()
        val t = target(TargetFilter.Creature)
        effect = Effects.May(Effects.Tap(t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "16"
        artist = "Carl Critchlow"
        imageUri = "https://cards.scryfall.io/normal/front/b/0/b09ab22e-aa22-4d6b-87c6-970563486f21.jpg?1783944170"
    }
}
