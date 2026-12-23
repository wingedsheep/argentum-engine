package com.wingedsheep.mtg.sets.definitions.wth.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val Apathy = card("Apathy") {
    manaCost = "{U}"
    colorIdentity = "U"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature doesn't untap during its controller's untap step.\n" +
        "At the beginning of the upkeep of enchanted creature's controller, that player may discard a card " +
        "at random. If the player does, untap that creature."

    auraTarget = TargetObject(filter = TargetFilter.Creature)
    staticAbility { ability = GrantKeyword(AbilityFlag.DOESNT_UNTAP.name) }

    triggeredAbility {
        trigger = Triggers.attached.beginningOf(Step.UPKEEP)
        effect = Effects.PayOrSuffer(
            cost = Costs.pay.Discard(random = true),
            player = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            onPaid = Effects.Untap(EffectTarget.EnchantedCreature),
            suffer = Effects.Nothing,
            consequenceDescription = "decline to untap enchanted creature"
        )
        description = "At the beginning of the upkeep of enchanted creature's controller, that player may " +
            "discard a card at random. If the player does, untap that creature."
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "33"
        artist = "Phil Foglio"
        imageUri = "https://cards.scryfall.io/normal/front/a/d/adf3a6fe-e234-4c3f-96fc-3eb5eb22c0b8.jpg?1783946743"
        ruling("2008-04-01", "The player may discard a card at random whether the enchanted creature is tapped or not.")
    }
}
