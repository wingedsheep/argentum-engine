package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SymbioteSpawn = card("Symbiote Spawn") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Symbiote Villain"
    power = 3
    toughness = 2
    oracleText = "When this creature dies, each opponent loses 2 life and you gain 2 life."

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.LoseLife(2, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(2)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "11"
        artist = "Helge C. Balzer"
        flavorText = "The Life Foundation captured Venom and extracted seeds for newborn symbiotes. Symbiotes they could not control."
        imageUri = "https://cards.scryfall.io/normal/front/6/a/6a79e848-ca3e-48d6-8522-f564f6f3e908.jpg?1783905372"
    }
}
