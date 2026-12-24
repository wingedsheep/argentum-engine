package com.wingedsheep.mtg.sets.definitions.sth.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ShardPhoenix = card("Shard Phoenix") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Creature — Phoenix"
    power = 2
    toughness = 2
    oracleText = "Flying (This creature can't be blocked except by creatures with flying or reach.)\n" +
        "Sacrifice this creature: It deals 2 damage to each creature without flying.\n" +
        "{R}{R}{R}: Return this card from your graveyard to your hand. Activate only during your upkeep."

    keywords(Keyword.FLYING)

    activatedAbility {
        cost = Costs.SacrificeSelf
        effect = Patterns.Group.dealDamageToAll(
            2, GroupFilter(GameObjectFilter.Creature.withoutKeyword(Keyword.FLYING))
        )
    }

    activatedAbility {
        cost = Costs.Mana("{R}{R}{R}")
        effect = Effects.ReturnToHandFromGraveyard(EffectTarget.Self)
        activateFromZone = Zone.GRAVEYARD
        restrictions = listOf(ActivationRestriction.OnlyIfCondition(Conditions.IsInStep(Step.UPKEEP)))
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "97"
        artist = "Paolo Parente"
        imageUri = "https://cards.scryfall.io/normal/front/f/e/fe6a6d56-e73f-4dc6-a7df-d105010e52ab.jpg?1783946553"
        ruling("2005-08-01", "You can return Shard Phoenix any time during your upkeep; this is not a beginning of upkeep triggered ability.")
        ruling("2005-08-01", "Shard Phoenix uses Last Known Information. If, for example, it was blue when it was sacrificed, the damage will come from a blue source.")
    }
}
