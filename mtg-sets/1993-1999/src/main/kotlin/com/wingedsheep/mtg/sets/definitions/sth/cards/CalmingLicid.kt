package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.CantAttack
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val CalmingLicid = card("Calming Licid") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Licid"
    power = 2
    toughness = 2
    oracleText = "{W}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant creature. " +
        "Attach it to target creature. You may pay {W} to end this effect.\n" +
        "Enchanted creature can't attack."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{W}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{W}")
        )
    }

    staticAbility {
        ability = CantAttack(filter = GroupFilter.attachedCreature())
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "2"
        artist = "D. Alexander Gregory"
        imageUri = "https://cards.scryfall.io/normal/front/1/5/155fc239-c2eb-41cc-9a0a-2414da3c3d7b.jpg?1783946575"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
    }
}
