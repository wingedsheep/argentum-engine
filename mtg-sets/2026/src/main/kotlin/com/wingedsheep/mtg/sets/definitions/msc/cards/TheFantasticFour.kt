package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.CounterType
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.mode
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.ModalEffect
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val TheFantasticFour = card("The Fantastic Four") {
    manaCost = "{R}{G}{W}{U}"
    colorIdentity = "WURG"
    typeLine = "Legendary Creature — Human Hero"
    power = 4
    toughness = 4
    oracleText = "When The Fantastic Four enter and whenever you cast a spell with power, toughness, or mana value " +
        "4, choose one that hasn't been chosen this turn.\n" +
        "• Create a 0/4 colorless Wall creature token with defender.\n" +
        "• The Fantastic Four deal 3 damage to each opponent.\n" +
        "• Put two +1/+1 counters on target creature.\n" +
        "• Draw a card."

    triggeredAbility {
        trigger = Triggers.or(
            Triggers.self.enters(),
            Triggers.you.casts(GameObjectFilter.Any.power(4) or GameObjectFilter.Any.toughnessAtLeast(4).toughnessAtMost(4) or GameObjectFilter.Any.manaValue(4))
        )
        effect = ModalEffect.chooseOneNotYetChosenThisTurn(
            Mode.noTarget(Effects.CreateToken(
                power = 0, toughness = 4, creatureTypes = setOf("Wall"), keywords = setOf(Keyword.DEFENDER),
                imageUri = "https://cards.scryfall.io/normal/front/8/2/82d35a61-3c87-405d-b857-cf43067cb1c4.jpg?1783902804"
            )),
            Mode.noTarget(Effects.DealDamage(3, EffectTarget.PlayerRef(Player.EachOpponent))),
            mode("Put two +1/+1 counters on target creature") {
                val creature = target(TargetFilter.Creature)
                effect = Effects.AddCounters(CounterType.PLUS_ONE_PLUS_ONE, 2, creature)
            },
            Mode.noTarget(Effects.DrawCards(1))
        )
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "741"
        artist = "Yasmine Putri"
        imageUri = "https://cards.scryfall.io/normal/front/d/7/d78cb67a-ed8a-4e76-8506-04c274318b56.jpg?1792282544"
    }
}
