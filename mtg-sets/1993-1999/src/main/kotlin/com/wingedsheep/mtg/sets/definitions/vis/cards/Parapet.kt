package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Parapet = card("Parapet") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Creatures you control get +0/+1."

    flashSacrificeAtStep = Step.CLEANUP

    staticAbility {
        ability = ModifyStats(0, 1, GroupFilter.AllCreaturesYouControl)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "14"
        artist = "Mark Poole"
        flavorText = "There is no wall that can't be improved by making it taller."
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a7bbcaa9-edbf-48ad-bcd2-65e8fb9bb938.jpg?1783947005"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
    }
}
