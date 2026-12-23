package com.wingedsheep.mtg.sets.definitions.hml.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val MesaFalcon = card("Mesa Falcon") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Bird"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "{1}{W}: This creature gets +0/+1 until end of turn."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.Mana("{1}{W}")
        effect = Effects.ModifyStats(0, 1, EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "10a"
        artist = "Mark Poole"
        flavorText = "\"The faith of Serra is borne on wings of hope.\"\n—Gulsen, Abbey Matron"
        imageUri = "https://cards.scryfall.io/normal/front/7/c/7c2c7004-691b-4385-ad9b-60b93d474ebd.jpg?1783947302"
    }
}
