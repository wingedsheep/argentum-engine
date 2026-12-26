package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LavaRunner = card("Lava Runner") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Lizard"
    power = 2
    toughness = 2
    oracleText = "Haste\n" +
        "Whenever this creature becomes the target of a spell or ability, that spell or ability's " +
        "controller sacrifices a land of their choice."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.self.becomesTarget()
        effect = Effects.Sacrifice(GameObjectFilter.Land, 1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "200"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/0/9/09d0fbe6-6ce1-4b95-afb7-a7386b5033cf.jpg?1783945936"
    }
}
