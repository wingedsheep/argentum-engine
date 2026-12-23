package com.wingedsheep.mtg.sets.definitions.c13.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.LoseAllAbilities
import com.wingedsheep.sdk.scripting.SetBasePowerToughnessStatic
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val DarksteelMutation = card("Darksteel Mutation") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature is an Insect artifact creature with base power and toughness 0/1 and has " +
        "indestructible, and it loses all other abilities, card types, and creature types."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = TransformPermanent(
            setCardTypes = setOf("ARTIFACT", "CREATURE"),
            setCreatureSubtypes = setOf("Insect"),
        )
    }

    staticAbility {
        ability = LoseAllAbilities()
    }

    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE)
    }

    staticAbility {
        ability = SetBasePowerToughnessStatic(0, 1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "9"
        artist = "Daniel Ljunggren"
        flavorText = "Infinitely powerless."
        imageUri = "https://cards.scryfall.io/normal/front/d/f/df7d800b-0120-4036-81d7-dec60ccc8057.jpg?1783939691"
        ruling("2013-10-17", "The enchanted creature will be only an artifact and a creature, not any other card types. It will be only an Insect, not any other creature types.")
        ruling("2013-10-17", "In some rare cases, the creature may have subtypes other than creature types before becoming enchanted with Darksteel Mutation. If it had any other artifact subtypes (such as Equipment), it will retain those. If it had any subtypes other than artifact types and creature types (such as Shrine), it won't retain those.")
        ruling("2013-10-17", "Darksteel Mutation overwrites any previous effects that set the enchanted creature's power or toughness to a specific value. Any such effects that start to apply after Darksteel Mutation entered the battlefield will work normally.")
        ruling("2013-10-17", "Darksteel Mutation overwrites the printed power and toughness of the enchanted creature, as well as any characteristic-defining abilities that define power and/or toughness.")
        ruling("2013-10-17", "However, Darksteel Mutation does not overwrite effects that change the enchanted creature's power or toughness without setting it to a specific value (such as the ones created by Giant Growth or Glorious Anthem). It also won't overwrite the effect of counters.")
        ruling("2013-10-17", "The creature will keep any supertypes it previously had. Notably, if Darksteel Mutation is enchanting a legendary creature, that creature will continue to be legendary. Also, if it's enchanting a commander, that creature will continue to be a commander.")
        ruling("2013-10-17", "Darksteel Mutation causes the enchanted creature to lose all abilities except indestructible at the time it becomes enchanted. Any abilities the creature gains after that point will work normally.")
        ruling("2013-10-17", "Darksteel Mutation doesn't affect the enchanted creature's colors, if any. It will continue to be whatever color or colors it was before Darksteel Mutation entered the battlefield.")
    }
}
