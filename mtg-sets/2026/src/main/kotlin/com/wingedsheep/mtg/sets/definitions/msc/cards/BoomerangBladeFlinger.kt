package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoomerangBladeFlinger = card("Boomerang, Blade Flinger") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Legendary Creature — Human Villain"
    power = 1
    toughness = 3
    oracleText = "Whenever Boomerang attacks, he deals 1 damage to each opponent and you gain 1 life."

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.EachOpponent)) then Effects.GainLife(1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "534"
        artist = "Leroy Steinmann"
        flavorText = "\"I wouldn't want to catch these. They're sharp, you know?\""
        imageUri = "https://cards.scryfall.io/normal/front/6/b/6b9f9d5d-a1b6-4e3a-8b65-69eba94ee990.jpg?1783903102"
    }
}
