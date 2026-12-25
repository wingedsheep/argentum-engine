package com.wingedsheep.mtg.sets.definitions.exo.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val PygmyTroll = card("Pygmy Troll") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Troll"
    power = 1
    toughness = 1
    oracleText = "Whenever this creature becomes blocked by a creature, this creature gets +1/+1 until end of turn.\n" +
        "{G}: Regenerate this creature."

    triggeredAbility {
        trigger = Triggers.self.becomesBlocked(by = GameObjectFilter.Creature)
        effect = Effects.ModifyStats(1, 1, EffectTarget.Self)
    }

    activatedAbility {
        cost = Costs.Mana("{G}")
        effect = Effects.Regenerate(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "118"
        artist = "Daniel Gelon"
        flavorText = "\"Who you callin' 'shorty'?\""
        imageUri = "https://cards.scryfall.io/normal/front/7/b/7be9714d-125f-4700-879d-b920fe9f1b68.jpg?1783946503"
    }
}
