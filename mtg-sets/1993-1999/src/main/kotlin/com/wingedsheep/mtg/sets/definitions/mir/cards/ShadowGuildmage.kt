package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShadowGuildmage = card("Shadow Guildmage") {
    manaCost = "{B}"
    colorIdentity = "UBR"
    typeLine = "Creature — Human Wizard"
    power = 1
    toughness = 1
    oracleText = "{U}, {T}: Put target creature you control on top of its owner's library.\n" +
        "{R}, {T}: This creature deals 1 damage to any target and 1 damage to you."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{U}"), Costs.Tap)
        val t = target(TargetFilter.CreatureYouControl)
        effect = Effects.PutOnTopOfLibrary(t)
    }

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{R}"), Costs.Tap)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t) then Effects.DealDamage(1, EffectTarget.Controller)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "140"
        artist = "Mike Kimble"
        flavorText = "To keep the dead so others may live.\n—Shadow Guild maxim"
        imageUri = "https://cards.scryfall.io/normal/front/b/a/ba3fc11e-db36-430c-920b-31195913c16a.jpg?1783947088"
    }
}
