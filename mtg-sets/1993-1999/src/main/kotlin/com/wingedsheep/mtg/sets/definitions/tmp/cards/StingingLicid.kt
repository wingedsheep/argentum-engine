package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StingingLicid = card("Stinging Licid") {
    manaCost = "{1}{U}"
    colorIdentity = "U"
    typeLine = "Creature — Licid"
    power = 1
    toughness = 1
    oracleText = "{1}{U}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant " +
        "creature. Attach it to target creature. You may pay {U} to end this effect.\n" +
        "Whenever enchanted creature becomes tapped, this creature deals 2 damage to that creature's " +
        "controller."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{1}{U}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{1}{U}")
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.becomesTapped()
        effect = Effects.DealDamage(2, EffectTarget.ControllerOfTriggeringEntity)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "91"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/8/0/807227d7-2eb2-4d47-bb3c-9d1ec9befeb7.jpg?1783946649"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
    }
}
