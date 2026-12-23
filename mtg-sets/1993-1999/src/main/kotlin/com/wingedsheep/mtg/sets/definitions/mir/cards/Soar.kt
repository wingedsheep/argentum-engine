package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Soar = card("Soar") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant creature\n" +
        "Enchanted creature gets +0/+1 and has flying."

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility { ability = ModifyStats(0, 1) }
    staticAbility { ability = GrantKeyword(Keyword.FLYING) }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "93"
        artist = "Tony Roberts"
        flavorText = "\"Would you give up your hands to fly? That is what the birds have done.\"\n—*The One Thousand Questions*"
        imageUri = "https://cards.scryfall.io/normal/front/b/d/bd3666dd-a90e-43c2-bd78-ea9c1af08a0e.jpg?1783947102"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
    }
}
