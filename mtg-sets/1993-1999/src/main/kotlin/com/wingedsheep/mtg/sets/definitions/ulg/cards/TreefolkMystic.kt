package com.wingedsheep.mtg.sets.definitions.ulg.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TreefolkMystic = card("Treefolk Mystic") {
    manaCost = "{3}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Treefolk"
    power = 2
    toughness = 4
    oracleText = "Whenever this creature blocks or becomes blocked by a creature, destroy all Auras attached to " +
        "that creature."

    triggeredAbility {
        trigger = Triggers.self.blocksOrBecomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.Pipeline {
            val auras = gather(CardSource.AttachedTo(
                EffectTarget.TriggeringEntity, GameObjectFilter.Enchantment.withSubtype("Aura")
            ))
            destroy(auras)
        }
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "114"
        artist = "DiTerlizzi"
        flavorText = "Urza's wards fell from him like autumn leaves as he entered the dreaming grove. He awoke imprisoned in living wood."
        imageUri = "https://cards.scryfall.io/normal/front/9/6/9697acf5-9bc5-411d-8574-fe6185f18672.jpg?1783946227"
    }
}
