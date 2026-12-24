package com.wingedsheep.mtg.sets.definitions.dmc.cards

import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.values.EntityNumericProperty

val ManaCannons = card("Mana Cannons") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "Whenever you cast a multicolored spell, this enchantment deals X damage to any target, where X is " +
        "the number of colors that spell is."

    triggeredAbility {
        trigger = Triggers.you.casts(GameObjectFilter.Multicolored)
        val t = target(Targets.Any)
        effect = Effects.DealDamage(DynamicAmounts.propertyOf(EffectTarget.TriggeringEntity, EntityNumericProperty.ColorCount), t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "7"
        artist = "Sidharth Chaturvedi"
        flavorText = "\"I hate the smell of charred Phyrexian, but it sure beats the alternative!\"\n—Jaya"
        imageUri = "https://cards.scryfall.io/normal/front/5/b/5ba12cfc-36d3-4f9c-950e-3ed8b8f105fd.jpg?1783921477"
    }
}
