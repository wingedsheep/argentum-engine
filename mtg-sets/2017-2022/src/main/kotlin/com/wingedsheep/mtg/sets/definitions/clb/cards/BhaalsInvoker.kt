package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BhaalsInvoker = card("Bhaal's Invoker") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Dragon Shaman"
    power = 4
    toughness = 2
    oracleText = "Scorching Ray — {8}: This creature deals 4 damage to each opponent."

    activatedAbility {
        cost = Costs.Mana("{8}")
        effect = Effects.DealDamage(4, EffectTarget.PlayerRef(Player.EachOpponent))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "163"
        artist = "Deruchenko Alexander"
        flavorText = "\"The Lord of Murder has freed me from the shackles of mortal laws and gifted me with fire to carry out his will.\""
        imageUri = "https://cards.scryfall.io/normal/front/3/f/3fd3e535-8412-4f79-a2b1-dfda9db1c496.jpg?1783922744"
    }
}
