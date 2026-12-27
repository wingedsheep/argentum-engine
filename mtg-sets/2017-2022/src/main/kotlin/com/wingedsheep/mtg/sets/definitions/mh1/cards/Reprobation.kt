package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Reprobation = card("Reprobation") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature loses all abilities and is a Coward creature with base power and toughness 0/1. (It keeps all supertypes but loses all other types and creature types.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = LoseAllAbilities()
    }

    staticAbility {
        ability = TransformPermanent(setCardTypes = setOf("CREATURE"), setSubtypes = setOf("Coward"))
    }

    staticAbility {
        ability = SetBasePowerToughnessStatic(0, 1)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "23"
        artist = "Igor Kieryluk"
        flavorText = "There was a time all craven beasts cowered before Avacyn's divine might."
        imageUri = "https://cards.scryfall.io/normal/front/b/1/b1349c3d-39ad-40ba-897e-59e5b76de853.jpg?1783933159"
        ruling("2019-06-14", "If a noncreature permanent becomes a creature and is enchanted with Reprobation, it will remain a creature thanks to Reprobation’s effect, even when the original effect that made it a creature expires.")
        ruling("2019-06-14", "The enchanted creature retains any supertypes it had, such as legendary or snow.")
        ruling("2019-06-14", "If the enchanted creature gains an ability after Reprobation becomes attached to it, it will keep that ability.")
        ruling("2019-06-14", "Reprobation overwrites all previous effects that set the enchanted creature’s creature types, card types, power, and/or toughness to specific values. Other effects that set these characteristics to specific values that start to apply after Reprobation becomes attached will overwrite that portion of the effect.")
        ruling("2019-06-14", "Effects that modify the enchanted creature’s power or toughness (such as the effects of Force of Virtue or Giant Growth) will apply no matter when they started to take effect. The same is true for counters that change the creature’s power or toughness (such as +1/+1 counters).")
    }
}
