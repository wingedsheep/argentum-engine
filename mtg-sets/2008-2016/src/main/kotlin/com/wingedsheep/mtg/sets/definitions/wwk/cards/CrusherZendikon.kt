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
 * Crusher Zendikon — Worldwake #78 (canonical printing)
 * {2}{R} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a 4/2 red Beast creature with trample. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.
 *
 * Same shape as Guardian Zendikon: [AnimateLandGroup] over the attached land (red, Beast
 * subtype added, land types kept) plus trample, and a dies trigger that looks back at what the Aura
 * was attached to, so "that card" is the land card in its owner's graveyard.
 */
val CrusherZendikon = card("Crusher Zendikon") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 4/2 red Beast creature with trample. It's still a land.\n" +
        "When enchanted land dies, return that card to its owner's hand."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land))

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 4,
            toughness = 2,
            creatureSubtypes = listOf("Beast"),
            colors = setOf(Color.RED)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.TRAMPLE, GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo))
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "78"
        artist = "Ryan Pancoast"
        imageUri = "https://cards.scryfall.io/normal/front/f/b/fbf140fa-a901-41a5-a10f-f97ccef72fcc.jpg?1783942051"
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
