package com.wingedsheep.mtg.sets.definitions.pc2.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val KrondTheDawnClad = card("Krond the Dawn-Clad") {
    manaCost = "{G}{G}{G}{W}{W}{W}"
    colorIdentity = "GW"
    typeLine = "Legendary Creature — Archon"
    power = 6
    toughness = 6
    oracleText = "Flying, vigilance\n" +
        "Whenever Krond attacks, if it's enchanted, exile target permanent."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        interveningIf = Conditions.SourceMatches(GameObjectFilter.Any.enchanted())
        val t = target(TargetFilter.Permanent)
        effect = Effects.Exile(t)
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "99"
        artist = "Zoltan Boros"
        flavorText = "Krond, the personification of the dawn's light, lives to exact justice on his nemesis Vela."
        imageUri = "https://cards.scryfall.io/normal/front/6/3/63d25986-2d71-43b8-b660-502acef9a70c.jpg?1783940595"
        ruling("2012-06-01", "If Krond isn't enchanted when it's declared as an attacking creature, the ability won't trigger. If Krond isn't enchanted when the ability resolves, the ability won't do anything.")
    }
}
