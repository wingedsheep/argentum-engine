package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity

val KyrenSniper = card("Kyren Sniper") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Goblin"
    power = 1
    toughness = 1
    oracleText = "At the beginning of your upkeep, you may have this creature deal 1 damage to target player or " +
        "planeswalker."

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.May(Effects.DealDamage(1, t))
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "199"
        artist = "Carl Critchlow"
        flavorText = "Kyren goblins always act behind the scenes—even in battle."
        imageUri = "https://cards.scryfall.io/normal/front/4/d/4df99e19-0b1e-48ec-a146-38cf147eab61.jpg?1783945937"
    }
}
