package com.wingedsheep.mtg.sets.definitions.msc.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.conditions.ComparisonOperator
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val NegativeZonePortal = card("Negative Zone Portal") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact"
    oracleText = "{2}, {T}: Exile target card from an opponent's graveyard. If it's a creature card, draw a card.\n" +
        "At the beginning of your upkeep, if there are four or more creature cards exiled with this " +
        "artifact, flip a coin. If you lose the flip, sacrifice this artifact and return a card exiled " +
        "with it at random to its owner's hand."

    activatedAbility {
        cost = Costs.Composite(Costs.Mana("{2}"), Costs.Tap)
        val t = target(TargetFilter(GameObjectFilter.Any.ownedByOpponent(), zone = Zone.GRAVEYARD))
        effect = Effects.If(
            Conditions.TargetMatchesFilter(GameObjectFilter.Creature, t),
            Effects.ExileLinkedToSource(t) then Effects.DrawCards(1),
            Effects.ExileLinkedToSource(t)
        )
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.UPKEEP)
        interveningIf = Conditions.CompareAmounts(
            DynamicAmounts.zone(Player.Each, Zone.EXILE, GameObjectFilter.Creature.exiledWithSource()).count(), ComparisonOperator.GTE, 4
        )
        effect = Effects.FlipCoin(lostEffect = Effects.Pipeline {
            val linked = gather(CardSource.FromLinkedExile())
            val pick = chooseRandom(1, linked)
            run(Effects.SacrificeTarget(EffectTarget.Self))
            move(pick, CardDestination.ToZone(Zone.HAND))
        })
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "111"
        artist = "Vilhelmas Banys"
        imageUri = "https://cards.scryfall.io/normal/front/1/6/16fa4f17-972b-4a35-8dd6-88ee9b2ea2ce.jpg?1783903257"
    }
}
