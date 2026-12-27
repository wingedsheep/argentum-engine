package com.wingedsheep.mtg.sets.definitions.spe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GhostSpiderGwenStacy = card("Ghost-Spider, Gwen Stacy") {
    manaCost = "{3}{R}{R}"
    colorIdentity = "R"
    typeLine = "Legendary Creature — Spider Human Hero"
    power = 4
    toughness = 4
    oracleText = "Menace (This creature can't be blocked except by two or more creatures.)\n" +
        "Whenever Ghost-Spider attacks, she deals X damage to defending player, where X is the number of attacking creatures."

    keywords(Keyword.MENACE)

    triggeredAbility {
        trigger = Triggers.self.attacks()
        effect = Effects.DealDamage(
            DynamicAmounts.battlefield(Player.Each, GameObjectFilter.Creature.attacking()).count(),
            EffectTarget.PlayerRef(Player.DefendingPlayer)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "14"
        artist = "Xabi Gaztelua"
        flavorText = "\"No, it's fine. I'm late for practice again, but sure, I have time for a runaway bus.\""
        imageUri = "https://cards.scryfall.io/normal/front/f/a/fa0ccd32-63c8-47a2-8de1-5845dad8e682.jpg?1783905370"
        ruling("2025-09-19", "Count the number of attacking creatures as Ghost-Spider's ability resolves. If a player responded to the ability by removing creatures from combat, this may be different than the number of creatures that were attacking as the ability triggered.")
    }
}
