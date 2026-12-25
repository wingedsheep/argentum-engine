package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SecureDetention = card("Secure Detention") {
    manaCost = "{3}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant artifact or creature\n" +
        "When this Aura enters, create a 1/1 white Soldier creature token.\n" +
        "Enchanted permanent can't attack or block, and its activated abilities can't be activated."

    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.CreatureOrArtifact))

    triggeredAbility {
        trigger = Triggers.self.enters()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Soldier"),
            colors = setOf(Color.WHITE),
            imageUri = "https://cards.scryfall.io/normal/front/7/0/70205fb6-7722-4974-a8c6-8909dbb1c96d.jpg?1783902798"
        )
    }

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(filter = GameObjectFilter.Permanent.attachedToBySource())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "608"
        artist = "Diego Gisbert"
        flavorText = "\"Enjoy your stay, Zemo. The quiet should help you ponder the consequences of your actions.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/e/ae5233b5-08fe-4b63-a0fa-6e5e07df3fa8.jpg?1783903079"
    }
}
