package com.wingedsheep.mtg.sets.definitions.mh1.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FaceOfDivinity = card("Face of Divinity") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature gets +2/+2.\n" +
        "As long as another Aura is attached to enchanted creature, it has first strike and lifelink."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(2, 2, GroupFilter.attachedCreature())
    }

    val hasAnotherAura = Conditions.EnchantedPermanentMatches(
        GameObjectFilter.Permanent.hasAttached(GameObjectFilter.Any.withSubtype("Aura").notSourceItself())
    )

    staticAbility {
        condition = hasAnotherAura
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.attachedCreature())
    }

    staticAbility {
        condition = hasAnotherAura
        ability = GrantKeyword(Keyword.LIFELINK, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "8"
        artist = "Martina Pilcerova"
        flavorText = "Pure souls shine bright as daybreak."
        imageUri = "https://cards.scryfall.io/normal/front/1/4/14167f33-00e2-41f9-b545-b476562881c6.jpg?1783933165"
    }
}
