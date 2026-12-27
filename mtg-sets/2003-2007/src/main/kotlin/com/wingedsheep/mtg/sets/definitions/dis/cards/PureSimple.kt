package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.CardLayout
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val PureSimple = card("Pure // Simple") {
    colorIdentity = "WRG"

    layout = CardLayout.SPLIT

    face("Pure") {
        manaCost = "{1}{R}{G}"
        typeLine = "Sorcery"
        oracleText = "Destroy target multicolored permanent."

        spell {
            effect = Effects.Destroy(target(TargetFilter(GameObjectFilter.Multicolored)))
        }
    }

    face("Simple") {
        manaCost = "{1}{G}{W}"
        typeLine = "Sorcery"
        oracleText = "Destroy all Auras and Equipment."

        spell {
            effect = Effects.DestroyAll(GameObjectFilter.Permanent.withAnySubtype("Aura", "Equipment"))
        }
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "154"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3a5d913-0b78-4918-87cf-0bb33b9d120e.jpg?1783943385"
    }
}
