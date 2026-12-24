package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val QuickeningLicid = card("Quickening Licid") {
    manaCost = "{1}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Licid"
    power = 1
    toughness = 1
    oracleText = "{1}{W}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant " +
        "creature. Attach it to target creature. You may pay {W} to end this effect.\n" +
        "Enchanted creature has first strike."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{1}{W}")
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FIRST_STRIKE, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "36"
        artist = "Andrew Robinson"
        imageUri = "https://cards.scryfall.io/normal/front/e/6/e6e91f3d-5a23-4df1-a879-d18a3af92a28.jpg?1783946662"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
    }
}
