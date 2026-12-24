package com.wingedsheep.mtg.sets.definitions.bok.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.div
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val HeartlessHidetsugu = card("Heartless Hidetsugu") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Ogre Shaman"
    power = 4
    toughness = 3
    oracleText = "{T}: Heartless Hidetsugu deals damage to each player equal to half that player's life total, " +
        "rounded down."

    activatedAbility {
        cost = Costs.Tap
        effect = Effects.ForEachPlayer(Player.Each, Effects.DealDamage(DynamicAmounts.lifeTotal(Player.You) / 2, EffectTarget.Controller))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "107"
        artist = "Carl Critchlow"
        flavorText = "Hidetsugu held over a dozen oni in blood oath. At his touch, rocks scorched. At his word, cities burned."
        imageUri = "https://cards.scryfall.io/normal/front/4/a/4a3ab177-d9ab-46bf-bd92-20a9ecf2d0ad.jpg?1783944189"
    }
}
