package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val Sarcomancy = card("Sarcomancy") {
    manaCost = "{B}"
    colorIdentity = "B"
    typeLine = "Enchantment"
    oracleText = "When this enchantment enters, create a 2/2 black Zombie creature token.\n" +
        "At the beginning of your upkeep, if there are no Zombies on the battlefield, this enchantment " +
        "deals 1 damage to you."

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(2, 2, setOf(Color.BLACK), setOf("Zombie"))
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.AnyPlayerControls(GameObjectFilter.Permanent.withSubtype("Zombie"), negate = true)
        effect = Effects.DealDamage(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "154"
        artist = "Daren Bader"
        imageUri = "https://cards.scryfall.io/normal/front/e/b/eb5730f5-a44c-4f75-a26f-90815cfcd31e.jpg?1783946635"
    }
}
