package com.wingedsheep.mtg.sets.definitions.tsp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Aspect of Mongoose
 * {1}{G}
 * Enchantment — Aura
 * Enchant creature
 * Enchanted creature has shroud.
 * When this Aura is put into a graveyard from the battlefield, return it to its owner's hand.
 */
val AspectOfMongoose = card("Aspect of Mongoose") {
    manaCost = "{1}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has shroud. (It can't be the target of spells or abilities.)\n" +
        "When this Aura is put into a graveyard from the battlefield, return it to its owner's hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD)
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        effect = Effects.ReturnToHand(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "191"
        artist = "Dave Dorman"
        imageUri = "https://cards.scryfall.io/normal/front/b/3/b3eb61f4-627b-4f42-85aa-eb676a035fbd.jpg"
    }
}
