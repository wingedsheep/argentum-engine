package com.wingedsheep.mtg.sets.definitions.clb.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ChainDevil = card("Chain Devil") {
    manaCost = "{3}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Devil"
    power = 4
    toughness = 2
    oracleText = "Animate Chains — When this creature enters, each player sacrifices a nontoken creature of their " +
        "choice."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.Sacrifice(GameObjectFilter.Creature.nontoken(), 1, EffectTarget.PlayerRef(Player.Each))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "120"
        artist = "Bartek Fedyczak"
        flavorText = "To these fiends, there's no symphony more beautiful than the melodies of rattling chains and ripping flesh."
        imageUri = "https://cards.scryfall.io/normal/front/3/b/3b434c1d-792e-4ca7-aea0-938e85fe167c.jpg?1783922765"
    }
}
