package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val YouAreUnworthyOfMercy = card("You Are Unworthy of Mercy") {
    colorIdentity = ""
    typeLine = "Scheme"
    oracleText = "When you set this scheme in motion, each opponent sacrifices a nonland permanent of their choice. If you control six or more lands, each opponent sacrifices three nonland permanents of their choice instead."

    triggeredAbility {
        trigger = VariantTriggers.setInMotion()
        val opponents = EffectTarget.PlayerRef(Player.EachOpponent)
        effect = Effects.If(
            condition = Conditions.YouControlAtLeast(6, GameObjectFilter.Land),
            then = Effects.Sacrifice(GameObjectFilter.NonlandPermanent, 3, opponents),
            otherwise = Effects.Sacrifice(GameObjectFilter.NonlandPermanent, 1, opponents)
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "359"
        artist = "WolfSkullJack"
        imageUri = "https://cards.scryfall.io/normal/front/d/1/d17f5640-5477-49fd-bedd-4a3d9f768e4f.jpg?1783909529"
        ruling("2024-09-20", "When this scheme's ability resolves, the next opponent in turn order chooses a nonland permanent (or three nonland permanents) they control to sacrifice. Then each other opponent in turn order does the same. Then all of the chosen permanents are sacrificed simultaneously. Opponents will know what choices opponents earlier in the turn order made.")
    }
}
