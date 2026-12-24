package com.wingedsheep.mtg.sets.definitions.c14.cards

import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CompositeStaticAbility
import com.wingedsheep.sdk.scripting.SetEnchantedLandType
import com.wingedsheep.sdk.scripting.TransformPermanent
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val SongOfTheDryads = card("Song of the Dryads") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant permanent\n" +
        "Enchanted permanent is a colorless Forest land."

    auraTarget = TargetObject(filter = TargetFilter.Permanent)

    staticAbility {
        // Setting the basic land type removes printed abilities while leaving external grants intact.
        ability = CompositeStaticAbility(
            listOf(
                TransformPermanent(setCardTypes = setOf("LAND"), clearSubtypes = true, setColors = emptySet()),
                SetEnchantedLandType("Forest"),
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "47"
        artist = "Lars Grant-West"
        flavorText = "Few who encounter the strange, human-like grove leave once the lilting chorus of the dryads reaches their ears."
        imageUri = "https://cards.scryfall.io/normal/front/9/4/94914c52-498d-4e15-89e5-7b23e02cf453.jpg?1783938864"
        ruling("2014-11-07", "If the permanent was an Aura or an Equipment, it becomes unattached from whatever it was attached to.")
        ruling("2014-11-07", "The enchanted permanent loses any card types, subtypes, and colors it previously had. It keeps any supertypes it had and its name remains unchanged. It gains “{T}: Add {G}” and loses all other abilities from its rules text. It will still have any abilities it gained from other effects.")
    }
}
