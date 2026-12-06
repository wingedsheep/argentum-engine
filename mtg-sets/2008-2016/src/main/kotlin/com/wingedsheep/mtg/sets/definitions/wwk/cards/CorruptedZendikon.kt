package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Corrupted Zendikon — Worldwake #55 (canonical printing)
 * {1}{B} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a 3/3 black Ooze creature. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.
 *
 * Same shape as Wind Zendikon: [AnimateLandGroup] over the attached land (black, Ooze subtype
 * added, land types kept), and a dies trigger that returns the land card to its owner's hand.
 */
val CorruptedZendikon = card("Corrupted Zendikon") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 3/3 black Ooze creature. It's still a land.\n" +
        "When enchanted land dies, return that card to its owner's hand."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land))

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 3,
            toughness = 3,
            creatureSubtypes = listOf("Ooze"),
            colors = setOf(Color.BLACK)
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "55"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/0/c/0ce7d93d-3998-4486-b277-e4f91f6e3feb.jpg?1783942055"
        ruling(
            "2010-03-01",
            "If a Zendikon and the land it's enchanting are destroyed at the same time (due to Akroma's " +
                "Vengeance, for example), the Zendikon's last ability will still trigger."
        )
        ruling(
            "2010-03-01",
            "If a Zendikon's last ability triggers, but the land card it refers to leaves the graveyard " +
                "before it resolves, it will resolve but do nothing."
        )
    }
}
