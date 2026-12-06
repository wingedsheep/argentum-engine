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
 * Guardian Zendikon — Worldwake #6 (canonical printing)
 * {2}{W} · Enchantment — Aura
 *
 * Enchant land
 * Enchanted land is a 2/6 white Wall creature with defender. It's still a land.
 * When enchanted land dies, return that card to its owner's hand.
 *
 * The animation is [AnimateLandGroup] over the attached land (white, Wall subtype added, land types
 * kept), with defender granted alongside — the Nissa's Zendikon shape. The dies trigger looks back at
 * what the Aura was attached to, so "that card" is the land card in its owner's graveyard.
 */
val GuardianZendikon = card("Guardian Zendikon") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant land\n" +
        "Enchanted land is a 2/6 white Wall creature with defender. It's still a land.\n" +
        "When enchanted land dies, return that card to its owner's hand."
    auraTarget = TargetObject(filter = TargetFilter(GameObjectFilter.Land))

    staticAbility {
        ability = AnimateLandGroup(
            filter = GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo),
            power = 2,
            toughness = 6,
            creatureSubtypes = listOf("Wall"),
            colors = setOf(Color.WHITE)
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.DEFENDER, GroupFilter(GameObjectFilter.Land, scope = Scope.AttachedTo))
    }

    triggeredAbility {
        trigger = Triggers.attached.dies()
        effect = Effects.ReturnToHand(EffectTarget.TriggeringEntity)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/d/c/dc20b710-6d09-4080-acd5-e88ad98460a9.jpg?1783942068"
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
