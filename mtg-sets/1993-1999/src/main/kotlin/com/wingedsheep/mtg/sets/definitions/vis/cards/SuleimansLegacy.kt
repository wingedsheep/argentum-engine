package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SuleimansLegacy = card("Suleiman's Legacy") {
    manaCost = "{R}{W}"
    colorIdentity = "WR"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, destroy all Djinns and Efreets. They can't be regenerated.\n" +
        "Whenever a Djinn or Efreet enters, destroy it. It can't be regenerated."

    val djinnOrEfreet = GameObjectFilter.Permanent.withAnySubtype("Djinn", "Efreet")

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.DestroyAll(djinnOrEfreet, noRegenerate = true)
    }

    triggeredAbility {
        trigger = Triggers.a(djinnOrEfreet).enters()
        effect = Effects.Destroy(EffectTarget.TriggeringEntity, noRegenerate = true)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "138"
        artist = "Kaja Foglio"
        flavorText = "With Suleiman's ascension to power, the djinn and efreets of ancient Rabiah learned humility."
        imageUri = "https://cards.scryfall.io/normal/front/3/a/3a15e970-e605-425a-b4ec-391d9cacde38.jpg?1783946977"
        ruling("2004-10-04", "Does nothing to Djinns or Efreets that phase in while it is on the battlefield.")
    }
}
