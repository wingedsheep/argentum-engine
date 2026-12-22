package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val LightningReflexes = card("Lightning Reflexes") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +1/+0 and has first strike."

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = ModifyStats(1, 0)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "186"
        artist = "Tom Kyffin"
        flavorText = "\"Inhale. Kill. Exhale.\""
        imageUri = "https://cards.scryfall.io/normal/front/2/7/271febe5-98ea-403d-87be-7865cf9f426d.jpg?1783947075"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
    }
}
