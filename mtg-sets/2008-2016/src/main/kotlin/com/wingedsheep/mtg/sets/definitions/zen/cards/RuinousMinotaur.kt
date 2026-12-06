package com.wingedsheep.mtg.sets.definitions.zen.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Ruinous Minotaur
 * {1}{R}{R}
 * Creature — Minotaur Warrior
 * 5/2
 * Whenever this creature deals damage to an opponent, sacrifice a land.
 *
 * Any damage, not only combat damage. The Minotaur's controller sacrifices the land.
 */
val RuinousMinotaur = card("Ruinous Minotaur") {
    manaCost = "{1}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Minotaur Warrior"
    power = 5
    toughness = 2
    oracleText = "Whenever this creature deals damage to an opponent, sacrifice a land."

    triggeredAbility {
        trigger = Triggers.self.dealsDamage(Recipient.Opponent)
        effect = Effects.Sacrifice(GameObjectFilter.Land, count = 1, target = EffectTarget.Controller)
        description = "Whenever this creature deals damage to an opponent, sacrifice a land."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "145"
        artist = "Raymond Swanland"
        flavorText = "Not every intelligent being is interested in treasure and lost knowledge . . . " +
            "or even the basics of speech."
        imageUri = "https://cards.scryfall.io/normal/front/e/8/e800a3fe-bb1a-45f1-8c81-5ec88ff8647b.jpg?1783942140"
    }
}
