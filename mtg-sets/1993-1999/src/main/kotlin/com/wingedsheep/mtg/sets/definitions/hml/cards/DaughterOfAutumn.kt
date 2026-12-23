package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val DaughterOfAutumn = card("Daughter of Autumn") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "WG"
    typeLine = "Legendary Creature — Avatar"
    power = 2
    toughness = 4
    oracleText = "{W}: The next 1 damage that would be dealt to target white creature this turn is dealt to " +
        "Daughter of Autumn instead."

    activatedAbility {
        cost = Costs.Mana("{W}")
        val creature = target(TargetFilter(GameObjectFilter.Creature.withColor(Color.WHITE)))
        effect = Effects.RedirectNextDamage(
            protectedTargets = listOf(creature),
            redirectTo = EffectTarget.Self,
            amount = 1
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "85"
        artist = "Margaret Organ-Kean"
        flavorText = "\"Those who say that Serra is dead have never met the Autumn Willow's daughters. They are as kind and as generous as Serra would wish us to be.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/9/7/972e9c59-f340-414c-b55b-39d46dd97e8e.jpg?1783947280"
    }
}
