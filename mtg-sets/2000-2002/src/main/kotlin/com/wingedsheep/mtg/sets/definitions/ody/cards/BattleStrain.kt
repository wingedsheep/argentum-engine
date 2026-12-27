package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BattleStrain = card("Battle Strain") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature blocks, this enchantment deals 1 damage to that creature's controller."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature).blocks()
        effect = Effects.DealDamage(1, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "177"
        artist = "Dave Dorman"
        flavorText = "The pits swallow the weak as predators swallow prey."
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee1be893-1287-40a3-81d6-271df3154b45.jpg?1783945234"
    }
}
