package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val RakdosIckspitter = card("Rakdos Ickspitter") {
    manaCost = "{1}{B}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Thrull"
    power = 1
    toughness = 1
    oracleText = "{T}: This creature deals 1 damage to target creature and that creature's controller loses 1 life."

    activatedAbility {
        cost = Costs.Tap
        val t = target(TargetFilter.Creature)
        effect = Effects.DealDamage(1, t) then
            Effects.LoseLife(1, EffectTarget.PlayerRef(Player.ControllerOf("target creature", t)))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "128"
        artist = "Christopher Rush"
        flavorText = "\"Our thrulls dissolve from the inside out in a matter of days. Shoddy work, but they're a scream while they last.\"\n—Uzric, Rakdos guildmage"
        imageUri = "https://cards.scryfall.io/normal/front/c/0/c007b10b-2701-4bac-8b95-8fc7dcfb9e21.jpg?1783943395"
    }
}
