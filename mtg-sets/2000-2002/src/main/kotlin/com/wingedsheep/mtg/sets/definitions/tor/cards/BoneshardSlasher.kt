package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ConditionalStaticAbility
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Boneshard Slasher — Torment #50
 * {1}{B} · Creature — Horror · 1/1
 *
 * Flying
 * Threshold — As long as there are seven or more cards in your graveyard, this creature gets +2/+2 and
 * has "When this creature becomes the target of a spell or ability, sacrifice it."
 *
 * Threshold is judged as targets are chosen, before costs are paid (CR 601.2c, 601.2h), and not again
 * on resolution: losing it while the trigger waits doesn't save this creature.
 */
val BoneshardSlasher = card("Boneshard Slasher") {
    manaCost = "{1}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Horror"
    power = 1
    toughness = 1
    oracleText = "Flying\n" +
        "Threshold — As long as there are seven or more cards in your graveyard, this creature " +
        "gets +2/+2 and has " +
        "\"When this creature becomes the target of a spell or ability, sacrifice it.\""

    keywords(Keyword.FLYING)

    // Two conditional statics rather than one composite: a self-granted triggered ability is only
    // found as a ConditionalStaticAbility wrapping the GrantTriggeredAbility directly.
    staticAbility {
        ability = ConditionalStaticAbility(
            ability = ModifyStats(powerBonus = 2, toughnessBonus = 2, filter = GroupFilter.source()),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    staticAbility {
        ability = ConditionalStaticAbility(
            ability = GrantTriggeredAbility(
                ability = grantedTriggeredAbility {
                    trigger = Triggers.self.becomesTarget()
                    effect = Effects.SacrificeTarget(EffectTarget.Self)
                    description = "When this creature becomes the target of a spell or ability, sacrifice it."
                },
                filter = GroupFilter.source(),
            ),
            condition = Conditions.CardsInGraveyardAtLeast(7),
        )
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "50"
        artist = "Ron Spencer"
        imageUri = "https://cards.scryfall.io/normal/front/2/7/27201370-32cc-4b90-890d-8c3f5362ad70.jpg?1783945160"
    }
}
