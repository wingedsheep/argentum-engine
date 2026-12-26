package com.wingedsheep.mtg.sets.definitions.mmq.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.PreventionDirection
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val IgnobleSoldier = card("Ignoble Soldier") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Soldier"
    power = 3
    toughness = 1
    oracleText = "Whenever this creature becomes blocked, prevent all combat damage that would be dealt by it this " +
        "turn."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked()
        effect = Effects.PreventDamage(EffectTarget.Self, direction = PreventionDirection.FromTarget, combatOnly = true)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "22"
        artist = "Mark Romanoski"
        flavorText = "Cowardice is a term invented by those with no cunning."
        imageUri = "https://cards.scryfall.io/normal/front/6/7/676a2506-17f8-4b8e-be0c-eacc0fe972f6.jpg?1783945980"
    }
}
