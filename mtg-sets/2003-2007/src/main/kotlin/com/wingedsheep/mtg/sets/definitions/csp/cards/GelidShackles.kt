package com.wingedsheep.mtg.sets.definitions.csp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantBlock
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.PreventActivatedAbilities
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val GelidShackles = card("Gelid Shackles") {
    manaCost = "{W}"
    colorIdentity = "W"
    typeLine = "Snow Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature can't block, and its activated abilities can't be activated.\n" +
        "{S}: Enchanted creature gains defender until end of turn. ({S} can be paid with one mana from a snow source.)"

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = CantBlock(filter = GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = PreventActivatedAbilities(filter = GameObjectFilter.Permanent.attachedToBySource())
    }

    activatedAbility {
        cost = Costs.Mana("{S}")
        effect = Effects.GrantKeyword(Keyword.DEFENDER, EffectTarget.EnchantedCreature)
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "6"
        artist = "Alex Horley-Orlandelli"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d372bb70-2d2a-4c44-8f69-4abff8ba7c2a.jpg?1783943371"
        ruling("2006-07-15", "Gelid Shackles doesn’t stop static abilities or triggered abilities from working. It also won’t prevent the creature from attacking unless the enchanted creature is given defender before attackers are declared.")
    }
}
