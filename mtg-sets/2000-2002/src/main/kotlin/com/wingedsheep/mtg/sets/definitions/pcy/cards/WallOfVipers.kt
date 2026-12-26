package com.wingedsheep.mtg.sets.definitions.pcy.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ActivationRestriction
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.predicates.StatePredicate

val WallOfVipers = card("Wall of Vipers") {
    manaCost = "{2}{B}"
    colorIdentity = "B"
    typeLine = "Creature — Snake Wall"
    power = 2
    toughness = 4
    oracleText = "Defender (This creature can't attack.)\n" +
        "{3}: Destroy this creature and target creature it's blocking. Any player may activate this ability."

    keywords(Keyword.DEFENDER)

    activatedAbility {
        cost = Costs.Mana("{3}")
        val t = target(TargetFilter.Creature.blockedBySource())
        effect = Effects.DestroyAll(
            GameObjectFilter.Any.sourceItself() or
                GameObjectFilter.Any.withStatePredicate(StatePredicate.IsEntity(t))
        )
        restrictions = listOf(ActivationRestriction.AnyPlayerMay)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "80"
        artist = "Marc Fishman"
        flavorText = "What wall can never be climbed, but is always scaled?\n—Nakaya riddle"
        imageUri = "https://cards.scryfall.io/normal/front/0/0/00042443-4d4e-4087-b4e5-5e781e7cc5fa.jpg?1783945781"
    }
}
