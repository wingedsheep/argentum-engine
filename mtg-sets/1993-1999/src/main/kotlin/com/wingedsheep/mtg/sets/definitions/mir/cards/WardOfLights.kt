package com.wingedsheep.mtg.sets.definitions.mir.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ChoiceType
import com.wingedsheep.sdk.scripting.EntersWithChoice
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.ProtectionSpares
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.TargetObject

val WardOfLights = card("Ward of Lights") {
    manaCost = "{W}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "You may cast this spell as though it had flash. If you cast it any time a sorcery couldn't have " +
        "been cast, the controller of the permanent it becomes sacrifices it at the beginning of the next " +
        "cleanup step.\n" +
        "Enchant creature\n" +
        "As this Aura enters, choose a color.\n" +
        "Enchanted creature has protection from the chosen color. This effect doesn't remove this Aura."

    flashSacrificeAtStep = Step.CLEANUP
    auraTarget = TargetObject(filter = TargetFilter.Creature)

    replacementEffect(EntersWithChoice(ChoiceType.COLOR))

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(
            filter = GroupFilter.attachedCreature(),
            spares = ProtectionSpares.SELF
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "47"
        artist = "Mike Dringenberg"
        imageUri = "https://cards.scryfall.io/normal/front/6/d/6d389daf-c7d8-4bd1-b4ea-5082f5d280c0.jpg?1783947115"
        ruling("2022-12-08", "The sacrifice occurs only if you cast it using its own ability. If you cast it using some other effect (for example, if another effect allowed you to cast it as though it had flash), then it won't be sacrificed.")
    }
}
