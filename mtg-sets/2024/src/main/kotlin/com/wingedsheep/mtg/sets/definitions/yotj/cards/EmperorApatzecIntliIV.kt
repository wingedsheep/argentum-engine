package com.wingedsheep.mtg.sets.definitions.yotj.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val EmperorApatzecIntliIV = card("Emperor Apatzec Intli IV") {
    manaCost = "{R}{G}{W}"
    colorIdentity = "GRW"
    typeLine = "Legendary Creature — Human Noble"
    power = 3
    toughness = 4
    oracleText = "Whenever another creature you control enters, that creature perpetually gains haste if its power is 4 or greater. If its toughness is 4 or greater, you gain 4 life. If its mana value is 4 or greater, seek a creature card."

    triggeredAbility {
        trigger = Triggers.another(GameObjectFilter.Creature.youControl()).enters()
        val creature = EffectTarget.TriggeringEntity
        effect = Effects.If(
            Conditions.EntityMatches(creature, GameObjectFilter.Creature.powerAtLeast(4)),
            Effects.GrantKeywordPerpetually(Keyword.HASTE, creature)
        ) then Effects.If(
            Conditions.EntityMatches(creature, GameObjectFilter.Creature.toughnessAtLeast(4)),
            Effects.GainLife(4)
        ) then Effects.If(
            Conditions.EntityMatches(creature, GameObjectFilter.Creature.manaValueAtLeast(4)),
            Patterns.Library.seek(GameObjectFilter.Creature)
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "21"
        artist = "Johan Grenier"
        imageUri = "https://cards.scryfall.io/normal/front/b/6/b6987c56-8bd5-40b6-8e4f-44d2dab801d6.jpg?1783911504"
    }
}
