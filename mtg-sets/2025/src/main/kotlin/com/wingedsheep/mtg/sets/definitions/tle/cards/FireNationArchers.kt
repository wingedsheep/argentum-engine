package com.wingedsheep.mtg.sets.definitions.tle.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val FireNationArchers = card("Fire Nation Archers") {
    manaCost = "{3}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Human Archer"
    power = 3
    toughness = 4
    oracleText = "Reach (This creature can block creatures with flying.)\n" +
        "{5}: This creature deals 2 damage to each opponent. Create a 2/2 red Soldier creature token."

    keywords(Keyword.REACH)

    activatedAbility {
        cost = Costs.Mana("{5}")
        effect = Effects.DealDamage(2, EffectTarget.PlayerRef(Player.EachOpponent)) then
            Effects.CreateToken(2, 2, setOf(Color.RED), setOf("Soldier"), count = 1)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "237"
        artist = "Shiyu"
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e83ee667-7726-42e9-9483-6cfc6f9ce638.jpg?1783904779"
    }
}
