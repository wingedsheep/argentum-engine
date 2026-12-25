package com.wingedsheep.mtg.sets.definitions.tmp.cards

import com.wingedsheep.sdk.core.ManaCost
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val LeechingLicid = card("Leeching Licid") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Licid"
    power = 1
    toughness = 1
    oracleText = "{B}, {T}: This creature loses this ability and becomes an Aura enchantment with enchant creature. " +
        "Attach it to target creature. You may pay {B} to end this effect.\n" +
        "At the beginning of the upkeep of enchanted creature's controller, this creature deals 1 damage " +
        "to that player."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{B}"), Costs.Tap)
        val t = target(TargetFilter.Creature)
        effect = Effects.BecomeAura(
            enchant = GameObjectFilter.Creature,
            attachTo = t,
            endCost = ManaCost.parse("{B}")
        )
    }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.DealDamage(1, EffectTarget.PlayerRef(Player.TriggeringPlayer))
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "141"
        artist = "Joel Biske"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27bffefb-23c0-4d03-b716-b1a7eff39a05.jpg?1783946638"
        ruling("2013-04-15", "Paying the cost to end the effect is a special action and can't be responded to.")
        ruling("2013-04-15", "If a spell that can target enchantments but not creatures (such as Clear) is cast targeting the Licid after it has become an enchantment, but the Licid's controller pays the cost, the Licid will no longer be an enchantment. This will result in the spell failing to resolve for having no legal targets.")
    }
}
