package com.wingedsheep.mtg.sets.definitions.tor.cards

import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Krosan Restorer — Torment #130
 * {2}{G} · Creature — Human Druid · 1/2
 *
 * {T}: Untap target land.
 * Threshold — {T}: Untap up to three target lands. Activate only if there are seven or more cards
 * in your graveyard.
 *
 * "Threshold" is an ability word (CR 207.2c); the ability it labels is a plain activation
 * restriction.
 */
val KrosanRestorer = card("Krosan Restorer") {
    manaCost = "{2}{G}"
    colorIdentity = "G"
    typeLine = "Creature — Human Druid"
    power = 1
    toughness = 2
    oracleText = "{T}: Untap target land.\n" +
        "Threshold — {T}: Untap up to three target lands. Activate only if there are seven or more cards in your graveyard."

    activatedAbility {
        cost = Costs.Tap
        val land = target(TargetFilter.Land)
        effect = Effects.Untap(land)
    }

    activatedAbility {
        cost = Costs.Tap
        targets(TargetFilter.Land, count = 3, optional = true)
        effect = Effects.ForEachTarget(Effects.Untap(EffectTarget.ContextTarget(0)))
        description = "Threshold — {T}: Untap up to three target lands."
        restrictions = listOf(
            ActivationRestriction.OnlyIfCondition(Conditions.CardsInGraveyardAtLeast(7))
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "130"
        artist = "Clyde Caldwell"
        imageUri = "https://cards.scryfall.io/normal/front/0/6/06f9f54d-b8c7-407d-bc25-dad4db833208.jpg?1783945141"
        ruling("2022-12-08", "Krosan Restorer’s activated abilities aren’t mana abilities. They each use the stack and can be responded to. Notably, they can’t be activated while you’re casting a spell or activating another ability. If you want to use Krosan Restorer to add enough mana to pay for a spell or ability, you may tap land(s) you control, untap them with Krosan Restorer, and tap the lands again all before you start casting a spell or activating an ability.")
    }
}
