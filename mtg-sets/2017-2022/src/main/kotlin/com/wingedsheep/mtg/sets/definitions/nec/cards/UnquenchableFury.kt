package com.wingedsheep.mtg.sets.definitions.nec.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Filters
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.TriggeredAbility
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val UnquenchableFury = card("Unquenchable Fury") {
    manaCost = "{2}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment — Aura"
    oracleText = "Enchant creature\n" +
        "Enchanted creature has \"Whenever this creature attacks, it deals X damage to defending player, " +
        "where X is the number of cards in their hand.\"\n" +
        "When this Aura is put into your graveyard from the battlefield, return it to your hand."

    auraTarget = TargetObject(filter = TargetFilter.Creature)

    staticAbility {
        ability = GrantTriggeredAbility(
            ability = TriggeredAbility.create(
                trigger = Triggers.self.attacks(),
                effect = Effects.DealDamage(
                    DynamicAmounts.count(Player.DefendingPlayer, Zone.HAND),
                    EffectTarget.PlayerRef(Player.DefendingPlayer)
                )
            ),
            filter = Filters.EnchantedCreature
        )
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        triggerRestriction = Conditions.PlayerIs(Player.OwnerOfSource, Player.You)
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "23"
        artist = "Livia Prima"
        imageUri = "https://cards.scryfall.io/normal/front/d/b/db6b3f71-d833-4548-8d66-1d51da08d8b9.jpg?1783923990"
    }
}
