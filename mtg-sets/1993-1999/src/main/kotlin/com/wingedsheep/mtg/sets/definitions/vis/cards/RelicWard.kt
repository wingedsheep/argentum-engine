package com.wingedsheep.mtg.sets.definitions.vis.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val RelicWard = card("Relic Ward") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant artifact\n" +
        "Enchanted artifact has shroud. (It can't be the target of spells or abilities.)"

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Artifact)

    staticAbility {
        ability = GrantKeyword(Keyword.SHROUD)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "16"
        artist = "John Coulthart"
        flavorText = "Asmira's prayers alone should have freed Mangara from the amber prison . . ."
        imageUri = "https://cards.scryfall.io/normal/front/f/0/f0459667-b7da-43bd-b981-0e515432d147.jpg?1783947006"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
        ruling("2005-08-01", "Does not destroy Auras which are on the artifact, and it does not prevent Auras from being moved onto the artifact.")
    }
}
