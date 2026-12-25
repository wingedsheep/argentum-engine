package com.wingedsheep.mtg.sets.definitions.sth.cards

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

val CorruptingLicid = card("Corrupting Licid") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Licid"
    power = 2
    toughness = 2
    oracleText = "{B}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant creature. " +
        "Attach it to target creature. You may pay {B} to end this effect.\n" +
        "Enchanted creature has fear. (It can't be blocked except by artifact creatures and/or black " +
        "creatures.)"

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{B}")
        )
    }

    staticAbility {
        ability = GrantKeyword(Keyword.FEAR, GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "54"
        artist = "Thomas M. Baxa"
        imageUri = "https://cards.scryfall.io/normal/front/c/1/c12c6548-20e6-4697-ba26-e711590f9e28.jpg?1783946563"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
    }
}
