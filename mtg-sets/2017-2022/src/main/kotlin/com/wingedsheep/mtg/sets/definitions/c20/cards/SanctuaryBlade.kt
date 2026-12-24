package com.wingedsheep.mtg.sets.definitions.c20.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.EventPattern
import com.wingedsheep.sdk.scripting.GrantProtectionFromChosenColorToGroup
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val SanctuaryBlade = card("Sanctuary Blade") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact — Equipment"
    oracleText = "As this Equipment becomes attached to a creature, choose a color.\n" +
        "Equipped creature gets +2/+0 and has protection from the last chosen color.\n" +
        "Equip {3}"

    replacementEffect(
        OnEnterRun(
            effect = Effects.ChooseColorForTarget(prompt = "Choose a color for Sanctuary Blade"),
            appliesTo = EventPattern.BecomesAttachedEvent(),
        )
    )

    staticAbility {
        ability = ModifyStats(2, 0, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantProtectionFromChosenColorToGroup(GroupFilter.attachedCreature())
    }

    equipAbility("{3}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "69"
        artist = "Titus Lunter"
        imageUri = "https://cards.scryfall.io/normal/front/c/9/c9cf2480-10cd-4200-a47e-cc7f49182692.jpg?1783931208"
        ruling("2020-04-17", "If Sanctuary Blade is somehow attached to a creature without a color having been chosen for it, it doesn't grant a protection ability to the creature. The creature doesn't gain protection from colorless.")
        ruling("2020-04-17", "Activating Sanctuary Blade's equip ability targeting the creature it's already attached to won't let you choose a new color.")
    }
}
