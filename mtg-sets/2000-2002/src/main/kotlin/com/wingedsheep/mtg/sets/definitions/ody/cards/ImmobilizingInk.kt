package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedActivatedAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantActivatedAbility
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val ImmobilizingInk = card("Immobilizing Ink") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step.\n" +
        "Enchanted creature has \"{1}, Discard a card: Untap this creature.\""

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name)
    }

    staticAbility {
        ability = GrantActivatedAbility(grantedActivatedAbility {
            cost = Costs.Composite(Costs.Mana("{1}"), Costs.DiscardCard)
            effect = Effects.Untap(EffectTarget.Self)
        })
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "87"
        artist = "Darrell Riche"
        imageUri = "https://cards.scryfall.io/normal/front/e/e/ee6e2d96-dd9e-45f6-b412-78562f2ada40.jpg?1783945260"
    }
}
