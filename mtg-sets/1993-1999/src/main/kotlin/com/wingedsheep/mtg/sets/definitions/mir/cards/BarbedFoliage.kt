package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BarbedFoliage = card("Barbed Foliage") {
    manaCost = "{2}{G}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment"
    oracleText = "Whenever a creature attacks you, it loses flanking until end of turn.\n" +
        "Whenever a creature without flying attacks you, this enchantment deals 1 damage to it."

    triggeredAbility {
        trigger = Triggers.a(GameObjectFilter.Creature.attackingPlayer(EffectTarget.Controller)).attacks()
        effect = Effects.RemoveKeyword(Keyword.FLANKING, EffectTarget.TriggeringEntity)
    }

    triggeredAbility {
        trigger = Triggers.a(
            GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING).attackingPlayer(EffectTarget.Controller)
        ).attacks()
        effect = Effects.DealDamage(1, EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "207"
        artist = "Mark Poole"
        imageUri = "https://cards.scryfall.io/normal/front/1/2/1220fdd1-e4b0-4175-9b8a-178f6a84b8e6.jpg?1783947069"
    }
}
