package com.wingedsheep.mtg.sets.definitions.sld.cards

import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.effects.CardDestination
import com.wingedsheep.sdk.scripting.effects.CardOrder
import com.wingedsheep.sdk.scripting.effects.CardSource
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetPlayer

val MohiamImperialTruthsayer = card("Mohiam, Imperial Truthsayer") {
    manaCost = "{1}{U}{B}"
    colorIdentity = "UB"
    typeLine = "Legendary Creature — Human Advisor"
    power = 1
    toughness = 3
    oracleText = "{T}: Look at the top card of target player's library. You may put it into their graveyard.\n" +
        "At the beginning of your end step, you may pay {2}. When you do, exile the top card of two target players' libraries. For each nonland card exiled this way, its owner loses life equal to its mana value and it becomes plotted. (Its owner may cast it as a sorcery on a later turn without paying its mana cost.)"

    activatedAbility {
        cost = Costs.Tap
        val player = target(Targets.Player)
        effect = Effects.Pipeline {
            val top = gather(CardSource.TopOfLibrary(1, player.asPlayer))
            val (discarded, kept) = chooseUpToSplit(
                1, from = top,
                selectedLabel = "Put into their graveyard",
                remainderLabel = "Leave on top of their library"
            )
            toGraveyard(discarded, player.asPlayer)
            toLibraryTop(kept, player.asPlayer, order = CardOrder.Preserve)
        }
        description = "{T}: Look at the top card of target player's library. You may put it into their graveyard."
    }

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.END)
        effect = Effects.ReflexiveTrigger(
            action = Effects.PayMana("{2}"),
            optional = true,
            descriptionOverride = "you may pay {2}. When you do, exile the top card of two target players' libraries"
        ) {
            targets(TargetPlayer(count = 2))
            effect = Effects.Pipeline {
                val tops = collectFrom(Player.EachTargetedPlayer) { gather(CardSource.TopOfLibrary(1)) }
                val exiled = moveTracked(tops, CardDestination.ToZone(Zone.EXILE))
                val spells = filter(exiled, GameObjectFilter.Nonland)
                run(Effects.ForEachInCollection(spells, Effects.LoseLife(
                    DynamicAmounts.manaValueOf(EffectTarget.IterationEntity),
                    EffectTarget.PlayerRef(Player.OwnerOfIterationEntity)
                )))
                run(Effects.MakePlotted(spells, ownerControls = true))
            }
        }
        description = "At the beginning of your end step, you may pay {2}. When you do, exile the top card of two target players' libraries. " +
            "For each nonland card exiled this way, its owner loses life equal to its mana value and it becomes plotted."
    }

    metadata {
        rarity = Rarity.MYTHIC
        collectorNumber = "2917"
        artist = "Bastien L. Deharme"
        imageUri = "https://cards.scryfall.io/normal/front/5/8/589100fa-b201-417f-ade3-5ad531b2d1c5.jpg?1796205045"
    }
}
