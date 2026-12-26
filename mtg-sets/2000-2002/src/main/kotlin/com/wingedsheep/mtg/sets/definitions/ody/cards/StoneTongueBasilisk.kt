package com.wingedsheep.mtg.sets.definitions.ody.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.BlockerQuota
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.MustBeBlocked
import com.wingedsheep.sdk.scripting.events.Recipient
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val StoneTongueBasilisk = card("Stone-Tongue Basilisk") {
    manaCost = "{4}{G}{G}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Basilisk"
    power = 4
    toughness = 5
    oracleText = "Whenever this creature deals combat damage to a creature, destroy that creature at end of combat.\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, all creatures able to " +
        "block this creature do so."

    triggeredAbility {
        trigger = Triggers.self.dealsCombatDamage(Recipient.Object(GameObjectFilter.Creature))
        effect = Effects.CreateDelayedTrigger(step = Step.END_COMBAT, effect = Effects.Destroy(EffectTarget.TriggeringEntity))
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = MustBeBlocked(quota = BlockerQuota.EVERY, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7)
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "276"
        artist = "Wayne England"
        imageUri = "https://cards.scryfall.io/normal/front/9/3/938d5157-154c-4300-82d4-0e23d934d436.jpg?1783945209"
    }
}
