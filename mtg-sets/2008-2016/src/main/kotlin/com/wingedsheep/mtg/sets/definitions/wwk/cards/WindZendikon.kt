package com.wingedsheep.mtg.sets.definitions.wwk.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AnimateLandGroup
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.Scope
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

/**
 * Wind Zendikon — Worldwake #46 (canonical printing)
 * {U} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a 2/2 blue Elemental creature with flying. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.
 *
 * Same shape as Guardian Zendikon: [AnimateLandGroup] over the attached land (blue, Elemental
 * subtype added, land types kept) plus flying, and a dies trigger that looks back at what the Aura
 * was attached to, so "that card" is the land card in its owner's graveyard.
 */
val WindZendikon = card("Wind Zendikon") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 2/2 blue Elemental creature with flying. It's still a land.\n" +
        "When enchanted land dies, return that card to its owner's hand."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land))

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 2,
            toughness = 2,
            creatureSubtypes = listOf("Elemental"),
            colors = setOf(Color.BLUE)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo))
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "46"
        artist = "Vincent Proce"
        imageUri = "https://cards.scryfall.io/normal/front/b/b/bbaae63e-6269-4aca-aa45-956f6bf4e112.jpg?1783942058"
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
