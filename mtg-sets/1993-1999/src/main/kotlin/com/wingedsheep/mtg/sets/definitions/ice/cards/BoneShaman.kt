package com.wingedsheep.mtg.sets.definitions.ice.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CreaturesDamagedBySourceAreDoomed
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BoneShaman = card("Bone Shaman") {
    manaCost = "{2}{R}{R}"
    colorIdentity = "BR"
    typeLine = "Creature — Giant Shaman"
    power = 3
    toughness = 3
    oracleText = "{B}: Until end of turn, this creature gains \"Creatures dealt damage by this creature this turn " +
        "can't be regenerated this turn.\""

    activatedAbility {
        cost = Costs.Mana("{B}")
        effect = Effects.ForEachInGroup(
            GroupFilter(GameObjectFilter.Creature.wasDealtDamageBySourceThisTurn()),
            Effects.CantBeRegenerated(EffectTarget.IterationEntity)
        ) then Effects.GrantStaticAbility(
            CreaturesDamagedBySourceAreDoomed(exileInsteadOfDying = false),
            EffectTarget.Self
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "176"
        artist = "Anson Maddocks"
        flavorText = "Rattle me bones as I cross the floor\nAnd the bones in your grave will rattle no more."
        imageUri = "https://cards.scryfall.io/normal/front/0/a/0a5e3d54-4dc4-482b-8ecc-bb819ba03d2c.jpg?1783947492"
    }
}
