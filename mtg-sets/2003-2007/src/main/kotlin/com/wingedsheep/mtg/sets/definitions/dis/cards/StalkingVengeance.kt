package com.wingedsheep.mtg.sets.definitions.dis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StalkingVengeance = card("Stalking Vengeance") {
    manaCost = "{5}{R}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Avatar"
    power = 5
    toughness = 5
    oracleText = "Haste\n" +
        "Whenever another creature you control dies, it deals damage equal to its power to target player " +
        "or planeswalker."

    keywords(Keyword.HASTE)

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).dies()
        val t = target(Targets.PlayerOrPlaneswalker)
        effect = Effects.DealDamage(
            DynamicAmounts.powerOf(EffectTarget.TriggeringEntity), t, damageSource = EffectTarget.TriggeringEntity
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "73"
        artist = "Anthony S. Waters"
        flavorText = "Something roams the killing places, sniffing the guilt of the slayers, stalking them on iron paws."
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3585709-db2b-4f0a-98a4-4a07c6467ca3.jpg?1783943418"
    }
}
