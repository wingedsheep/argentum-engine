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
 * Vastwood Zendikon — Worldwake #117 (canonical printing)
 * {4}{G} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a 6/4 green Elemental creature. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.
 *
 * Same shape as Wind Zendikon: [AnimateLandGroup] over the attached land (green, Elemental subtype
 * added, land types kept), and a dies trigger that returns the land card to its owner's hand.
 */
val VastwoodZendikon = card("Vastwood Zendikon") {
    manaCost = "{4}{G}"
    colorIdentity = "G"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 6/4 green Elemental creature. It's still a land.\n" +
        "When enchanted land dies, return that card to its owner's hand."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land))

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 6,
            toughness = 4,
            creatureSubtypes = listOf("Elemental"),
            colors = setOf(Color.GREEN)
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "117"
        artist = "Rob Alexander"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9bca11e1-3c75-4dba-b4a2-c77595cc3022.jpg?1783942041"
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
